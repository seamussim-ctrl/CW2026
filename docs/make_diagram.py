"""Draws the Snake class diagram (docs/Design.svg, printed to docs/Design.pdf).

Usage, from the project folder:
    python docs/make_diagram.py docs/Design.svg
    chrome --headless --no-pdf-header-footer --print-to-pdf=docs/Design.pdf docs/design.html

Boxes and arrows are placed by hand, so a new class needs a box() line and its edge() lines.
"""
import math, sys

W, H = 1640, 1030
INK = '#3c3c36'
GREY = '#55554b'
FILL = '#fffff4'

boxes = {}   # name -> (x, y, w, h)
out = []

def esc(s):
    return s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')

def package(name, x, y, w, h):
    out.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="none" stroke="#9a9a90" stroke-width="1.2" stroke-dasharray="0" rx="4"/>')
    tw = 9 + 7.0 * len(name)
    out.append(f'<rect x="{x}" y="{y}" width="{tw}" height="22" fill="#ecece4" stroke="#9a9a90" stroke-width="1.2"/>')
    out.append(f'<text x="{x + 6}" y="{y + 15}" font-size="12" fill="{INK}" font-weight="bold">{esc(name)}</text>')

def box(name, x, y, w=150, stereo=None, methods=(), kind='class'):
    lines = 1 + (1 if stereo else 0)
    h = 16 + 16 * lines + (8 + 15 * len(methods) if methods else 0)
    boxes[name] = (x, y, w, h)
    out.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{FILL}" stroke="{GREY}" stroke-width="1.4"/>')
    ty = y + 18
    if stereo:
        out.append(f'<text x="{x + w/2}" y="{ty}" font-size="11" text-anchor="middle" fill="#6b6b60">{esc("«" + stereo + "»")}</text>')
        ty += 16
    style = ' font-style="italic"' if kind in ('abstract', 'interface') else ''
    out.append(f'<text x="{x + w/2}" y="{ty}" font-size="13.5" text-anchor="middle" font-weight="bold" fill="{INK}"{style}>{esc(name)}</text>')
    if methods:
        my = ty + 9
        out.append(f'<line x1="{x}" y1="{my}" x2="{x + w}" y2="{my}" stroke="{GREY}" stroke-width="1"/>')
        for i, m in enumerate(methods):
            out.append(f'<text x="{x + 8}" y="{my + 15 + 15 * i}" font-size="11.5" fill="{INK}">{esc(m)}</text>')

def anchor(name, toward):
    """Point on the box border along the line from its centre toward a point."""
    x, y, w, h = boxes[name]
    cx, cy = x + w / 2, y + h / 2
    dx, dy = toward[0] - cx, toward[1] - cy
    if dx == 0 and dy == 0:
        return cx, cy
    sx = (w / 2) / abs(dx) if dx else float('inf')
    sy = (h / 2) / abs(dy) if dy else float('inf')
    s = min(sx, sy)
    return cx + dx * s, cy + dy * s

def centre(name):
    x, y, w, h = boxes[name]
    return x + w / 2, y + h / 2

def edge(a, b, kind='assoc', mult=None, label=None, via=None, label_at=0.5, mult_off=(0, 0)):
    """kind: assoc (solid, open arrow), dep (dashed, open arrow),
    real (dashed, hollow triangle), gen (solid, hollow triangle)."""
    pts_mid = via or []
    start = anchor(a, pts_mid[0] if pts_mid else centre(b))
    end = anchor(b, pts_mid[-1] if pts_mid else centre(a))
    pts = [start] + pts_mid + [end]
    dash = ' stroke-dasharray="6 4"' if kind in ('dep', 'real') else ''
    d = 'M ' + ' L '.join(f'{px:.1f} {py:.1f}' for px, py in pts)
    out.append(f'<path d="{d}" fill="none" stroke="{GREY}" stroke-width="1.3"{dash}/>')
    # arrow head at end
    (px, py), (ex, ey) = pts[-2], pts[-1]
    ang = math.atan2(ey - py, ex - px)
    L, S = 12, 6.5
    p1 = (ex - L * math.cos(ang) + S * math.sin(ang), ey - L * math.sin(ang) - S * math.cos(ang))
    p2 = (ex - L * math.cos(ang) - S * math.sin(ang), ey - L * math.sin(ang) + S * math.cos(ang))
    if kind in ('gen', 'real'):
        out.append(f'<polygon points="{ex:.1f},{ey:.1f} {p1[0]:.1f},{p1[1]:.1f} {p2[0]:.1f},{p2[1]:.1f}" fill="white" stroke="{GREY}" stroke-width="1.3"/>')
    else:
        out.append(f'<polyline points="{p1[0]:.1f},{p1[1]:.1f} {ex:.1f},{ey:.1f} {p2[0]:.1f},{p2[1]:.1f}" fill="none" stroke="{GREY}" stroke-width="1.3"/>')
    if mult:
        mx = ex - 22 * math.cos(ang) + 9 * math.sin(ang) + mult_off[0]
        my = ey - 22 * math.sin(ang) - 9 * math.cos(ang) + 4 + mult_off[1]
        out.append(f'<text x="{mx:.1f}" y="{my:.1f}" font-size="12" text-anchor="middle" fill="#a0402a" font-weight="bold">{esc(mult)}</text>')
    if label:
        # label at a fraction along the polyline's total length
        segs = list(zip(pts, pts[1:]))
        total = sum(math.dist(p, q) for p, q in segs)
        target = total * label_at
        for p, q in segs:
            dlen = math.dist(p, q)
            if target <= dlen:
                t = target / dlen if dlen else 0
                lx, ly = p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t
                break
            target -= dlen
        for i, part in enumerate(label.split('\n')):
            out.append(f'<text x="{lx:.1f}" y="{ly - 4 + 12 * i:.1f}" font-size="10.5" text-anchor="middle" fill="#6b6b60" '
                       f'stroke="white" stroke-width="3" paint-order="stroke">{esc(part)}</text>')

