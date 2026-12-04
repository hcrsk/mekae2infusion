"""Repeat only the three anomalous cases with the SAME prepared production/harness bytes.
No production classes or dependency versions are changed. Network reads get bounded retries.
"""
import pathlib,sys
source=pathlib.Path("ci/compat/run.py").read_text()
start=source.index("def get(url):")
end=source.index("def artifact(file):",start)
source=source[:start]+'''def get(url):
    for attempt in range(3):
        try:
            with urllib.request.urlopen(urllib.request.Request(url,headers={"User-Agent":"hcrsk-compat-ci/1"}),timeout=90) as r:
                return r.read()
        except Exception:
            if attempt == 2: raise
            time.sleep(2**attempt)
'''+source[end:]
source=source.replace("# Bounded shards.",'''cases=json.loads(pathlib.Path("ci/retest/cases.json").read_text())
# Bounded shards.''')
sys.argv=["ci/compat/run.py","targeted-retest"]
exec(compile(source,"ci/compat/run.py","exec"),{"__name__":"__main__"})
