import os, sys, math

AQUI = os.path.dirname(os.path.abspath(__file__))
codi = open(os.path.join(AQUI, 'crayo.py'), encoding='utf-8').read()
codi = codi[:codi.index('# Boton')]
sys.argv = [sys.argv[0], sys.argv[1]]
exec(codi)

PELLS = ['#FCD9A8', '#E9B887', '#B57A4F', '#8A5A3B']
FONS = ['#F4A3AE', '#F6D77A', '#B9E29A', '#D3A3E6', '#97DDC6', '#9CC8F2', '#F7B977', '#AFD98A']

avatars = [
    (0, '#9A6235', 'curt'),
    (1, '#2B2230', 'arrissat'),
    (2, '#2B2230', 'curt'),
    (0, '#F2C94C', 'cuetes'),
    (1, '#D9622B', 'llarg'),
    (0, '#7A4A2A', 'monyo'),
    (3, '#2B2230', 'afro'),
    (1, '#2B2230', 'llarg'),
]

M = 120
C = M / 2
for i, (pell, cabell, estil) in enumerate(avatars):
    c = Llenc(M, M, 200 + i)
    fons = c.cercle(C, C, 56, 60)
    c.omple(fons, hexc(FONS[i]), forca=0.7)

    cx, cy, r = C, C + 6, 30
    col = hexc(cabell)

    if estil == 'llarg':
        c.omple([(cx - 33, cy - 8), (cx + 33, cy - 8), (cx + 33, cy + 33), (cx - 33, cy + 33)], col, forca=0.85)
    if estil == 'cuetes':
        for s in (-1, 1):
            c.omple(c.cercle(cx + s * 37, cy + 2, 12, 24), col, forca=0.85)
            c.traç(c.cercle(cx + s * 37, cy + 2, 12, 24), gruix=1.6, tancat=True)
    if estil == 'monyo':
        c.omple(c.cercle(cx, cy - 36, 12, 24), col, forca=0.85)
        c.traç(c.cercle(cx, cy - 36, 12, 24), gruix=1.6, tancat=True)
    if estil in ('afro', 'arrissat'):
        mida = 15 if estil == 'afro' else 11
        radi = 34 if estil == 'afro' else 29
        for k in range(11):
            a = math.pi + k * math.pi / 10
            c.omple(c.cercle(cx + radi * math.cos(a), cy - 4 + radi * math.sin(a), mida, 20), col, forca=0.85)

    cara = c.cercle(cx, cy, r, 48)
    c.omple(cara, hexc(PELLS[pell]), forca=0.8)
    c.traç(cara, gruix=2.0, tancat=True)

    if estil != 'afro':
        serrell = [(cx - r - 1, cy - 2)]
        for k in range(13):
            a = math.pi + k * math.pi / 12
            serrell.append((cx + (r + 2) * math.cos(a), cy - 3 + (r + 2) * math.sin(a)))
        serrell += [(cx + r - 3, cy - 12), (cx + 8, cy - 19), (cx - 6, cy - 17), (cx - r + 3, cy - 10)]
        c.omple(serrell, col, forca=0.85)
        c.traç(serrell, gruix=1.4, tancat=True)

    for s in (-1, 1):
        c.omple(c.cercle(cx + s * 11, cy + 4, 3, 12), FOSC, forca=1.0, ratllat=False)
        c.omple(c.cercle(cx + s * 17, cy + 14, 4.5, 12), hexc('#F4A3AE'), forca=0.45, ratllat=False)
    c.traç(c.cercle(cx, cy + 10, 10, 16, 0.08, 0.42), gruix=2.0)
    c.desa('avatar_%d' % (i + 1))

print('fet')
