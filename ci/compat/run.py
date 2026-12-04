#!/usr/bin/env python3
"""Production runtime tests. Each case uses the SAME unmodified V5.4 production jar."""
import sys, os, json, pathlib, hashlib, urllib.request, shutil, subprocess, zipfile, time, tomllib, re, traceback
ROOT=pathlib.Path.cwd()
OUT=ROOT/"compat-evidence"; OUT.mkdir(exist_ok=True)
CACHE=ROOT/"compat-cache"; CACHE.mkdir(exist_ok=True)
catalog=json.loads((OUT/"catalog.json").read_text())
def get(url):
    with urllib.request.urlopen(urllib.request.Request(url,headers={"User-Agent":"hcrsk-compat-ci/1"}),timeout=90) as r: return r.read()
def artifact(file):
    target=CACHE/file["filename"]
    if not target.exists(): target.write_bytes(get(file["url"]))
    data=target.read_bytes()
    for alg,want in file.get("hashes",{}).items():
        if alg in hashlib.algorithms_available: assert hashlib.new(alg,data).hexdigest()==want, target
    return target
def inspect(path):
    with zipfile.ZipFile(path) as z:
        if "META-INF/mods.toml" not in z.namelist(): raise ValueError("Not a Forge artifact: "+str(path))
        data=tomllib.loads(z.read("META-INF/mods.toml").decode())
        return dict(file=path.name,sha256=hashlib.sha256(path.read_bytes()).hexdigest(),metadata=data)
def resolve(v,seen=None):
    seen=seen or set()
    result=[artifact(v["file"])]
    for dep in v.get("dependencies",[]):
        if dep["dependency_type"]!="required": continue
        key=dep.get("version_id") or dep.get("project_id")
        if not key or key in seen: continue
        seen.add(key)
        if dep.get("version_id"):
            dv=json.loads(get("https://api.modrinth.com/v2/version/"+dep["version_id"]))
        else:
            url="https://api.modrinth.com/v2/project/"+key+"/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22forge%22%5D"
            vv=json.loads(get(url))
            if not vv: raise ValueError("No published required Forge transitive: "+key)
            # Known build baseline when published, else newest stable Forge 1.20.1.
            dv=next((x for x in vv if x["version_number"]=="20.1.13"),next((x for x in vv if x["version_type"]=="release"),vv[0]))
        ff=next((x for x in dv["files"] if x.get("primary")),dv["files"][0])
        (OUT/("transitive-"+dv["id"]+".json")).write_text(json.dumps(dv,indent=2))
        result+=resolve(dict(file=ff,dependencies=dv["dependencies"]),seen)
    return list(dict.fromkeys(result))
def select(name,version):
    return next(v for v in catalog[name]+(catalog.get("ae2_prerelease",[]) if name=="ae2" else []) if v["version"]==version)
mek=catalog["mek"]; ae=catalog["ae2"]; ff=catalog["forge"]
baseM=select("mek","10.4.15.75");baseA=select("ae2","15.4.9")
def case(m,a,f="47.4.10",app=False,jei=False):
    return dict(mek=m["version"],ae2=a["version"],forge=f,appmek=app,jei=jei)
stage=sys.argv[1] if len(sys.argv)>1 else "baseline"
cases=[case(baseM,baseA)]
if stage=="smoke":
    cases=[case(mek[0],ae[0]),case(baseM,baseA),case(mek[-1],ae[-1],ff[-1])]
elif stage=="endpoints":
    cases=[case(m,a,f,app,j) for m in [mek[0],baseM,mek[-1]] for a in [ae[0],baseA,ae[-1]] for f in [ff[0],ff[-1]] for app,j in [(False,False),(True,False),(False,True),(True,True)]]
elif stage=="releases":
    cases=[case(m,baseA) for m in mek]+[case(baseM,a) for a in ae+catalog.get("ae2_prerelease",[])]+[case(baseM,baseA,f) for f in ff]
elif stage=="cross":
    cases=[case(m,a) for m in mek for a in ae]
