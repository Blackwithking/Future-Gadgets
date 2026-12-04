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

print("generated:", sorted(os.listdir(OUT)))
