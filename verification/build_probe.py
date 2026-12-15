"""Build a development-only probe. Arguments: mapped client JAR, cached libraries,
expanded ManasCore JAR directory, server mods directory, output probe path."""
from pathlib import Path
import os
import subprocess
import sys
import tempfile
import zipfile

root = Path(__file__).resolve().parents[1]
client, libraries, manas, mods, output = map(Path, sys.argv[1:])
jars = [client, *sorted(manas.glob("*.jar")), *sorted(libraries.rglob("*.jar")),
        *(p for p in sorted(mods.glob("*.jar")) if p.name != output.name)]
sources = sorted((root / "src").rglob("*.java")) + [root / "verification/InversionProbe.java"]
with tempfile.TemporaryDirectory() as directory:
    classes = Path(directory)
    subprocess.run(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main", "-source", "21",
                    "-target", "21", "-proc:none", "-cp", os.pathsep.join(map(str, jars)),
                    "-d", directory, *map(str, sources)], check=True)
    subprocess.run(["java", "-ea", "-cp", directory,
                    "com.vance.tensura_another.inversion.TraceChecks"], check=True)
    with zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED) as jar:
        for file in sorted(classes.rglob("*.class")):
            if file.name != "TraceChecks.class":
                jar.write(file, str(file.relative_to(classes)))
        jar.write(root / "verification/neoforge.mods.toml", "META-INF/neoforge.mods.toml")
