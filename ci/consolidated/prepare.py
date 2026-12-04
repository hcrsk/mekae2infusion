import pathlib,hashlib,shutil,json,zipfile,subprocess
root=pathlib.Path.cwd()
old=root/"production.jar"
assert hashlib.sha256(old.read_bytes()).hexdigest()=="c91b5280e72e02e165172ed457205d15655b56515879376273a2ef013455ee1b"
shutil.copy2(old,"original-production.jar")
jar,=pathlib.Path("production-source/build/libs").glob("*.jar")
shutil.copy2(jar,"production.jar")
newsha=hashlib.sha256(jar.read_bytes()).hexdigest()
harness,=pathlib.Path("ci/compat/harness/build/libs").glob("*.jar")
assert hashlib.sha256(harness.read_bytes()).hexdigest()=="22195fb385eb93fe4b496da51ddf2e23ed47a458ef042abdd5b66a1d92a3c065"
with zipfile.ZipFile(jar) as z,zipfile.ZipFile("original-production.jar") as o:
    assert z.testzip() is None
    classes=[n for n in z.namelist() if n.endswith(".class")]
    assert len(classes)==13 and all(n.startswith("com/moyan/") for n in classes)
    changed=[n for n in classes if z.read(n)!=o.read(n)]
    for p in pathlib.Path("production-source/src/main/resources/assets").rglob("*"):
        if p.is_file():assert z.read(p.relative_to("production-source/src/main/resources").as_posix())==p.read_bytes()
report=dict(source_commit=subprocess.check_output(["git","-C","production-source","rev-parse","HEAD"],text=True).strip(),production_sha256=newsha,harness_sha256=hashlib.sha256(harness.read_bytes()).hexdigest(),original_sha256=hashlib.sha256(old.with_name("original-production.jar").read_bytes()).hexdigest(),changed_class_bytes=changed)
pathlib.Path("consolidated-manifest.json").write_text(json.dumps(report,indent=2))
print("CONSOLIDATED_MANIFEST",json.dumps(report))
