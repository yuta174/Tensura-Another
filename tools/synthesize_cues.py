"""Generate original Tensura Another sounds. Requires numpy and ffmpeg with libvorbis."""
from pathlib import Path
import subprocess
import json
import numpy as np

root = Path(__file__).resolve().parents[1] / "src/main/resources/assets/tensura_another"
rate = 44100
# Name, length, successive pitches, bend (octaves), upper partial ratio.
motifs = [
    ("sakanade", .81, [590, 441, 590], -.65, 1.502),
    ("authority", 1.05, [110, 165, 247, 220], .12, 2.01),
    ("law", .74, [147, 220, 294], -.08, 3.01),
    ("vector", .44, [780, 220, 820], -.7, 1.414),
    ("causal", 1.19, [330, 247, 165, 247, 330], .32, 2.006),
    ("world", 1.52, [98, 147, 196, 294], .06, 1.501),
    ("release", .84, [392, 330, 262, 196], -.09, 2.99),
    ("denied", .28, [185, 174], -.12, 2.73),
    ("perception", .90, [196, 370, 294], -.32, 1.501),
]

def encode(name, samples):
    channels = 1 if samples.ndim == 1 else samples.shape[1]
    subprocess.run(["ffmpeg","-loglevel","error","-y","-f","f32le","-ar",str(rate),
                    "-ac",str(channels),"-i","pipe:0","-c:a","libvorbis","-q:a","5",
                    str(root/"sounds"/(name+".ogg"))],input=samples.astype("<f4").tobytes(),check=True)

def render():
    (root/"sounds").mkdir(exist_ok=True)
    events = {}
    for name, duration, notes, bend, partial in motifs:
        t=np.arange(round(duration*rate))/rate
        mono=np.zeros_like(t)
        for n,frequency in enumerate(notes):
            age=t-duration*.56*n/max(1,len(notes)-1)
            a=np.maximum(0,age)
            phase=2*np.pi*np.cumsum(frequency*2**(bend*np.exp(-13*a)))/rate
            envelope=(1-np.exp(-a*95))*np.exp(-a/(duration*.22))*(age>=0)
            mono+=envelope*(np.sin(phase)+.26*np.sin(partial*phase)+.08*np.sin(3.97*phase))
        mono*=np.minimum(1,(duration-t)/.075)
        mono*=.65/max(abs(mono))
        encode(name,mono)
        events[name]={"subtitle":"subtitles.tensura_another."+name,"sounds":["tensura_another:"+name]}
        if name=="sakanade":
            pan=.5+.45*np.sin(2*np.pi*t/duration)
            encode("sakanade_inner",np.stack([mono*np.sqrt(1-pan),mono*np.sqrt(pan)],axis=1))
            events["sakanade_inner"]={"subtitle":"subtitles.tensura_another.sakanade","sounds":["tensura_another:sakanade_inner"]}
    (root/"sounds.json").write_text(json.dumps(events,indent=2)+"\n")

if __name__=="__main__":
    render()
