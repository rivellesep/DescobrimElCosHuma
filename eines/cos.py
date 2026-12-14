import os, sys, math

import cv2
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

AQUI = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1]
codi = open(os.path.join(AQUI, 'crayo.py'), encoding='utf-8').read()
codi = codi[:codi.index('# Boton')]
sys.argv = [sys.argv[0], OUT]
exec(codi)

PELL = hexc('#FDE2C4')
CABELL = hexc('#9A6235')

PUNTS = {
    'cap': (50, 10), 'front': (50, 17), 'coll': (50, 51), 'espatlla': (30, 60), 'pit': (50, 76),
    'brac_esq': (24.5, 78), 'colze': (81, 95), 'panxa': (50, 105), 'ma': (84, 131), 'cuixa': (60, 145),
    'genoll': (40, 166), 'turmell': (39, 190), 'peu': (29, 202),
}


class Mapa:
    def __init__(self, escala, ox, oy):
        self.escala = escala * 3
        self.ox, self.oy = ox * 3, oy * 3

    def __call__(self, x, y):
        return self.ox + x * self.escala, self.oy + y * self.escala


def mascara_cos(mapa, W, H, ss=2):
    m = Image.new('L', (W * ss, H * ss), 0)
    d = ImageDraw.Draw(m)
    P = lambda x, y: (mapa(x, y)[0] * ss, mapa(x, y)[1] * ss)
    R = lambda r: mapa.escala * r * ss

    def cercle(x, y, r):
        cx, cy = P(x, y)
        d.ellipse([cx - R(r), cy - R(r), cx + R(r), cy + R(r)], fill=255)

    def el(x, y, rx, ry):
        cx, cy = P(x, y)
        d.ellipse([cx - R(rx), cy - R(ry), cx + R(rx), cy + R(ry)], fill=255)

    def tub(a, b, ra, rb):
        n = 24
        for i in range(n + 1):
            t = i / n
            cercle(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, ra + (rb - ra) * t)

    d.polygon([P(*p) for p in [(27, 56), (73, 56), (76, 64), (69, 100), (70, 128), (30, 128), (31, 100), (24, 64)]], fill=255)
    cercle(31, 63, 8.5)
    cercle(69, 63, 8.5)
    d.rectangle([P(42.5, 42), P(57.5, 62)], fill=255)
    el(50, 27, 20, 22)
    for s in (-1, 1):
        x = lambda v: 50 + s * (v - 50)
        el(x(30.5), 29, 4.2, 6)
        tub((x(30), 62), (x(19), 95), 7.5, 6.5)
        tub((x(19), 95), (x(17), 121), 6.5, 6)
        cercle(x(16), 129, 8)
        cercle(x(22.5), 123.5, 3.4)
        tub((x(40), 122), (x(40), 166), 9, 8.2)
        tub((x(40), 166), (x(39), 192), 8.2, 7.2)
        el(x(35), 200, 10.5, 6.5)
    m = m.filter(ImageFilter.GaussianBlur(2.2 * ss))
    a = (np.asarray(m) > 127).astype(np.uint8)
    a = cv2.resize(a, (W, H), interpolation=cv2.INTER_NEAREST)
    return a


def dibuixar(nom, ample_dp, alt_dp, escala, ox=0.0, oy=0.0, seed=1):
    W, H = int(round(ample_dp * 3)), int(round(alt_dp * 3))
    mapa = Mapa(escala, ox, oy)
    a = mascara_cos(mapa, W, H)
    cnts, _ = cv2.findContours(a, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_NONE)
    c0 = max(cnts, key=cv2.contourArea)
    c0 = cv2.approxPolyDP(c0, 1.0, True)
    punts = [(float(p[0][0]) / 3, float(p[0][1]) / 3) for p in c0]

    c = Llenc(ample_dp, alt_dp, seed)
    D = lambda x, y: (ox + x * escala, oy + y * escala)
    g = 1.75 * escala

    c.omple(punts, PELL, forca=0.9, tremolor=0.25)

    cabell = []
    for k in range(25):
        ang = math.pi * (0.98 + 1.04 * k / 24)
        cabell.append(D(50 + 21.5 * math.cos(ang), 26 + 23 * math.sin(ang)))
    for k in range(9):
        t = k / 8
        cabell.append(D(70 - 40 * t, 19 + math.sin(t * math.pi) * 2 + (1.6 if k % 2 else 0)))
    c.omple(cabell, CABELL, forca=0.85, tremolor=0.2)

    tros = []
    actual = []
    for p in punts + [punts[0]]:
        if p[1] >= alt_dp - 1 or p[0] <= 0.5 or p[0] >= ample_dp - 0.5:
            if len(actual) > 1:
                tros.append(actual)
            actual = []
        else:
            actual.append(p)
    if len(actual) > 1:
        tros.append(actual)
    for t in tros:
        c.traç(t, gruix=g, tremolor=0.3, freq=3)
    c.traç(cabell[24:] + [cabell[0]], gruix=g * 0.55, tremolor=0.15)

    for s in (-1, 1):
        c.omple(c.cercle(*D(50 + s * 7.5, 30), 2.1 * escala, 14), FOSC, forca=1.0, ratllat=False)
        c.omple(c.cercle(*D(50 + s * 11.5, 36), 2.8 * escala, 14), hexc('#F4A3AE'), forca=0.45, ratllat=False)
        c.traç(c.el·lipse(*D(50 + s * 20.5, 29.5), 1.6 * escala, 2.8 * escala, 14), gruix=g * 0.45, tancat=True, color=hexc('#E0A889'))
    cx, cy = D(50, 34)
    c.traç(c.cercle(cx, cy, 5.5 * escala, 14, 0.1, 0.4), gruix=g * 0.55, tremolor=0.12)
    nx, ny = D(50, 106)
    c.traç(c.cercle(nx, ny, 1.4 * escala, 10, 0.05, 0.45), gruix=g * 0.4, tremolor=0.05)
    for s in (-1, 1):
        kx, ky = D(50 + s * 10, 166)
        c.traç(c.cercle(kx, ky - 1.5 * escala, 3 * escala, 10, 0.15, 0.35), gruix=g * 0.35, tremolor=0.05, color=hexc('#D9A080'))

    c.imatge().save(os.path.join(OUT, nom))


dibuixar('cos_huma_gran.png', 234.3, 515.3, 2.343)
dibuixar('cos_huma_borros.png', 227, 482, 2.191, ox=(227 - 219.1) / 2)
dibuixar('cos_huma.png', 260, 468, 2.6, seed=3)
dibuixar(os.path.join(AQUI, 'fonts', 'cos_puzzle_dibuix.png'), 158, 347.7, 1.58, seed=5)

for nom, esc, ox, oy in (('pronunciacio', 2.343, 62, 0), ('relaciona', 2.191, 40.2 + (227 - 219.1) / 2, 0)):
    print(nom, {k: (round(ox + x * esc, 1), round(oy + y * esc, 1)) for k, (x, y) in PUNTS.items()})
print('fet')
