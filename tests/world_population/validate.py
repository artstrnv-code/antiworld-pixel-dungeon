"""Headless production calendar, weather parser and geometry tests (JDK 17+)."""
from pathlib import Path
import subprocess,tempfile
here=Path(__file__).resolve().parent
base=here.parents[1]/'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
world=base/'actors/mobs/npcs/world'
with tempfile.TemporaryDirectory() as d:
    sources=[world/'WorldCalendar.java',world/'WeatherService.java',here/'WorldRulesCheck.java',here/'LayoutCheck.java']+[base/'levels/builders'/f'{n}.java' for n in ['RegionalBuilder','ReactorBuilder','DungeonStructureBuilder']]
    subprocess.run(['javac','--release','17','-d',d,*map(str,sources)],check=True)
    for cls in ['com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.WorldRulesCheck','LayoutCheck']:
        subprocess.run(['java','-Xmx512m','-cp',d,cls],check=True)
