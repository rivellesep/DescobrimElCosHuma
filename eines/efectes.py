import math
import struct
import sys
import wave

RATE = 44100
OUT = sys.argv[1]


def nota(freq, durada, volum, harmonics, decaiment):
    mostres = []
    n = int(RATE * durada)
    for i in range(n):
        t = i / RATE
        atac = min(1.0, t / 0.006)
        env = atac * math.exp(-decaiment * t)
        v = 0.0
        for k, amp in enumerate(harmonics):
            v += amp * math.sin(2 * math.pi * freq * (k + 1) * t)
        mostres.append(volum * env * v)
    return mostres


def barrejar(pistes, total):
    sortida = [0.0] * int(RATE * total)
    for inici, mostres in pistes:
        o = int(RATE * inici)
        for i, v in enumerate(mostres):
            if o + i < len(sortida):
                sortida[o + i] += v
    pic = max(abs(v) for v in sortida) or 1
    return [v / pic * 0.7 for v in sortida]


def desar(nom, mostres):
    w = wave.open(OUT + '/' + nom, 'wb')
    w.setnchannels(1)
    w.setsampwidth(2)
    w.setframerate(RATE)
    w.writeframes(b''.join(struct.pack('<h', int(v * 32767)) for v in mostres))
    w.close()


marimba = [1.0, 0.0, 0.25, 0.0, 0.06]
encert = barrejar([
    (0.00, nota(1046.5, 0.5, 0.8, marimba, 9)),
    (0.09, nota(1318.5, 0.5, 0.8, marimba, 9)),
    (0.18, nota(1568.0, 0.8, 0.9, marimba, 6)),
    (0.18, nota(2093.0, 0.8, 0.25, [1.0], 7)),
], 0.95)
desar('encert.wav', encert)

suau = [1.0, 0.35, 0.12]
error = barrejar([
    (0.00, nota(392.0, 0.25, 0.8, suau, 10)),
    (0.16, nota(311.1, 0.45, 0.8, suau, 7)),
], 0.62)
desar('error.wav', error)
print('fet')
