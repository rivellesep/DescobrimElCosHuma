import math, random, sys, os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

OUT = sys.argv[1]
DP = 3
SS = 2

FOSC = (59, 47, 74)
BLANC = (255, 253, 247)


def hexc(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


class Llenc:
    def __init__(self, w_dp, h_dp, seed=1):
        self.w = int(round(w_dp * DP))
        self.h = int(round(h_dp * DP))
        self.W = self.w * SS
        self.H = self.h * SS
        self.img = np.zeros((self.H, self.W, 4), dtype=np.float32)
        self.rng = random.Random(seed)
        nrng = np.random.default_rng(seed)
        n = Image.fromarray((nrng.random((self.H, self.W)) * 255).astype(np.uint8))
        g1 = np.asarray(n.filter(ImageFilter.GaussianBlur(0.9 * SS)), dtype=np.float32) / 255.0
        n2 = Image.fromarray((nrng.random((self.H // 4 + 1, self.W // 4 + 1)) * 255).astype(np.uint8)).resize((self.W, self.H), Image.BICUBIC)
        g2 = np.asarray(n2, dtype=np.float32) / 255.0
        g = 0.7 * g1 + 0.3 * g2
        g = (g - g.mean()) / (g.std() + 1e-6)
        self.gra = g

    def p(self, v):
        return v * DP * SS

    def _textura(self, forca):
        return np.clip(0.5 + self.gra * 0.35 + (forca - 0.5), 0, 1)

    def _compon(self, mask, color, alpha):
        a = mask * alpha
        a = np.clip(a, 0, 1)[..., None]
        c = np.array(color, dtype=np.float32)[None, None, :] / 255.0
        dst = self.img
        out_a = a + dst[..., 3:4] * (1 - a)
        out_c = (c * a + dst[..., :3] * dst[..., 3:4] * (1 - a)) / np.maximum(out_a, 1e-6)
        self.img = np.concatenate([out_c, out_a], axis=2)

    def _soroll(self, n, amp, freq=1.0):
        fases = [self.rng.uniform(0, 6.28) for _ in range(3)]
        fr = [freq * f for f in (0.9, 2.3, 5.1)]
        am = [amp, amp * 0.45, amp * 0.2]
        return [sum(am[k] * math.sin(fr[k] * i / max(n, 1) * 6.28 + fases[k]) for k in range(3)) for i in range(n)]

    def _densifica(self, pts, tancat):
        pts = [(self.p(x), self.p(y)) for x, y in pts]
        if tancat:
            pts = pts + [pts[0]]
        res = []
        for i in range(len(pts) - 1):
            x0, y0 = pts[i]
            x1, y1 = pts[i + 1]
            d = math.hypot(x1 - x0, y1 - y0)
            n = max(1, int(d / 1.5))
            for k in range(n):
                t = k / n
                res.append((x0 + (x1 - x0) * t, y0 + (y1 - y0) * t))
        res.append(pts[-1])
        return res

    def _tremola(self, pts, amp_dp, freq):
        n = len(pts)
        sx = self._soroll(n, self.p(amp_dp), freq)
        sy = self._soroll(n, self.p(amp_dp), freq)
        return [(pts[i][0] + sx[i], pts[i][1] + sy[i]) for i in range(n)]

    def traç(self, pts, color=FOSC, gruix=2.2, tremolor=0.6, tancat=False, forca=0.8, freq=1.5, passades=1):
        for pas in range(passades):
            d = self._densifica(pts, tancat)
            d = self._tremola(d, tremolor * (1 + pas * 0.6), freq + pas)
            m = Image.new('L', (self.W, self.H), 0)
            dr = ImageDraw.Draw(m)
            gr = self._soroll(len(d), 0.18, 2.0)
            for i, (x, y) in enumerate(d):
                r = self.p(gruix) / 2 * (1 + gr[i])
                dr.ellipse([x - r, y - r, x + r, y + r], fill=255)
            mask = np.asarray(m, dtype=np.float32) / 255.0
            f = forca if pas == 0 else forca * 0.55
            self._compon(mask, color, self._textura(f))

    def omple(self, pts, color, forca=0.55, tremolor=0.5, ratllat=True, llis=None):
        d = self._densifica(pts, True)
        d = self._tremola(d, tremolor, 1.2)
        m = Image.new('L', (self.W, self.H), 0)
        ImageDraw.Draw(m).polygon(d, fill=255)
        mask = np.asarray(m.filter(ImageFilter.GaussianBlur(0.6 * SS)), dtype=np.float32) / 255.0
        tex = self._textura(forca) if llis is None else llis
        if ratllat:
            yy, xx = np.mgrid[0:self.H, 0:self.W]
            per = self.p(2.6)
            ang = self.rng.uniform(0.5, 0.9)
            ratlla = 0.82 + 0.18 * np.sin((xx * math.cos(ang) + yy * math.sin(ang)) / per * 6.28)
            tex = tex * ratlla
        self._compon(mask, color, tex)

    def cercle(self, cx, cy, r, n=48, inici=0.0, fi=1.0):
        return [(cx + r * math.cos(6.28 * (inici + (fi - inici) * i / n)), cy + r * math.sin(6.28 * (inici + (fi - inici) * i / n))) for i in range(n + 1)]

    def el·lipse(self, cx, cy, rx, ry, n=48):
        return [(cx + rx * math.cos(6.28 * i / n), cy + ry * math.sin(6.28 * i / n)) for i in range(n)]

    def rect_arrodonit(self, x0, y0, x1, y1, r, n=10):
        pts = []
        for cx, cy, a0 in ((x1 - r, y0 + r, -0.25), (x1 - r, y1 - r, 0.0), (x0 + r, y1 - r, 0.25), (x0 + r, y0 + r, 0.5)):
            for i in range(n + 1):
                a = (a0 + 0.25 * i / n) * 6.28
                pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
        return pts

    def imatge(self):
        arr = np.clip(self.img * 255, 0, 255).astype(np.uint8)
        im = Image.fromarray(arr, 'RGBA')
        return im.resize((self.w, self.h), Image.LANCZOS)

    def desa(self, nom):
        self.imatge().save(os.path.join(OUT, nom + '.png'))

    def desa_9patch(self, nom, estira_x, estira_y, contingut_x, contingut_y):
        im = self.imatge()
        w, h = im.size
        arr = np.array(im)
        arr[..., 3] = np.where(arr[..., 3] < 8, 0, arr[..., 3])
        im = Image.fromarray(arr, 'RGBA')
        out = Image.new('RGBA', (w + 2, h + 2), (0, 0, 0, 0))
        out.paste(im, (1, 1))
        px = out.load()
        negre = (0, 0, 0, 255)
        for x in range(int(estira_x[0] * DP), int(estira_x[1] * DP)):
            px[x + 1, 0] = negre
        for y in range(int(estira_y[0] * DP), int(estira_y[1] * DP)):
            px[0, y + 1] = negre
        for x in range(int(contingut_x[0] * DP), int(contingut_x[1] * DP)):
            px[x + 1, h + 1] = negre
        for y in range(int(contingut_y[0] * DP), int(contingut_y[1] * DP)):
            px[w + 1, y + 1] = negre
        out.save(os.path.join(OUT, nom + '.9.png'))


def raigs(c, cx, cy, r0, r1, angles, color=hexc('#F5C936'), gruix=2.0):
    for a in angles:
        a = math.radians(a)
        c.traç([(cx + r0 * math.cos(a), cy + r0 * math.sin(a)), (cx + r1 * math.cos(a), cy + r1 * math.sin(a))], color=color, gruix=gruix, tremolor=0.25)


# Boton
def boto(nom, farcit, seed):
    w, h = 60, 34
    c = Llenc(w, h, seed)
    forma = c.rect_arrodonit(3, 3, w - 4, h - 4.5, 13.5)
    c.omple(forma, farcit, forca=0.6, ratllat=True, llis=1.0 if farcit == BLANC else None)
    c.traç(forma, gruix=1.6, tremolor=0.45, tancat=True, forca=0.85, passades=2)
    c.desa_9patch(nom, (22, 38), (15, 19), (14, w - 14), (4, h - 6))


boto('boto_crayo', BLANC, 11)
boto('boto_crayo_pulsat', hexc('#F6D77A'), 12)


# Tarjeta
c = Llenc(64, 64, 21)
forma = c.rect_arrodonit(4, 4, 57, 57, 14)
ombra = [(x + 3.5, y + 4) for x, y in forma]
c.omple(ombra, FOSC, ratllat=False, tremolor=0.6, llis=0.22)
c.omple(forma, hexc('#FFFBF2'), ratllat=False, tremolor=0.6, llis=1.0)
c.traç(forma, gruix=1.9, tremolor=0.7, tancat=True, forca=0.8, passades=2)
c.desa_9patch('targeta_crayo', (21, 41), (21, 41), (12, 51), (10, 50))


# Subrayados
colors = {
    'rosa': '#F4A3AE', 'groc': '#F6D77A', 'verd': '#B9E29A',
    'lila': '#D3A3E6', 'turquesa': '#97DDC6', 'verd_fosc': '#AFD98A'
}
seed = 31
for nom, col in colors.items():
    w, h = 64, 30
    c = Llenc(w, h, seed)
    seed += 1
    forma = [(4, 6), (22, 4.5), (42, 5.5), (w - 4, 4), (w - 2.5, 15), (w - 5, h - 5), (42, h - 4), (22, h - 5.5), (3, h - 4), (5, 15)]
    c.omple(forma, hexc(col), forca=0.75, tremolor=0.9)
    for k in range(3):
        y = 9 + k * 6
        c.traç([(7, y), (w - 7, y + 1.5)], color=hexc(col), gruix=4.5, tremolor=0.8, forca=0.35)
    c.desa_9patch('subratllat_' + nom, (24, 40), (13, 17), (8, w - 8), (3, h - 3))


# Flecha
c = Llenc(24, 24, 41)
c.traç([(8, 5), (16.5, 12), (8, 19)], gruix=3.0, tremolor=0.3, forca=0.9)
c.desa('ic_crayo_fletxa')


# Casa
c = Llenc(64, 64, 51)
c.omple(c.cercle(50, 13, 7, 30), hexc('#F5C936'), forca=0.75)
c.traç(c.cercle(50, 13, 7, 30), color=hexc('#E8A21A'), gruix=1.6)
raigs(c, 50, 13, 10, 14, [-150, -100, -50, 0, 40, 90, 140])
paret = [(14, 34), (46, 34), (46, 58), (14, 58)]
c.omple(paret, hexc('#F6DDB0'), forca=0.7)
teulada = [(9, 35), (30, 16), (51, 35)]
c.omple(teulada, hexc('#E8603C'), forca=0.7)
porta = [(20, 43), (29, 43), (29, 58), (20, 58)]
c.omple(porta, hexc('#9A6235'), forca=0.75)
fin = [(34, 40), (42, 40), (42, 48), (34, 48)]
c.omple(fin, hexc('#7FCBEF'), forca=0.75)
c.traç(paret, gruix=2.0, tancat=True)
c.traç(teulada, gruix=2.2, tancat=True)
c.traç(porta, gruix=1.6, tancat=True)
c.traç(fin, gruix=1.5, tancat=True)
c.traç([(38, 40), (38, 48)], gruix=1.2)
c.traç([(34, 44), (42, 44)], gruix=1.2)
c.traç([(6, 58.5), (58, 58.5)], color=hexc('#7DBF5A'), gruix=2.4)
c.desa('ic_crayo_casa')


# Microfono
c = Llenc(64, 64, 61)
cap = c.rect_arrodonit(20, 6, 36, 34, 8)
c.omple(cap, hexc('#6E5C80'), forca=0.75)
c.traç(cap, gruix=2.0, tancat=True)
for y in (13, 19, 25):
    c.traç([(22, y), (34, y)], color=hexc('#A99BB8'), gruix=1.0, tremolor=0.2)
c.traç(c.cercle(28, 26, 13, 24, 0.0, 0.5), gruix=2.0)
c.traç([(28, 39), (28, 50)], gruix=2.2)
c.traç([(19, 52), (37, 52)], gruix=2.4)
for r in (6, 11, 16):
    c.traç(c.cercle(38, 20, r, 16, -0.12, 0.12), color=hexc('#F5C936'), gruix=2.2, tremolor=0.3)
c.desa('ic_crayo_microfon')


# Cara
c = Llenc(64, 64, 71)
raigs(c, 30, 34, 26, 31, [-160, -135, -110, -85])
cara = c.cercle(33, 36, 20, 40)
c.omple(cara, hexc('#FCD9A8'), forca=0.75)
cabell = [(15, 30), (18, 20), (26, 14), (36, 13), (46, 17), (52, 27), (46, 24), (40, 21), (33, 23), (25, 22), (19, 27)]
c.omple(cabell, hexc('#9A6235'), forca=0.75)
c.traç(cara, gruix=2.0, tancat=True)
c.traç(cabell, gruix=1.4, tancat=True)
c.omple(c.cercle(26, 35, 1.8, 12), FOSC, forca=1.0, ratllat=False)
c.omple(c.cercle(40, 35, 1.8, 12), FOSC, forca=1.0, ratllat=False)
c.traç(c.cercle(33, 39, 8, 16, 0.08, 0.42), gruix=1.8)
c.omple(c.cercle(21, 42, 3, 12), hexc('#F4A3AE'), forca=0.5, ratllat=False)
c.omple(c.cercle(45, 42, 3, 12), hexc('#F4A3AE'), forca=0.5, ratllat=False)
c.desa('ic_crayo_cara')


# Grafico
c = Llenc(64, 64, 81)
barres = [('#F07C93', 22), ('#F2A33A', 30), ('#F5D24A', 38), ('#7DC95E', 46), ('#56A8E3', 54)]
for i, (col, alt) in enumerate(barres):
    x0 = 7 + i * 10.5
    b = [(x0, 58 - alt), (x0 + 8, 58 - alt), (x0 + 8, 58), (x0, 58)]
    c.omple(b, hexc(col), forca=0.75)
    c.traç(b, gruix=1.5, tancat=True)
c.traç([(4, 58.5), (61, 58.5)], gruix=2.2)
c.desa('ic_crayo_grafic')


# Alumnos
c = Llenc(72, 64, 91)
raigs(c, 36, 30, 22, 27, [-150, -125, -55, -30])
nens = [(15, 36, '#F2A33A', '#9A6235', 9), (36, 30, '#7DC95E', '#3B2F4A', 10.5), (57, 36, '#F07C93', '#F5D24A', 9)]
for cx, cy, roba, cab, r in nens:
    cos = [(cx - r - 2, 62), (cx - r, cy + r + 4), (cx, cy + r + 1), (cx + r, cy + r + 4), (cx + r + 2, 62)]
    c.omple(cos, hexc(roba), forca=0.75)
    c.traç(cos, gruix=1.6)
    cap = c.cercle(cx, cy, r, 30)
    c.omple(cap, hexc('#FCD9A8'), forca=0.75)
    c.omple(c.cercle(cx, cy - 2, r + 0.5, 20, 0.5, 1.0), hexc(cab), forca=0.8)
    c.traç(cap, gruix=1.6, tancat=True)
    c.omple(c.cercle(cx - 3.2, cy + 1, 1.2, 10), FOSC, forca=1.0, ratllat=False)
    c.omple(c.cercle(cx + 3.2, cy + 1, 1.2, 10), FOSC, forca=1.0, ratllat=False)
    c.traç(c.cercle(cx, cy + 2.5, 3.5, 10, 0.1, 0.4), gruix=1.2)
c.desa('ic_crayo_alumnes')


# Candado
c = Llenc(64, 64, 101)
raigs(c, 32, 34, 25, 30, [-160, -135, -110])
c.traç(c.cercle(32, 26, 11, 24, 0.5, 1.0) + [(43, 30)], color=hexc('#8C8496'), gruix=4.0, tremolor=0.3)
c.traç([(21, 26), (21, 30)], color=hexc('#8C8496'), gruix=4.0, tremolor=0.2)
cos = c.rect_arrodonit(14, 30, 50, 58, 5)
c.omple(cos, hexc('#F5C936'), forca=0.8)
c.traç(cos, gruix=2.0, tancat=True)
c.omple(c.cercle(32, 41, 3.5, 16), FOSC, forca=1.0, ratllat=False)
c.omple([(30.5, 42), (33.5, 42), (34.5, 51), (29.5, 51)], FOSC, forca=1.0, ratllat=False)
c.desa('ic_crayo_cadenat')


# Banderas
c = Llenc(100, 40, 111)
raigs(c, 12, 18, 14, 18, [-160, -130, -100])
cat = [(6, 8), (36, 7), (37, 33), (5, 34)]
c.omple(cat, hexc('#F5D24A'), forca=0.85)
for k in range(4):
    y = 10.5 + k * 6.2
    c.omple([(6, y), (36.3, y - 0.3), (36.4, y + 2.8), (6, y + 3.1)], hexc('#D9302F'), forca=0.85, ratllat=False, tremolor=0.25)
c.traç(cat, gruix=1.7, tancat=True)
c.traç([(42, 20), (58, 20)], gruix=2.0)
c.traç([(46, 16), (42, 20), (46, 24)], gruix=2.0)
c.traç([(54, 16), (58, 20), (54, 24)], gruix=2.0)
uk = [(63, 7), (95, 8), (94, 34), (62, 33)]
c.omple(uk, hexc('#2A4FA3'), forca=0.85)
c.traç([(64, 8.5), (93.5, 32.5)], color=BLANC, gruix=5.0, tremolor=0.2, forca=1.0)
c.traç([(93.5, 8.5), (63.5, 32.5)], color=BLANC, gruix=5.0, tremolor=0.2, forca=1.0)
c.traç([(64, 8.5), (93.5, 32.5)], color=hexc('#D9302F'), gruix=2.0, tremolor=0.2, forca=1.0)
c.traç([(93.5, 8.5), (63.5, 32.5)], color=hexc('#D9302F'), gruix=2.0, tremolor=0.2, forca=1.0)
c.traç([(78.5, 7.5), (78.5, 33.5)], color=BLANC, gruix=8.0, tremolor=0.15, forca=1.0)
c.traç([(62.5, 20.5), (94.5, 20.5)], color=BLANC, gruix=8.0, tremolor=0.15, forca=1.0)
c.traç([(78.5, 7.5), (78.5, 33.5)], color=hexc('#D9302F'), gruix=4.5, tremolor=0.15, forca=1.0)
c.traç([(62.5, 20.5), (94.5, 20.5)], color=hexc('#D9302F'), gruix=4.5, tremolor=0.15, forca=1.0)
c.traç(uk, gruix=1.7, tancat=True)
c.desa('ic_crayo_banderes')

print('fet')
