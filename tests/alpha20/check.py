#!/usr/bin/env python3
"Run isolated intro API, translation and sprite-matrix checks (JDK 11+, Python 3)."
from pathlib import Path
import re, subprocess, tempfile, shutil, json, struct, zlib
root=Path(__file__).resolve().parents[2]
base="com.shatteredpixel.shatteredpixeldungeon"
src=root/"core/src/main/java"/Path(base.replace(".","/"))
api=src/"content/RegionIntroAPI.java"
registrations={}
for key, types in re.findall(r'register\("([a-z_]+)", ([^;]+)\);',api.read_text(encoding="utf-8")):
    for typ in re.findall(r'(\w+)\.class',types): registrations[typ]=key
assert len(set(registrations.values()))==14
# Level fixtures preserve the actual top-level inheritance relationships; no graphics or actor simulation.
parents={}
for p in (src/"levels").glob("*Level.java"):
    m=re.search(r'public (?:abstract )?class (\w+) extends (\w+)',p.read_text(encoding="utf-8"))
    if m: parents[m[1]]=m[2]
parents["Level"]=None
names=set(registrations)|{"SewerLevel","PrisonLevel","CavesLevel","CityLevel","HallsLevel","SewerBossLevel","PrisonBossLevel","CavesBossLevel","CityBossLevel","HallsBossLevel","LastLevel","MiningLevel","VaultLevel","IceGolemBossLevel","GnomeBossLevel","RatCityBossLevel","ForgeBossLevel","MirrorBossLevel","BarberBossLevel"}
for name in list(names):
    typ=name
    while parents.get(typ):
        typ=parents[typ];names.add(typ)
def expect(typ):
    while typ:
        if typ in registrations:return '"'+registrations[typ]+'"'
        typ=parents.get(typ)
    return "null"
with tempfile.TemporaryDirectory() as d:
    work=Path(d)
    def put(rel, text):
        p=work/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(text,encoding="utf-8");return p
    for typ in names:
        if typ=="Level": parent=""
        else: parent=" extends "+parents[typ]
        put(typ+".java",f"package {base}.levels; public class {typ}{parent} {{}}")
    put("RouteGame.java",f"package {base}.routes; public final class RouteGame {{ public static RouteRun run=new RouteRun(x->false); public static RouteRegistry.Context context(){{return run;}} public static void recordEvent(String s){{run.record(s);}} }}")
    put("Messages.java",f"package {base}.messages; public final class Messages {{public static String get(String key){{return key;}}}}")
    assertions="\n".join(f'check(new {typ}(),{expect(typ)});' for typ in sorted(names))
    put("IntroTest.java",f'''import {base}.levels.*;
import {base}.content.RegionIntroAPI;
import {base}.routes.*;
import java.util.Objects;
public class IntroTest {{
  static int n;
  static void yes(boolean v){{if(!v)throw new AssertionError("check "+n);n++;}}
  static void check(Level l,String id){{yes(Objects.equals(id,RegionIntroAPI.region(l)));yes(RegionIntroAPI.nativeDocuments(l)==(id==null));}}
  public static void main(String[] args){{
    {assertions}
    Level r=new RatCityTownLevel();
    yes("rat_city".equals(RegionIntroAPI.claim(r)));
    yes(RegionIntroAPI.claim(new RatCityBossLevel())==null);
    yes("wish_forge".equals(RegionIntroAPI.claim(new ForgeLevel())));
    String[] saved=RouteGame.run.events(); RouteGame.run.reset(); RouteGame.run.restore(saved,new String[0],"");
    yes(RegionIntroAPI.claim(r)==null);yes(RegionIntroAPI.claim(new ForgeBossLevel())==null);
    RouteGame.run.reset();yes("rat_city".equals(RegionIntroAPI.claim(r)));
    yes(RegionIntroAPI.claim(new PrisonLevel())==null);
    yes("scenes.regionintroapi.rat_city".equals(RegionIntroAPI.text("rat_city")));
    RouteRegistry<Level> graph=new RouteRegistry<>();graph.registerRegion("test");graph.registerFloor(new RouteRegistry.Floor<>("test.1","test",new RouteRegistry.Address(1,0),false,false,Level::new));
    yes(graph.floors().size()==1);try{{graph.floors().clear();throw new AssertionError();}}catch(UnsupportedOperationException expected){{n++;}}
    System.out.println("Intro API fixture checks: "+n);
  }}
}}
''')
    subprocess.run(["javac","--release","11","-encoding","UTF-8","-d",str(work),str(api),str(src/"routes/RouteRegistry.java"),str(src/"routes/RouteRun.java")]+[str(p) for p in work.glob("*.java")],check=True)
    subprocess.run(["java","-cp",str(work),"IntroTest"],check=True)
# Verify exact key prefix and literal ellipsis in both languages.
assets=root/"core/src/main/assets"
for suffix in ("","_ru"):
    p=assets/f"messages/scenes/scenes{suffix}.properties"
    rows=[line.split("=",1) for line in p.read_text(encoding="utf-8").splitlines() if line.startswith("scenes.regionintroapi.")]
    assert len(rows)==14 and len(dict(rows))==14
    assert {k.split(".")[-1] for k,v in rows}==set(registrations.values())
    assert dict(rows)["scenes.regionintroapi.barber_catacombs"]=="..."
    assert all(v.strip() for k,v in rows)
    p=assets/f"messages/windows/windows{suffix}.properties"
    rows=[line.split("=",1) for line in p.read_text(encoding="utf-8").splitlines() if line.startswith("windows.wndforkdebug.")]
    assert len(rows)==len(dict(rows))
    for k in ("convert_desc","god_on","god_off","god_enabled","god_disabled","teleport_choose","teleport_manual","teleport_region","teleport_variant","teleport_blocked"):
        assert dict(rows)["windows.wndforkdebug."+k].strip()
# Matrix and frame bounds. PNG byte-for-byte pixel comparison is performed in packaging with Pillow.
m=json.loads((root/"docs/assets/alpha20/gaunt_albino_rat_matrix.json").read_text())
assert (m["width"],m["height"],m["frame_width"],m["frame_height"])==(240,16,16,16)
assert len(m["pixels"])==16 and all(len(r)==240 for r in m["pixels"])
assert all(str(i) in m["palette"] for row in m["pixels"] for i in row)
assert set(i for a in m["animations"].values() for i in a)==set(range(15))
assert "available(){return false;}" in (root/"core/src/release/java"/Path(base.replace(".","/"))/"debug/DevToolsAPI.java").read_text()
print("Localization: 28 region strings and 20 developer strings checked; matrix: 3840 positions; release boundary checked.")
