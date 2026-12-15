"""Run beside an isolated, prepared NeoForge server directory supplied as argv[1]."""
from pathlib import Path
import subprocess
import sys
import time

server = Path(sys.argv[1]).resolve()
log = server / "inversion-checks.log"
command = ["java", "-Xmx2G", "-XX:ActiveProcessorCount=4",
           "@libraries/net/neoforged/neoforge/21.1.262/unix_args.txt",
           "--nogui", "--universe", ".", "--world", "inversion-test-final", "--port", "0"]
with log.open("w") as output:
    process = subprocess.Popen(command, cwd=server, stdin=subprocess.PIPE,
                               stdout=output, stderr=subprocess.STDOUT, text=True)
    try:
        deadline = time.monotonic() + 120
        while time.monotonic() < deadline and process.poll() is None:
            if "INVERSION-PASS plunder callback passes for unrelated victim" in log.read_text(errors="replace"):
                break
            time.sleep(0.5)
        if process.poll() is None:
            process.stdin.write("gamerule spawnChunkRadius 0\n")
            process.stdin.flush()
            time.sleep(6)
            process.communicate("stop\n", timeout=120)
    finally:
        if process.poll() is None:
            process.kill()
            process.wait()
checks = [line for line in log.read_text(errors="replace").splitlines() if line.startswith("INVERSION-PASS")]
print("\n".join(checks))
if process.returncode or len(checks) != 16:
    raise SystemExit("Incomplete server probe; inspect " + str(log))
