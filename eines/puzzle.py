import os, sys, math

AQUI = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1]
COS = sys.argv[2]
codi = open(os.path.join(AQUI, 'crayo.py'), encoding='utf-8').read()
codi = codi[:codi.index('# Boton')]
sys.argv = [sys.argv[0], OUT]
exec(codi)

from PIL import Image

AMPLE, ALT = 852, 1134


def amb_fons(img, marge):
    fons = Image.new('RGBA', (AMPLE, ALT), (255, 255, 255, 255))
    escala = min((AMPLE - 2 * marge) / img.width, (ALT - 2 * marge) / img.height)
    img = img.resize((int(img.width * escala), int(img.height * escala)), Image.LANCZOS)
    fons.alpha_composite(img, ((AMPLE - img.width) // 2, (ALT - img.height) // 2))
    return fons


cos = Image.open(COS).convert('RGBA')
amb_fons(cos, 40).save(os.path.join(OUT, 'puzzle_tot.png'))
amb_fons(cos.crop((0, 240, cos.width, cos.height)), 40).save(os.path.join(OUT, 'puzzle_cos.png'))

W, H = AMPLE / 3, ALT / 3
c = Llenc(W, H, 77)
cx, cy = W / 2, H / 2 + 14
PELL = hexc('#FDE2C4')

for s in (-1, 1):
    orella = c.el·lipse(cx + s * 108, cy + 4, 18, 28, 30)
    c.omple(orella, PELL, forca=0.85)
    c.traç(orella, gruix=4.6, tancat=True)
    c.traç(c.el·lipse(cx + s * 108, cy + 4, 8, 15, 20), gruix=2.8, tancat=True, color=hexc('#E0A889'))

coll = [(cx - 34, cy + 110), (cx + 34, cy + 110), (cx + 40, H - 4), (cx - 40, H - 4)]
c.omple(coll, PELL, forca=0.85)
c.traç([(cx - 34, cy + 110), (cx - 40, H - 4)], gruix=4.6)
c.traç([(cx + 34, cy + 110), (cx + 40, H - 4)], gruix=4.6)

cara = c.el·lipse(cx, cy, 100, 124, 60)
c.omple(cara, PELL, forca=0.9)
c.traç(cara, gruix=5.0, tancat=True)

cabell = [(cx - 104, cy - 10)]
for k in range(19):
    a = math.pi + k * math.pi / 18
    cabell.append((cx + 106 * math.cos(a), cy - 18 + 120 * math.sin(a)))
cabell += [(cx + 104, cy - 10), (cx + 80, cy - 60), (cx + 40, cy - 78), (cx, cy - 70), (cx - 40, cy - 82), (cx - 84, cy - 56)]
c.omple(cabell, hexc('#9A6235'), forca=0.85)
c.traç(cabell, gruix=4.0, tancat=True)

for s in (-1, 1):
    ex, ey = cx + s * 40, cy - 6
    ull = c.el·lipse(ex, ey, 20, 15, 30)
    c.omple(ull, hexc('#FFFFFF'), forca=1.0, ratllat=False)
    c.traç(ull, gruix=3.6, tancat=True)
    c.omple(c.cercle(ex + 2, ey + 1, 8.5, 20), hexc('#5A8FD6'), forca=0.9, ratllat=False)
    c.omple(c.cercle(ex + 2, ey + 1, 4.5, 16), FOSC, forca=1.0, ratllat=False)
    c.traç([(ex - 22, ey - 32), (ex, ey - 38), (ex + 22, ey - 32)], gruix=4.8, color=hexc('#7A4A2A'))
    c.omple(c.cercle(cx + s * 62, cy + 42, 14, 20), hexc('#F4A3AE'), forca=0.45, ratllat=False)

c.traç([(cx + 2, cy + 6), (cx - 8, cy + 38), (cx + 8, cy + 42)], gruix=4.2)
boca = [(cx - 38, cy + 64)]
for k in range(13):
    a = k * math.pi / 12
    boca.append((cx - 38 * math.cos(a), cy + 64 + 26 * math.sin(a)))
c.omple(boca, hexc('#E2626B'), forca=0.8)
c.traç(boca, gruix=4.2, tancat=True)
c.omple([(cx - 20, cy + 82), (cx + 20, cy + 82), (cx + 12, cy + 89), (cx - 12, cy + 89)], hexc('#F4A3AE'), forca=0.7, ratllat=False)

cara_img = c.imatge()
amb_fons(cara_img, 24).save(os.path.join(OUT, 'puzzle_cara.png'))
cara_img.crop((6, 189, 846, 993)).save(os.path.join(OUT, 'cara_pronunciacio.png'))
print('fet')
