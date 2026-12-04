#!/usr/bin/env python3
"""Resolve published Forge 1.20.1 artifacts. No guessed download coordinates."""
import json, urllib.request, pathlib, hashlib, re, xml.etree.ElementTree as ET
OUT=pathlib.Path("compat-evidence"); OUT.mkdir(exist_ok=True)
def get(url):
    req=urllib.request.Request(url,headers={"User-Agent":"hcrsk-mekae2infusion-compatibility-ci/1"})
    with urllib.request.urlopen(req,timeout=90) as r: return r.read()
def versions(project):
    url="https://api.modrinth.com/v2/project/"+project+"/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22forge%22%5D"
    data=json.loads(get(url)); (OUT/(project+"-versions.json")).write_text(json.dumps(data,indent=2))
    return data
catalog={}
for name,project in [("mek","mekanism"),("ae2","ae2"),("appmek","applied-mekanistics"),("jei","jei")]:
    vv=versions(project)
    candidates=[]
    for v in vv:
        n=v["version_number"]
        if name=="mek" and not re.search(r"10\.4\.",n): continue
        if name=="ae2" and tuple(map(int,re.findall(r"\d+",n))) > (15,4,10): continue
        if name=="ae2" and not re.match(r"(?:forge-)?15\.",n): continue
        if name=="appmek" and "1.4.2" not in n: continue
        if name=="jei" and "15.2.0.27" not in n: continue
        if name in ("mek","ae2") and v["version_type"]!="release": continue
        f=next((x for x in v["files"] if x.get("primary")),v["files"][0])
        candidates.append(dict(version=n,id=v["id"],published=v["date_published"],file=f,dependencies=v["dependencies"]))
    catalog[name]=sorted(candidates,key=lambda x:tuple(map(int,re.findall(r"\d+",x["version"]))))
meta=get("https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml")
(OUT/"forge-maven-metadata.xml").write_bytes(meta)
forge=[v.text.split("-",1)[1] for v in ET.fromstring(meta).findall("./versioning/versions/version") if v.text.startswith("1.20.1-") and tuple(map(int,v.text.split("-")[1].split("."))) >= (47,4,10)]
catalog["forge"]=sorted(set(forge),key=lambda x:tuple(map(int,x.split("."))))
catalog["source"]="https://github.com/moyanj/mekae2infusion/blob/main/README.md"
(OUT/"catalog.json").write_text(json.dumps(catalog,indent=2))
print(json.dumps({k:[v["version"] for v in vs] if k in ("mek","ae2","appmek","jei") else vs for k,vs in catalog.items()},indent=2))

# Applied Mekanistics 1.4.2 is not returned by the Forge-filtered Modrinth query.
# Resolve the official GitHub release instead; inspect the downloaded mods.toml below.
release=json.loads(get("https://api.github.com/repos/AppliedEnergistics/Applied-Mekanistics/releases/tags/1.4.2"))
asset=next(a for a in release["assets"] if a["name"]=="Applied-Mekanistics-1.4.2.jar")
catalog["appmek"]=[dict(version="1.4.2",file=dict(url=asset["browser_download_url"],filename=asset["name"],hashes={}),dependencies=[],source=release["html_url"])]
(OUT/"appmek-release.json").write_text(json.dumps(release,indent=2))
(OUT/"catalog.json").write_text(json.dumps(catalog,indent=2))
print("RESOLVED_APPMEK",json.dumps(catalog["appmek"]))

readme=get("https://raw.githubusercontent.com/moyanj/mekae2infusion/main/README.md")
(OUT/"upstream-README.md").write_bytes(readme)
(OUT/"upstream-README.sha256").write_text(hashlib.sha256(readme).hexdigest()+"\n")
for name,url in [
    ("ae2","https://modmaven.dev/appeng/appliedenergistics2-forge/maven-metadata.xml"),
    ("mek","https://modmaven.dev/mekanism/Mekanism/maven-metadata.xml")]:
    try:
        data=get(url);(OUT/(name+"-maven-metadata.xml")).write_bytes(data)
        numbers=[x.text for x in ET.fromstring(data).findall("./versioning/versions/version")]
        print("MAVEN_PUBLISHED",name,json.dumps(numbers))
    except Exception as e:
        print("MAVEN_INVENTORY_UNAVAILABLE",name,str(e))

# Cross-check Maven: a release may remain published there but be absent from Modrinth.
# Only add URLs whose bytes were actually fetched and verified as Forge jars.
import zipfile,io
catalog["ae2_prerelease"]=[]
maven_probe=[]
for name,base,artifact_id in [
    ("ae2","https://modmaven.dev/appeng/appliedenergistics2-forge/","appliedenergistics2-forge"),
    ("mek","https://modmaven.dev/mekanism/Mekanism/","Mekanism")]:
    p=OUT/(name+"-maven-metadata.xml")
    if not p.exists(): continue
    for node in ET.fromstring(p.read_bytes()).findall("./versioning/versions/version"):
        version=node.text
        if name=="ae2":
            if not version.startswith("15."): continue
            nums=tuple(map(int,re.findall(r"\d+",version)))
            if nums>(15,4,10): continue
            short=version
        else:
            if not version.startswith("1.20.1-10.4."): continue
            short=version.split("-",1)[1]
        if any(v["version"]==short for v in catalog[name]): continue
        filename=f"{artifact_id}-{version}"+("-all" if name=="mek" else "")+".jar"
        url=base+version+"/"+filename
        try:
            blob=get(url)
            with zipfile.ZipFile(io.BytesIO(blob)) as z:
                assert "META-INF/mods.toml" in z.namelist()
                metadata=z.read("META-INF/mods.toml").decode()
            entry=dict(version=short,id=None,file=dict(url=url,filename=filename,hashes={"sha256":hashlib.sha256(blob).hexdigest()}),
                       dependencies=[],source="Maven verified bytes",prerelease="-" in short)
            bucket="ae2_prerelease" if name=="ae2" and "-" in short else name
            catalog[bucket].append(entry)
            maven_probe.append(dict(version=version,url=url,status="VERIFIED_FORGE_JAR",mods_toml=metadata))
        except Exception as e:
            maven_probe.append(dict(version=version,url=url,status="UNAVAILABLE",error=str(e)))
for name in ["mek","ae2","ae2_prerelease"]:
    catalog[name].sort(key=lambda x:tuple(map(int,re.findall(r"\d+",x["version"]))))
(OUT/"maven-probes.json").write_text(json.dumps(maven_probe,indent=2))
(OUT/"catalog.json").write_text(json.dumps(catalog,indent=2))
print("VERIFIED_CATALOG",json.dumps({k:[v["version"] for v in catalog[k]] for k in ["mek","ae2","ae2_prerelease"]}))