def note(x, y, w, lines):
    h = 10 + 14 * len(lines)
    out.append(f'<path d="M {x} {y} L {x + w - 10} {y} L {x + w} {y + 10} L {x + w} {y + h} L {x} {y + h} Z" fill="#fbf6d0" stroke="#b9ad5a" stroke-width="1"/>')
    for i, t in enumerate(lines):
        out.append(f'<text x="{x + 8}" y="{y + 17 + 14 * i}" font-size="11" fill="#5a5320">{esc(t)}</text>')

# ---------------------------------------------------------------- packages
package('com.comp2042.app', 20, 50, 330, 150)
package('com.comp2042.controller', 370, 50, 420, 150)
package('com.comp2042.view', 810, 50, 810, 150)
package('com.comp2042.model', 20, 225, 1600, 420)
package('com.comp2042.model.coin', 20, 670, 960, 340)
package('com.comp2042.model.level', 1000, 670, 620, 340)

# ---------------------------------------------------------------- classes
box('Main', 40, 110, 110)
box('ViewManager', 190, 110, 140)

box('MainMenuController', 390, 110, 180)
box('GameController', 615, 110, 155)

box('GameView', 830, 110, 130)
box('SpriteRenderer', 990, 110, 140)
box('SnakeShape', 1155, 100, 130, stereo='utility')
box('Sounds', 1320, 100, 120, stereo='interface', kind='interface')
box('ClipSounds', 1475, 110, 125)
box('PixelFonts', 1475, 158, 125)

box('GameSettings', 50, 290, 150, stereo='record')
box('HighScores', 50, 420, 150)
box('Difficulty', 50, 540, 150, stereo='enumeration')

box('Game', 330, 290, 150)
box('Snake', 330, 420, 150)
box('Obstacle', 330, 540, 150)

box('GameSession', 640, 330, 230, methods=('+tick()', '+steer(Direction)', '+addListener(GameListener)'))

box('GameListener', 1020, 270, 220, stereo='interface', kind='interface', methods=('+coinEaten(Coin)', '+stateChanged(GameState)'))
box('GameState', 1020, 430, 150, stereo='enumeration')
box('Direction', 1020, 540, 150, stereo='enumeration')

box('Coin', 380, 720, 190, stereo='abstract', kind='abstract', methods=('+applyEffect(CoinEffects)',))
box('CoinEffects', 60, 730, 150, stereo='interface', kind='interface')
box('CoinFactory', 690, 720, 170, stereo='Factory', methods=('+next(...) : Coin',))
box('RedCoin', 50, 950, 140)
box('GoldCoin', 220, 950, 140)
box('RainbowCoin', 390, 950, 150)
box('BlueCoin', 570, 950, 140)
box('SilverCoin', 740, 950, 140)

box('Level', 1040, 740, 150, stereo='record')
box('LevelLoader', 1300, 740, 150, stereo='utility')
box('LevelFormatException', 1280, 930, 190)

