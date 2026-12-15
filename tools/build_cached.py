"""Build against an already installed and mapped 1.21.1 runtime using Java 21.
Arguments: mapped client JAR, server libraries directory, mods directory,
directory of extracted compile-time modules (ManasCore and MixinExtras).
"""
from pathlib import Path
import os,sys,subprocess,tempfile,tomllib,zipfile
root=Path(__file__).resolve().parents[1]
client,libs,mods,modules=map(Path,sys.argv[1:])
server=libs/'net/neoforged/neoforge/21.1.262/neoforge-21.1.262-server.jar'
mod_jars = [jar for jar in sorted(mods.glob('*.jar'))
            if not jar.name.startswith('tensura-another') and 'probe' not in jar.name]
cp=[server,client,*sorted(modules.glob('*.jar')),*sorted(libs.rglob('*.jar')),*mod_jars]
sources=sorted((root/'src/main/java').rglob('*.java'))
with tempfile.TemporaryDirectory() as tmp:
    subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','21','-target','21','-proc:none','-classpath',os.pathsep.join(map(str,cp)),'-d',tmp,*map(str,sources)],check=True)
    with (root/'src/main/resources/META-INF/neoforge.mods.toml').open('rb') as metadata:
        version = tomllib.load(metadata)['mods'][0]['version']
    jar=root/'build/libs'/f'tensura-another-{version}.jar'
    jar.parent.mkdir(parents=True,exist_ok=True)
    with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED) as output:
        for folder in (Path(tmp),root/'src/main/resources'):
            for file in sorted(folder.rglob('*')):
                if file.is_file(): output.write(file,file.relative_to(folder))
    print(jar)
