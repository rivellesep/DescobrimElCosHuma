import asyncio
import os
import subprocess
import sys
import tempfile

import edge_tts

RES = sys.argv[1]
NOMES = sys.argv[2:]

TEXTOS = {
    'cap': ('El cap', 'Head'),
    'espatlla': ("L'espatlla", 'Shoulder'),
    'pit': ('El pit', 'Chest'),
    'colze': ('El colze', 'Elbow'),
    'panxa': ('La panxa', 'Tummy'),
    'ma': ('La mà', 'Hand'),
    'cuixa': ('La cuixa', 'Thigh'),
    'turmell': ('El turmell', 'Ankle'),
    'coll': ('El coll', 'Neck'),
    'genoll': ('El genoll', 'Knee'),
    'peu': ('El peu', 'Foot'),
    'brac': ('El braç', 'Arm'),
    'ull': ("L'ull", 'Eye'),
    'nas': ('El nas', 'Nose'),
    'boca': ('La boca', 'Mouth'),
    'orella': ("L'orella", 'Ear'),
    'front': ('El front', 'Forehead'),
    'toca_nas': ("Toca't el nas!", 'Touch your nose!'),
    'toca_cap': ("Toca't el cap!", 'Touch your head!'),
    'toca_panxa': ("Toca't la panxa!", 'Touch your tummy!'),
    'toca_orella': ("Toca't l'orella!", 'Touch your ear!'),
    'toca_genoll': ("Toca't el genoll!", 'Touch your knee!'),
    'toca_espatlles': ("Toca't les espatlles!", 'Touch your shoulders!'),
    'toca_peus': ("Toca't els peus!", 'Touch your feet!'),
    'aixeca_bracos': ('Aixeca els braços!', 'Raise your arms!'),
    'mou_cap': ('Mou el cap!', 'Shake your head!'),
    'salta': ('Salta!', 'Jump!'),
    'pica_mans': ('Pica de mans!', 'Clap your hands!'),
    'fes_volta': ('Fes una volta!', 'Turn around!'),
    'pica_peus': ('Pica de peus!', 'Stamp your feet!'),
    'obre_boca': ('Obre la boca!', 'Open your mouth!'),
    'molt_be': ('Molt bé!', 'Well done!'),
}

VEUS = [('raw', 'ca-ES-JoanaNeural', 0, '-15%'), ('raw-en', 'en-US-JennyNeural', 1, '-15%')]

FILTRE = 'adelay=200:all=1,apad=pad_dur=0.4,loudnorm=I=-16:TP=-1.5:LRA=11,aresample=44100'


async def generar():
    tmp = tempfile.mkdtemp()
    for carpeta, veu, idx, velocitat in VEUS:
        dir = os.path.join(RES, carpeta)
        os.makedirs(dir, exist_ok=True)
        for clau, textos in TEXTOS.items():
            if NOMES and carpeta not in NOMES:
                continue
            for ext in ('.wav', '.mp3', '.ogg'):
                vell = os.path.join(dir, clau + ext)
                if os.path.exists(vell):
                    os.remove(vell)
            brut = os.path.join(tmp, carpeta + '_' + clau + '.mp3')
            for intent in range(6):
                try:
                    await edge_tts.Communicate(textos[idx], veu, rate=velocitat).save(brut)
                    break
                except Exception as e:
                    print('reintent', clau, type(e).__name__)
                    await asyncio.sleep(3 + intent * 3)
            subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', brut, '-af', FILTRE,
                            '-ac', '1', '-c:a', 'libvorbis', '-q:a', '7', os.path.join(dir, clau + '.ogg')], check=True)
            print(carpeta, clau)
            await asyncio.sleep(0.6)


asyncio.run(generar())
