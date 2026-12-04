"""Repeat frozen original coverage against one consolidated production JAR."""
import pathlib,sys
source=pathlib.Path("ci/compat/run.py").read_text()
start=source.index("def get(url):");end=source.index("def artifact(file):",start)
source=source[:start]+'''def get(url):
    for attempt in range(3):
        try:
            with urllib.request.urlopen(urllib.request.Request(url,headers={"User-Agent":"hcrsk-compat-ci/1"}),timeout=90) as r: return r.read()
        except Exception:
            if attempt==2: raise
            time.sleep(2**attempt)
'''+source[end:]
source=source[:source.rindex("sys.exit(")]+'''
bad=[]
for r in results:
    a=r["case"]["ae2"]
    expected={"15.2.14":"LAUNCH_FAILURE","15.0.0-alpha":"DEPENDENCY_INCOMPATIBILITY","15.0.5-beta":"DEPENDENCY_INCOMPATIBILITY"}.get(a,"PASS")
    ok=r["status"]==expected
    if expected!="PASS":
        pattern={"15.2.14":"@Shadow field levels was not located","15.0.0-alpha":"requires ae2","15.0.5-beta":"requires forge"}[a]
        paths=list(OUT.glob("*-ae"+a+"-*/server.log"))
        ok=ok and len(paths)==1
        if paths:
            raw=paths[0].read_text(errors="replace")
            raw=re.sub("§.","",raw)
            ok=ok and pattern in raw
            print("EXPECTED_REJECTION_LOG",paths[0])
            for line in raw.splitlines():
                if pattern in line:print(line)
    r["expected_status"]=expected
    r["outcome_expected"]=ok
    if not ok:bad.append(r["case"])
(OUT/"results.json").write_text(json.dumps(results,indent=2))
print("EXPECTED_OUTCOME_CHECK",json.dumps(dict(cases=len(results),unexpected=bad)))
sys.exit(1 if bad or not results else 0)
'''
exec(compile(source,"ci/compat/run.py","exec"),{"__name__":"__main__"})
