"""Check actual Java source inheritance for every direct item pool registration.
This is a source-level check, not a JVM startup or a full Java type checker.
"""
import re
from pathlib import Path
root=Path(__file__).resolve().parents[2]/'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
files=list(root.rglob('*.java'))
classes={}
for p in files:
    text=p.read_text(encoding='utf-8')
    m=re.search(r'\bclass\s+'+re.escape(p.stem)+r'\s+(?:extends\s+([\w.]+))?',text)
    if m: classes[p.stem]=(m.group(1),p)
category_text=(root/'items/Generator.java').read_text().split('public Class<?>[] classes;')[0]
categories=dict(re.findall(r'\b([A-Z][A-Z_0-9]+)\s*\(\s*\d+\s*,\s*\d+\s*,\s*([\w.]+)\.class\s*\)',category_text))
assert categories['FOOD']=='Food'
pattern=r'(?:ContentGame\.registerItem|\bpool)\s*\(\s*[^,]+,\s*Generator\.Category\.([A-Z_0-9]+)\s*,\s*([\w.]+)\.class'
def compatible(actual,expected):
    seen=set()
    while actual and actual not in seen:
        if actual==expected:return True
        seen.add(actual)
        actual=classes.get(actual,(None,None))[0]
    return False
n=0
for p in files:
    for pool,cls in re.findall(pattern,p.read_text(encoding='utf-8')):
        assert pool in categories,(p,pool)
        assert compatible(cls,categories[pool]),f'{p.name}: {cls} incompatible with {pool} ({categories[pool]})'
        n+=1
        print(f'{pool:10} {cls}')
assert n>=20,n
print(f'{n} direct registrations verified against source inheritance')
