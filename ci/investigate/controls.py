"""AI-assisted investigation; preserve native dependency constraints."""
import pathlib,json,subprocess,re,shutil,hashlib
# Print exact original server failures from downloaded artifacts.
for p in pathlib.Path("old-evidence").rglob("server.log"):
    s=p.read_text(errors="replace")
    if any(v in str(p) for v in ["10.4.7.42-ae","ae15.2.14-","ae15.0.0-alpha-","ae15.0.5-beta-"]):
        print("ORIGINAL_LOG",p,flush=True)
        lines=s.splitlines()
        for i,line in enumerate(lines):
            if re.search(r"NoSuchMethodError|InvalidMixinException|Shadow field|Missing or unsupported mandatory|ModLoadingException|requires|Failure message",line):
                print("\n".join(lines[max(0,i-2):i+8]),flush=True)
# Reuse exact resolver and Forge installer. No addon-dependent harness in controls.
source=pathlib.Path("ci/compat/run.py").read_text()
source=source[:source.index("stage=sys.argv")]
exec(source,globals())
cases=[case(select("mek","10.4.7.42"),baseA),case(baseM,select("ae2","15.2.14")),case(baseM,select("ae2","15.0.0-alpha")),case(baseM,select("ae2","15.0.5-beta"))]
upstream=next(pathlib.Path("control/build/libs").glob("*.jar"))
print("UPSTREAM_CONTROL_SHA",hashlib.sha256(upstream.read_bytes()).hexdigest(),flush=True)
for mode in ["none","upstream"]:
 for c in cases:
    label=mode+"-mek"+c["mek"]+"-ae"+c["ae2"]
    deps=resolve(select("mek",c["mek"]))+resolve(select("ae2",c["ae2"]))
    installation=CACHE/("forge-"+c["forge"]);installation.mkdir(exist_ok=True)
    args=installation/f'libraries/net/minecraftforge/forge/1.20.1-{c["forge"]}/unix_args.txt'
    if not args.exists():
        installer=artifact(dict(filename="forge-installer.jar",url=f'https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-{c["forge"]}/forge-1.20.1-{c["forge"]}-installer.jar'))
        subprocess.run(["java","-jar",str(installer),"--installServer"],cwd=installation,check=True,timeout=300)
    server=ROOT/"control-runs"/label;server.mkdir(parents=True)
    (server/"libraries").symlink_to(installation/"libraries",target_is_directory=True)
    mods=server/"mods";mods.mkdir()
    for jar in list(dict.fromkeys(deps))+([upstream] if mode=="upstream" else []):shutil.copy2(jar,mods/jar.name)
    (server/"eula.txt").write_text("eula=true\n")
    (server/"server.properties").write_text("online-mode=false\nserver-port=0\nlevel-type=minecraft:flat\nview-distance=2\nsimulation-distance=2\n")
    logpath=OUT/(label+".log")
    with logpath.open("w") as log:
        proc=subprocess.Popen(["java","-Xmx2G","@"+str(args),"nogui"],cwd=server,stdin=subprocess.PIPE,stdout=log,stderr=subprocess.STDOUT,text=True)
        done=False
        for n in range(120):
            time.sleep(1)
            s=logpath.read_text(errors="replace")
            if 'Done (' in s:
                done=True;proc.communicate("stop\n",timeout=30);break
            if proc.poll() is not None:break
        else:proc.kill();proc.wait()
    s=logpath.read_text(errors="replace")
    result=dict(mode=mode,case=c,startup="PASS" if done else "FAIL",exit=proc.returncode,dependencies=[inspect(p) for p in deps])
    (OUT/(label+".json")).write_text(json.dumps(result,indent=2))
    print("CONTROL_RESULT",json.dumps(result),flush=True)
    lines=s.splitlines()
    for i,line in enumerate(lines):
        if re.search(r"NoSuchMethodError|InvalidMixinException|Shadow field|Missing or unsupported mandatory|ModLoadingException|requires|Failure message",line):
            print("\n".join(lines[max(0,i-2):i+8]),flush=True)
