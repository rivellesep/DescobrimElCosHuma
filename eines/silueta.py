import sys, os
import numpy as np
from PIL import Image
from scipy import ndimage as ndi

SRC = sys.argv[1]
OUT = sys.argv[2]
os.makedirs(OUT, exist_ok=True)

FOSC = np.array([59, 47, 74], dtype=np.float32) / 255
PELL = np.array([254, 229, 202], dtype=np.float32) / 255
PELL_VORA = np.array([247, 203, 168], dtype=np.float32) / 255


def gra(shape, seed, sigma=0.9):
    rng = np.random.default_rng(seed)
    g = ndi.gaussian_filter(rng.random(shape).astype(np.float32), sigma)
    return (g - g.mean()) / (g.std() + 1e-6)


def silueta(nom, llindar=150, suavitat=1.1, seed=1):
    im = Image.open(os.path.join(SRC, nom)).convert('RGBA')
    a = np.asarray(im).astype(np.float32) / 255
    lum = a[..., 0] * 0.3 + a[..., 1] * 0.59 + a[..., 2] * 0.11
    fosc = (a[..., 3] > 0.35) & (lum < llindar / 255)
    h, w = fosc.shape
    escala = w / 474.0

    linies = ndi.gaussian_filter(fosc.astype(np.float32), suavitat * escala) > 0.38
    linies = ndi.binary_dilation(linies, iterations=max(1, int(1 * escala)))
    linies = ndi.binary_opening(linies, iterations=1)

    etiq, n = ndi.label(~linies)
    vores = set(np.unique(np.concatenate([etiq[0, :], etiq[:, 0], etiq[:, -1]])))
    vores.discard(0)
    fora = np.isin(etiq, list(vores))
    farcit = ~fora & ~linies

    dist = ndi.distance_transform_edt(~fora)
    to = np.clip(dist / (45 * escala), 0, 1)[..., None]
    col_pell = PELL_VORA * (1 - to) + PELL * to

    g = gra((h, w), seed)
    yy, xx = np.mgrid[0:h, 0:w]
    ratlla = 0.88 + 0.12 * np.sin((xx * 0.55 + yy * 0.83) / (7.5 * escala) * 6.283)

    color = np.zeros((h, w, 3), np.float32)
    alfa = np.zeros((h, w), np.float32)
    color[farcit] = col_pell[farcit]
    alfa[farcit] = np.clip(0.92 * ratlla + g * 0.05, 0, 1)[farcit]
    color[linies] = FOSC
    alfa[linies] = np.clip(0.95 + g * 0.1, 0.6, 1)[linies]

    alfa = ndi.gaussian_filter(alfa, 0.6)
    rgba = np.dstack([color, alfa])
    Image.fromarray((np.clip(rgba, 0, 1) * 255).astype(np.uint8), 'RGBA').save(os.path.join(OUT, nom))


silueta('cos_huma.png', seed=3)
silueta('cos_huma_gran.png', seed=4)
silueta('cos_puzzle.png', seed=5)
silueta('cos_huma_borros.png', llindar=120, suavitat=1.8, seed=6)

cos = Image.open(os.path.join(OUT, 'cos_puzzle.png')).convert('RGBA')
board = Image.new('RGBA', (858, 1146), (255, 255, 255, 255))
board.alpha_composite(cos, (round((104 - 38.3) * 3), round((24.4 - 2) * 3)))
cols = [(38.3, 428), (182.7, 427)]
rows = [(2, 240), (83.6, 235), (163, 234), (242.6, 210), (313.9, 204)]
for r, (rt, rh) in enumerate(rows):
    for c, (cs, cw) in enumerate(cols):
        x0 = round((cs - 38.3) * 3)
        y0 = round((rt - 2) * 3)
        board.crop((x0, y0, x0 + cw, y0 + rh)).save(os.path.join(OUT, f'peca_f{r + 1}_c{c + 1}.png'))
print('fet')