# ---------------------------------------------------------------- relationships
# app
edge('Main', 'ViewManager', 'dep', label='creates')
edge('MainMenuController', 'ViewManager', 'assoc', mult='1', via=[(480, 90), (260, 90)])
edge('MainMenuController', 'GameController', 'dep', label='creates\nper game')
# controller -> view / model
edge('GameController', 'GameView', 'assoc', mult='1', via=[(800, 140)] if False else None)
edge('GameController', 'Sounds', 'assoc', mult='1', via=[(692, 80), (1380, 80)], mult_off=(10, 0))
edge('ClipSounds', 'Sounds', 'real')
edge('Main', 'PixelFonts', 'dep', label='loads fonts at start (B17)', via=[(95, 190), (1440, 190), (1440, 174)], label_at=0.75)
edge('GameView', 'SpriteRenderer', 'assoc', mult='1')
edge('GameView', 'SnakeShape', 'dep', via=[(895, 205), (1220, 205)], label='angles from cells', label_at=0.35)
edge('GameController', 'GameSession', 'assoc', mult='1', via=[(700, 250)])
edge('GameView', 'GameSession', 'dep', label='draws', via=[(895, 250), (800, 250)])
edge('GameController', 'GameListener', 'real', via=[(760, 215), (1130, 215)], label='anonymous class: plays coin sound', label_at=0.8)
edge('MainMenuController', 'GameSettings', 'dep', label='builds', via=[(430, 230), (125, 230)])
edge('MainMenuController', 'HighScores', 'assoc', mult='1', via=[(400, 240), (260, 240), (260, 445)])
edge('MainMenuController', 'LevelLoader', 'dep', label='loads campaign', via=[(560, 215), (560, 230), (1600, 230), (1600, 765)], label_at=0.6)
# model
edge('GameSession', 'Game', 'assoc', mult='1')
edge('GameSession', 'Snake', 'assoc', mult='1')
edge('GameSession', 'Obstacle', 'assoc', mult='1')
edge('GameSession', 'GameListener', 'assoc', mult='0..*', label='notifies (Observer)')
edge('GameSession', 'GameState', 'assoc', mult='1')
edge('GameSession', 'Direction', 'assoc', mult='1')
edge('GameSession', 'Coin', 'assoc', mult='1', label='current coin', via=[(700, 640)], label_at=0.25)
edge('GameSession', 'CoinFactory', 'assoc', mult='1', via=[(800, 640)])
edge('GameSession', 'CoinEffects', 'real', via=[(660, 600), (600, 655), (135, 655)], label='private anonymous class', label_at=0.55)
edge('GameSession', 'Level', 'assoc', mult='1..*', label='plays in order', via=[(860, 625), (1115, 625)])
edge('Game', 'Difficulty', 'assoc', mult='1', via=[(300, 330), (300, 565)])
edge('GameSettings', 'Difficulty', 'assoc', mult='1', via=[(32, 314), (32, 565)])
edge('Snake', 'Obstacle', 'assoc', mult='1')
edge('Snake', 'Direction', 'assoc', mult='1', label='heading', via=[(520, 445), (520, 610), (1095, 610)], label_at=0.55)
edge('GameSettings', 'Game', 'dep', label='newGame()')
edge('HighScores', 'GameSettings', 'dep', label='scoreKey()')
# coins
for c in ('RedCoin', 'GoldCoin', 'RainbowCoin', 'BlueCoin', 'SilverCoin'):
    x, y, w, h = boxes[c]
    edge(c, 'Coin', 'gen', via=[(x + w / 2, 900), (475, 900)])
edge('Coin', 'CoinEffects', 'dep', label='applies effects')
edge('CoinFactory', 'Coin', 'dep', label='creates')
# levels
edge('LevelLoader', 'Level', 'dep', label='creates')
edge('LevelLoader', 'LevelFormatException', 'dep', label='throws')

note(700, 840, 260, ['Factory: weighted spawn table.', 'A new coin = a new Coin subclass', '+ one table row (Open/Closed).'])
note(1260, 380, 330, ['Observer: GameSession notifies listeners,', 'so the model has no sound or view code.'])
note(1040, 830, 200, ['Levels are read from', 'resources/levels/*.txt'])
note(60, 790, 140, ['Each coin applies', 'its own effect', '(polymorphism)'])

svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" '
       f'font-family="Arial, Helvetica, sans-serif">'
       f'<rect width="{W}" height="{H}" fill="white"/>'
       f'<text x="20" y="32" font-size="20" font-weight="bold" fill="{INK}">Snake (COMP2042): class diagram of the final version</text>'
       f'<text x="{W - 20}" y="32" font-size="11" text-anchor="end" fill="#6b6b60">solid arrow = association (multiplicity in red) · dashed arrow = dependency · hollow triangle = inherits / implements</text>'
       + ''.join(out) + '</svg>')
open(sys.argv[1], 'w', encoding='utf-8').write(svg)
print('wrote', sys.argv[1])