cases=list({json.dumps(x,sort_keys=True):x for x in cases}.values())
# Bounded shards. No silent truncation: full selected plan is saved, with per-run assigned slice.
shard=int(os.environ.get("COMPAT_SHARD","0")); shard_count=int(os.environ.get("COMPAT_SHARDS","1"))
(OUT/"plan.json").write_text(json.dumps(dict(stage=stage,total=len(cases),shard=shard,shards=shard_count,cases=cases),indent=2))
cases=cases[shard::shard_count]
limit=int(os.environ.get("COMPAT_CASE_LIMIT","24"))
assert len(cases)<=limit, f"Shard has {len(cases)} cases, exceeds cap {limit}; increase shard count explicitly"
production=ROOT/"production.jar"
assert production.exists()
production_sha=hashlib.sha256(production.read_bytes()).hexdigest()
harness=next((ROOT/"ci/compat/harness/build/libs").glob("*.jar"))
results=[]
for index,c in enumerate(cases):
    label=f'{index:03d}-mek{c["mek"]}-ae{c["ae2"]}-forge{c["forge"]}-app{int(c["appmek"])}-jei{int(c["jei"])}'
    evidence=OUT/label; evidence.mkdir(exist_ok=True)
    result=dict(case=c,production_sha256=production_sha,harness_sha256=hashlib.sha256(harness.read_bytes()).hexdigest(),
                status="INFRASTRUCTURE_FAILURE",jei_client="NOT_TESTED",full_cpu_crafting="NOT_TESTED")
    start=time.monotonic()
    try:
        deps=resolve(select("mek",c["mek"]))+resolve(select("ae2",c["ae2"]))
        if c["appmek"]: deps+=resolve(catalog["appmek"][0])
        if c["jei"]: deps+=resolve(catalog["jei"][0])
        deps=list(dict.fromkeys(deps))
        metadata=[inspect(x) for x in deps]
        result["dependencies"]=metadata
        (evidence/"dependencies.json").write_text(json.dumps(metadata,indent=2))
        forge=c["forge"]
        installation=CACHE/("forge-"+forge)
        args=installation/f"libraries/net/minecraftforge/forge/1.20.1-{forge}/unix_args.txt"
        if not args.exists():
            installation.mkdir(exist_ok=True)
            installer=artifact(dict(filename=f"forge-{forge}-installer.jar",url=f"https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-{forge}/forge-1.20.1-{forge}-installer.jar"))
            with (evidence/"installer.log").open("w") as log:
                p=subprocess.run(["java","-jar",str(installer),"--installServer"],cwd=installation,stdout=log,stderr=subprocess.STDOUT,timeout=300)
            if p.returncode!=0 or not args.exists(): raise RuntimeError("Forge installation failed")
        server=ROOT/"compat-runs"/label; server.mkdir(parents=True,exist_ok=True)
        (server/"libraries").symlink_to(installation/"libraries",target_is_directory=True)
        mods=server/"mods"; mods.mkdir()
        for jar in [production,harness]+deps: shutil.copy2(jar,mods/jar.name)
        assert hashlib.sha256((mods/production.name).read_bytes()).hexdigest()==production_sha
        (server/"eula.txt").write_text("eula=true\n")
        (server/"server.properties").write_text("online-mode=false\nserver-port=0\nlevel-type=minecraft:flat\nview-distance=2\nsimulation-distance=2\nspawn-protection=0\nsync-chunk-writes=false\nmax-tick-time=60000\n")
        cmd=["java","-Xmx2G","-Xms512M","@"+str(args),"nogui"]
        with (evidence/"server.log").open("w") as log:
            try: p=subprocess.run(cmd,cwd=server,stdout=log,stderr=subprocess.STDOUT,timeout=180)
            except subprocess.TimeoutExpired: result["status"]="LAUNCH_TIMEOUT"; p=None
        log=(evidence/"server.log").read_text(errors="replace")
        if (server/"harness-result.json").exists():
            test=json.loads((server/"harness-result.json").read_text())
            result.update(test)
            shutil.copy2(server/"harness-result.json",evidence/"harness-result.json")
        elif result["status"]!="LAUNCH_TIMEOUT":
            if re.search(r"NoSuchMethodError|NoSuchFieldError|AbstractMethodError|IncompatibleClassChangeError|NoClassDefFoundError",log):
                result["status"]="API_LINKAGE"
            elif re.search(r"Missing or unsupported mandatory dependencies|requires .* currently|Missing mandatory dependencies|Mod .* requires",log,re.I):
                result["status"]="DEPENDENCY_INCOMPATIBILITY"
            else: result["status"]="LAUNCH_FAILURE"
            result["exit_code"]=p.returncode
        if result["status"]=="PASS":
            assert p and p.returncode==0, "Harness passed but process did not exit cleanly"
            for marker in ["persistence_roundtrips","coal_conversion","ae2_provider_delivery","provider_conversion_conservation"]:
                assert f"COMPAT_ASSERT {marker} PASS" in log, "Missing test marker "+marker
        crash=server/"crash-reports"
        if crash.exists(): shutil.copytree(crash,evidence/"crash-reports",dirs_exist_ok=True)
    except Exception as e:
        result["status"]="INFRASTRUCTURE_FAILURE";result["error"]=str(e)
        (evidence/"exception.txt").write_text(traceback.format_exc())
    result["seconds"]=round(time.monotonic()-start,2)
    (evidence/"result.json").write_text(json.dumps(result,indent=2))
    results.append(result)
    print("CASE_RESULT "+json.dumps(result),flush=True)
(OUT/"results.json").write_text(json.dumps(results,indent=2))
print("COUNTS",json.dumps({s:sum(r["status"]==s for r in results) for s in sorted({r["status"] for r in results})}))
# Non-pass is visible in workflow conclusion; upload step runs always.
sys.exit(0 if results and all(r["status"]=="PASS" for r in results) else 1)
