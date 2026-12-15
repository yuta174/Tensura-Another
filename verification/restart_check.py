"""Run from a disposable NeoForge server installation containing the production and skillprobe JARs."""
from pathlib import Path
import subprocess
import time
import uuid

world = "field-restart-" + uuid.uuid4().hex
for phase in ("write", "read"):
    path = Path(world + "-" + phase + ".log")
    marker = "RESTART-DONE " + phase
    with path.open("w") as output:
        with subprocess.Popen([
            "java", "-Xmx2G", "-XX:ActiveProcessorCount=4", "-Dinversion.restart=" + phase,
            "@libraries/net/neoforged/neoforge/21.1.262/unix_args.txt",
            "--world", world, "--port", "0", "--nogui",
        ], stdout=output, stderr=subprocess.STDOUT, stdin=subprocess.PIPE, text=True) as process:
            try:
                for _ in range(300):
                    time.sleep(.5)
                    log = path.read_text(errors="replace")
                    if marker in log or "AssertionError" in log or process.poll() is not None:
                        break
                if process.poll() is None:
                    process.communicate("stop\n", timeout=90)
            finally:
                if process.poll() is None:
                    process.kill()
            if process.returncode or marker not in path.read_text():
                raise SystemExit("Restart check failed in " + str(path))
    print(path, flush=True)
