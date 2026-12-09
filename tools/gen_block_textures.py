from PIL import Image
import os

OUT = os.path.join("src", "main", "resources", "assets", "futuregadgets", "textures", "block")
os.makedirs(OUT, exist_ok=True)


def new(w=16, h=16):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))


def rect(img, x0, y0, x1, y1, color):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img.putpixel((x, y), color)


def px(img, x, y, color):
    img.putpixel((x, y), color)


# Anywhere door frame: pink lacquer with a lighter bevel (16x32 repeats vertically).
img = new(16, 32)
rect(img, 0, 0, 15, 31, (205, 95, 145, 255))
rect(img, 1, 1, 14, 30, (235, 125, 175, 255))
rect(img, 2, 2, 13, 29, (250, 165, 205, 255))
rect(img, 3, 3, 12, 28, (210, 100, 150, 255))
for y in range(0, 32, 4):
    rect(img, 0, y, 15, y, (170, 65, 110, 255))
for x in range(0, 16, 4):
    rect(img, x, 0, x, 31, (170, 65, 110, 255))
img.save(os.path.join(OUT, "anywhere_door_frame.png"))

# Portal surface: soft pink/blue vertical swirl, semi-transparent.
img = new(16, 32)
for y in range(32):
    for x in range(16):
        wave = (x + y // 2) % 8
        if wave < 2:
            color = (255, 190, 225, 185)
        elif wave < 4:
            color = (215, 170, 255, 165)
        elif wave < 6:
            color = (170, 225, 255, 155)
        else:
            color = (245, 240, 255, 175)
        img.putpixel((x, y), color)
for y in range(0, 32, 6):
    for x in range(16):
        img.putpixel((x, y), (255, 255, 255, 210))
img.save(os.path.join(OUT, "anywhere_door_portal.png"))

# Cloud: fluffy white block with soft alpha.
def cloud_texture(base, highlight, shadow, path):
    img = new()
    for y in range(16):
        for x in range(16):
            dx = x - 7.5
            dy = y - 7.5
            dist = (dx * dx + dy * dy) ** 0.5
            if dist < 7.6:
                alpha = 210 if dist < 5.5 else 150
                img.putpixel((x, y), (base[0], base[1], base[2], alpha))
            elif dist < 8.4:
                img.putpixel((x, y), (shadow[0], shadow[1], shadow[2], 90))
    for x in range(2, 14):
        px(img, x, 4, (highlight[0], highlight[1], highlight[2], 230))
        px(img, x, 5, (highlight[0], highlight[1], highlight[2], 220))
    img.save(os.path.join(OUT, path))


cloud_texture((248, 252, 255), (255, 255, 255), (225, 240, 255), "cloud.png")
cloud_texture((95, 105, 125), (145, 155, 175), (65, 72, 88), "cloud_dark.png")

# Weather box block: metal frame with sun / cloud / rain panels.
img = new()
rect(img, 0, 0, 15, 15, (112, 118, 132, 255))
rect(img, 1, 1, 14, 14, (150, 157, 172, 255))
rect(img, 2, 2, 13, 4, (190, 197, 212, 255))
rect(img, 3, 5, 6, 8, (255, 205, 60, 255))
px(img, 4, 6, (255, 245, 170, 255))
rect(img, 8, 5, 13, 7, (235, 244, 252, 255))
rect(img, 9, 4, 12, 4, (255, 255, 255, 255))
px(img, 9, 9, (90, 165, 240, 255))
px(img, 11, 9, (90, 165, 240, 255))
px(img, 10, 10, (90, 165, 240, 255))
px(img, 12, 11, (90, 165, 240, 255))
px(img, 4, 11, (255, 230, 80, 255))
px(img, 3, 12, (255, 230, 80, 255))
px(img, 4, 12, (255, 230, 80, 255))
px(img, 5, 13, (255, 245, 160, 255))
for y in range(0, 16, 4):
    rect(img, 0, y, 15, y, (78, 84, 98, 255))
img.save(os.path.join(OUT, "weather_box_block.png"))

# Faucet block: brass / steel plate with a soft highlight.
img = new()
rect(img, 0, 0, 15, 15, (128, 112, 78, 255))
rect(img, 1, 1, 14, 14, (172, 152, 104, 255))
rect(img, 2, 2, 13, 13, (198, 176, 122, 255))
rect(img, 3, 3, 12, 4, (222, 202, 150, 255))
rect(img, 3, 11, 12, 12, (146, 126, 82, 255))
px(img, 4, 5, (238, 222, 172, 255))
px(img, 5, 5, (238, 222, 172, 255))
px(img, 10, 8, (120, 102, 68, 255))
px(img, 11, 8, (120, 102, 68, 255))
px(img, 8, 10, (120, 102, 68, 255))
img.save(os.path.join(OUT, "faucet_block.png"))

# Lost item pool block: stone rim with blue water and ripples.
img = new()
rect(img, 0, 0, 15, 15, (118, 118, 124, 255))
rect(img, 1, 1, 14, 14, (92, 150, 205, 255))
rect(img, 2, 2, 13, 13, (70, 135, 200, 255))
rect(img, 3, 3, 12, 12, (95, 170, 230, 255))
rect(img, 4, 4, 11, 11, (65, 150, 220, 255))
px(img, 5, 4, (190, 235, 255, 255))
px(img, 9, 6, (190, 235, 255, 255))
px(img, 6, 10, (190, 235, 255, 255))
px(img, 10, 11, (190, 235, 255, 255))
px(img, 4, 8, (210, 245, 255, 255))
rect(img, 0, 0, 15, 1, (150, 150, 158, 255))
rect(img, 0, 14, 15, 15, (80, 80, 88, 255))
img.save(os.path.join(OUT, "lost_item_pool.png"))

print("generated:", sorted(os.listdir(OUT)))
