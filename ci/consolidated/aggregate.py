import pathlib,json,hashlib
manifest=json.loads(pathlib.Path("prepared/consolidated-manifest.json").read_text())
rows=[]
for p in pathlib.Path("results").rglob("results.json"):rows+=json.loads(p.read_text())
assert len(rows)==163, len(rows)
unique={}
for r in rows:
    assert r["production_sha256"]==manifest["production_sha256"]
    assert r["harness_sha256"]==manifest["harness_sha256"]
    assert r["outcome_expected"], r
    key=json.dumps(r["case"],sort_keys=True)
    if key in unique:assert unique[key]["status"]==r["status"]
    unique[key]=r
assert len(unique)==157,len(unique)
counts={s:sum(r["status"]==s for r in unique.values()) for s in sorted(set(r["status"] for r in unique.values()))}
assert counts=={"PASS":154,"LAUNCH_FAILURE":1,"DEPENDENCY_INCOMPATIBILITY":2},counts
mek=[r for r in unique.values() if r["case"]["mek"]=="10.4.7.42"]
assert len(mek)==1 and mek[0]["status"]=="PASS",mek
report=dict(manifest=manifest,unique_cases=157,executions=len(rows),counts=counts,full_cartesian="NOT_RUN",client_jei_gui="NOT_TESTED",full_cpu_cycle="NOT_TESTED",results=list(unique.values()))
pathlib.Path("consolidated-results.json").write_text(json.dumps(report,indent=2))
print("CONSOLIDATED_RESULTS",json.dumps({k:v for k,v in report.items() if k!="results"}))
