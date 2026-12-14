import os, sys, math

AQUI = os.path.dirname(os.path.abspath(__file__))
codi = open(os.path.join(AQUI, 'crayo.py'), encoding='utf-8').read()
codi = codi[:codi.index('# Boton')]
sys.argv = [sys.argv[0], sys.argv[1]]
exec(codi)

c = Llenc(64, 60, 91)
colors = [hexc('#4A97E3'), hexc('#6CC24A'), hexc('#EE5DA8')]
for k, r in enumerate((13, 24, 35)):
    arc = []
    obertura = 0.36 - k * 0.04
    for i in range(25):
        a = -obertura * math.pi + 2 * obertura * math.pi * i / 24
        arc.append((4 + r * math.cos(a), 30 + r * math.sin(a)))
    c.traç(arc, color=colors[k], gruix=5.2, tremolor=0.35, forca=0.9)
c.desa('ones_veu')
print('fet')
