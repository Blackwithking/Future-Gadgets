from PIL import Image
import os

OUT = os.path.join("src", "main", "resources", "assets", "futuregadgets", "textures", "entity")
os.makedirs(OUT, exist_ok=True)

img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))


def rect(x0, y0, x1, y1, color):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img.putpixel((x, y), color)


def px(x, y, color):
    img.putpixel((x, y), color)


# Stalk UV region: 0..16 x 0..40
rect(0, 0, 15, 39, (120, 170, 70, 255))
for x in range(0, 16, 4):
    rect(x, 0, x, 39, (82, 122, 45, 255))
for y in range(0, 40, 6):
    rect(0, y, 15, y, (70, 105, 40, 255))
rect(4, 0, 7, 39, (150, 195, 90, 255))

# Leaves: 24..44 x 0..6 and 24..44 x 7..13
for y0 in (0, 7):
    rect(24, y0, 43, y0 + 5, (95, 155, 60, 255))
    rect(24, y0, 43, y0, (135, 190, 80, 255))
    rect(24, y0 + 5, 43, y0 + 5, (70, 110, 40, 255))

# Leaf 3: 0..20 x 40..58
rect(0, 40, 19, 57, (95, 155, 60, 255))
rect(0, 40, 19, 41, (135, 190, 80, 255))
rect(0, 56, 19, 57, (70, 110, 40, 255))

# Seat: 24..48 x 24..37
rect(24, 24, 47, 36, (145, 105, 55, 255))
rect(24, 24, 47, 25, (185, 140, 80, 255))
rect(24, 35, 47, 36, (105, 75, 40, 255))

img.save(os.path.join(OUT, "bamboo_horse.png"))
print("saved", os.path.join(OUT, "bamboo_horse.png"))
