# Ekranda Envanter simge seçenekleri: 32x32 özgün piksel çizim -> 512x512 PNG (en yakın komşu büyütme)
import struct, zlib, sys, os

N = 32
def hexc(h, a=255):
    h = h.lstrip('#'); return (int(h[0:2],16), int(h[2:4],16), int(h[4:6],16), a)
T = (0,0,0,0)

def canvas(): return [[T]*N for _ in range(N)]
def px(c, x, y, col):
    if 0 <= x < N and 0 <= y < N: c[y][x] = col
def rect(c, x0, y0, x1, y1, col):
    for y in range(y0, y1+1):
        for x in range(x0, x1+1): px(c, x, y, col)

def save(c, path, scale):
    raw = b''
    for y in range(N*scale):
        row = c[y//scale]
        raw += b'\x00' + b''.join(bytes(row[x//scale]) for x in range(N*scale))
    def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t+d) & 0xffffffff)
    png = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', N*scale, N*scale, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
    open(path, 'wb').write(png)

# Ortak: köşeleri yuvarlatılmış koyu zemin + çerçeve
BG, BG2, EDGE, EDGE_HI = hexc('#1F2433'), hexc('#262C3E'), hexc('#0E1118'), hexc('#3B4560')
def panel_bg(c):
    rect(c, 1, 1, 30, 30, BG)
    for y in range(16, 31): rect(c, 1, y, 30, y, BG2 if y % 2 else BG)  # hafif doku
    rect(c, 1, 1, 30, 30, BG)
    for i in range(2, 30):
        px(c, i, 0, EDGE); px(c, i, 31, EDGE); px(c, 0, i, EDGE); px(c, 31, i, EDGE)
        px(c, i, 1, EDGE_HI); px(c, 1, i, EDGE_HI)
    for (x, y) in ((1,1),(30,1),(1,30),(30,30)): px(c, x, y, EDGE)

# Eşya "taşları": (açık, orta, koyu)
ITEMS = {
    'd': ('#9FFFF3', '#3FD9C8', '#1E8C84'),   # elmas mavisi
    'g': ('#FFF07A', '#F2C430', '#B5841A'),   # altın
    'e': ('#9BFFB8', '#2FD46A', '#167A3A'),   # zümrüt
    'r': ('#FF8A80', '#E0352B', '#8E1A14'),   # kızıltaş
    'w': ('#D9A86C', '#A3743F', '#674626'),   # ahşap
    's': ('#D0D0D0', '#9A9A9A', '#5E5E5E'),   # taş
    'l': ('#8FB0FF', '#3B64D1', '#213B85'),   # lapis
    'a': ('#FFB0B0', '#D63A3A', '#7E1E1E'),   # elma
}
def item2(c, x, y, k):  # 2x2
    a, b, d = (hexc(h) for h in ITEMS[k])
    px(c, x, y, a); px(c, x+1, y, b); px(c, x, y+1, b); px(c, x+1, y+1, d)
def item3(c, x, y, k):  # 3x3 yuvarlak taş
    a, b, d = (hexc(h) for h in ITEMS[k])
    px(c, x+1, y, a); px(c, x, y+1, a); px(c, x+1, y+1, b); px(c, x+2, y+1, b); px(c, x+1, y+2, d)
    px(c, x+2, y, b); px(c, x, y+2, b); px(c, x+2, y+2, d); px(c, x, y, a)

GRID = ["dgewsr.la", "s.lgdewr.", "wardsg.ew"]

CHEST = ["XXXXX....XXXXX",
         "XXXXXX..XXXXXX",
         "XXXXXXXXXXXXXX",
         "XXXXXXXXXXXXXX",
         "XXXXXXXXXXXXXX",
         "XX.XXXXXXXX.XX",
         "XX.XXXXXXXX.XX",
         "...XXXXXXXX...",
         "...XXXXXXXX...",
         "...XXXXXXXX...",
         "...XXXXXXXX...",
         "...XXXXXXXX...",
         "...XXXXXXXX..."]
CHEST_SMALL = ["XXXX....XXXX",
               "XXXXX..XXXXX",
               "XXXXXXXXXXXX",
               "XXXXXXXXXXXX",
               "XX.XXXXXX.XX",
               "XX.XXXXXX.XX",
               "...XXXXXX...",
               "...XXXXXX...",
               "...XXXXXX...",
               "...XXXXXX...",
               "...XXXXXX..."]
def chestplate(c, x0, y0, light, mid, dark, outline, scale=1, shape=None):
    shape = shape or CHEST
    H, W = len(shape), len(shape[0])
    on = lambda x, y: 0 <= y < H and 0 <= x < W and shape[y][x] == 'X'
    for y in range(H):
        for x in range(W):
            if not on(x, y): continue
            edge = not all(on(x+dx, y+dy) for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)))
            if edge: col = outline
            elif x <= 1 or x == 4 or (y == 1 and x < W // 2 - 1): col = light
            elif x >= W - 2 or x == W - 5 or (y >= H - 4 and x >= W // 2): col = dark
            else: col = mid
            rect(c, x0+x*scale, y0+y*scale, x0+x*scale+scale-1, y0+y*scale+scale-1, col)

GREEN, YELLOW, RED, DIM = hexc('#55FF55'), hexc('#FFFF55'), hexc('#FF5555'), hexc('#3A3F52')
WHITE = hexc('#FFFFFF')
def bar(c, x0, y, length, fill, col, h=2):
    rect(c, x0, y, x0+length-1, y+h-1, DIM)
    if fill: rect(c, x0, y, x0+fill-1, y+h-1, col)

# ---- Seçenek 1: 9x3 ızgara + göğüslük + renkli dayanıklılık çubukları ----
def option1():
    c = canvas(); panel_bg(c)
    for row, line in enumerate(GRID):
        for col, k in enumerate(line):
            if k != '.': item2(c, 3 + col*3, 4 + row*3, k)
    chestplate(c, 3, 15, hexc('#B8FFF6'), hexc('#45D6C6'), hexc('#238F86'), hexc('#0E3B38'))
    bar(c, 19, 16, 10, 9, GREEN, 3)
    bar(c, 19, 21, 10, 5, YELLOW, 3)
    bar(c, 19, 26, 10, 2, RED, 3)
    return c

# ---- Seçenek 2: oyun manzarası üstünde süzülen envanter (ekranda envanter) + nişangâh ----
def option2():
    c = canvas()
    sky = [hexc('#6FA4FF'), hexc('#7DAEFF'), hexc('#8CB8FF'), hexc('#9BC2FF')]
    for y in range(1, 20): rect(c, 1, y, 30, y, sky[min(3, (y-1)//5)])
    rect(c, 1, 20, 30, 21, hexc('#5DA03A'))
    for y in range(22, 31): rect(c, 1, y, 30, y, hexc('#4E8A2F') if y < 24 else hexc('#7A5534'))
    for (x, y) in ((3,22),(9,23),(16,22),(22,23),(27,22),(5,26),(12,28),(19,27),(25,29),(8,30),(28,26)):
        px(c, x, y, hexc('#3E6E25') if y < 24 else hexc('#5E3F25'))
    for i in range(2, 30):
        px(c, i, 0, EDGE); px(c, i, 31, EDGE); px(c, 0, i, EDGE); px(c, 31, i, EDGE)
    for (x, y) in ((1,1),(30,1),(1,30),(30,30)): px(c, x, y, EDGE)
    # 9x3 ızgara, 3x3 taşlar, ortası boş (nişangâh)
    grid = ["dgewsrla.", "slg...wrd", ".ardsgew."]
    for row, line in enumerate(grid):
        for col, k in enumerate(line):
            if k != '.': item3(c, 2 + col*3 + (0 if col < 9 else 0), 7 + row*4, k)
    cx, cy = 2 + 4*3 + 1, 7 + 4 + 1
    for d in range(-2, 3): px(c, cx + d, cy, WHITE); px(c, cx, cy + d, WHITE)
    return c

# ---- Seçenek 3: büyük altın göğüslük + %'li dayanıklılık çubuğu ----
def option3():
    c = canvas(); panel_bg(c)
    chestplate(c, 4, 3, hexc('#FFF3A0'), hexc('#F2C430'), hexc('#B5841A'), hexc('#5A3E08'), 2, CHEST_SMALL)
    # altında dayanıklılık çubuğu (%70, yeşil)
    rect(c, 4, 27, 27, 28, DIM)
    rect(c, 4, 27, 20, 28, GREEN)
    return c

out = sys.argv[1]; os.makedirs(out, exist_ok=True)
for i, f in enumerate((option1, option2, option3), 1):
    c = f()
    save(c, os.path.join(out, f'secenek-{i}.png'), 16)      # 512x512
    save(c, os.path.join(out, f'secenek-{i}-32.png'), 1)    # oyundaki gerçek boyut
