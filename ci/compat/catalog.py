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
