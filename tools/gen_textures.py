from PIL import Image
import os

OUT = os.path.join("src", "main", "resources", "assets", "futuregadgets", "textures", "item")
os.makedirs(OUT, exist_ok=True)


def new():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def rect(img, x0, y0, x1, y1, color):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img.putpixel((x, y), color)


def px(img, x, y, color):
    img.putpixel((x, y), color)


def outline(img, x0, y0, x1, y1, color):
    for x in range(x0, x1 + 1):
        px(img, x, y0, color)
        px(img, x, y1, color)
    for y in range(y0, y1 + 1):
        px(img, x0, y, color)
        px(img, x1, y, color)


# Four-Dimensional Pocket: blue pouch with a cream opening and a yellow bell.
img = new()
rect(img, 3, 2, 12, 13, (24, 110, 190, 255))
rect(img, 4, 3, 11, 12, (36, 150, 225, 255))
rect(img, 2, 4, 2, 11, (16, 80, 150, 255))
rect(img, 13, 4, 13, 11, (16, 80, 150, 255))
rect(img, 4, 7, 11, 12, (238, 232, 210, 255))
rect(img, 5, 7, 10, 11, (255, 250, 232, 255))
rect(img, 5, 6, 10, 6, (160, 150, 125, 255))
rect(img, 6, 3, 9, 4, (255, 210, 60, 255))
px(img, 7, 5, (255, 210, 60, 255))
px(img, 8, 5, (255, 210, 60, 255))
outline(img, 2, 2, 13, 13, (10, 55, 110, 255))
img.save(os.path.join(OUT, "four_dimensional_pocket.png"))

# Bamboo Copter: green stem + bamboo blades.
img = new()
rect(img, 7, 3, 8, 13, (110, 170, 60, 255))
rect(img, 6, 3, 9, 4, (80, 130, 40, 255))
rect(img, 1, 4, 14, 5, (214, 170, 70, 255))
rect(img, 1, 6, 14, 6, (170, 125, 45, 255))
rect(img, 2, 3, 5, 3, (235, 200, 110, 255))
rect(img, 10, 3, 13, 3, (235, 200, 110, 255))
rect(img, 7, 2, 8, 2, (255, 220, 80, 255))
px(img, 3, 5, (150, 105, 35, 255))
px(img, 12, 5, (150, 105, 35, 255))
outline(img, 1, 3, 14, 6, (70, 50, 20, 255))
img.save(os.path.join(OUT, "bamboo_copter.png"))

# Air Cannon: gray barrel with a blue muzzle.
img = new()
rect(img, 3, 6, 11, 10, (125, 130, 140, 255))
rect(img, 3, 6, 11, 7, (170, 175, 185, 255))
rect(img, 3, 10, 11, 10, (85, 90, 100, 255))
rect(img, 5, 6, 6, 10, (200, 70, 60, 255))
rect(img, 12, 5, 14, 11, (75, 80, 90, 255))
rect(img, 13, 6, 14, 10, (190, 225, 255, 255))
rect(img, 6, 11, 7, 14, (95, 100, 110, 255))
rect(img, 6, 14, 9, 14, (70, 75, 85, 255))
outline(img, 3, 5, 14, 11, (40, 42, 50, 255))
img.save(os.path.join(OUT, "air_cannon.png"))

# Stone Hat: gray domed hat with cracks.
img = new()
for y in range(5, 13):
    half = 6 if y < 10 else 7
    rect(img, 8 - half, y, 7 + half, y, (135, 135, 140, 255))
rect(img, 2, 12, 13, 13, (105, 105, 112, 255))
rect(img, 4, 5, 11, 7, (165, 165, 172, 255))
px(img, 5, 8, (80, 80, 88, 255))
px(img, 6, 9, (80, 80, 88, 255))
px(img, 7, 8, (80, 80, 88, 255))
px(img, 10, 7, (90, 90, 98, 255))
px(img, 11, 8, (90, 90, 98, 255))
px(img, 10, 9, (90, 90, 98, 255))
px(img, 4, 11, (90, 90, 98, 255))
px(img, 12, 11, (90, 90, 98, 255))
outline(img, 1, 4, 14, 13, (60, 60, 68, 255))
img.save(os.path.join(OUT, "stone_hat.png"))

# Time Cloth: pink/white checkered cloth with a small clock.
img = new()
for y in range(3, 13):
    for x in range(3, 13):
        color = (245, 175, 195, 255) if ((x + y) % 4 < 2) else (255, 240, 245, 255)
        px(img, x, y, color)
rect(img, 3, 3, 12, 3, (210, 120, 145, 255))
rect(img, 3, 12, 12, 12, (210, 120, 145, 255))
rect(img, 3, 3, 3, 12, (210, 120, 145, 255))
rect(img, 12, 3, 12, 12, (210, 120, 145, 255))
rect(img, 6, 6, 10, 10, (250, 235, 180, 255))
outline(img, 6, 6, 10, 10, (90, 70, 30, 255))
px(img, 8, 7, (60, 45, 20, 255))
px(img, 8, 8, (60, 45, 20, 255))
px(img, 9, 8, (60, 45, 20, 255))
img.save(os.path.join(OUT, "time_cloth.png"))

# Future Battery: blue cell with a lightning bolt.
img = new()
rect(img, 5, 3, 11, 13, (40, 105, 190, 255))
rect(img, 6, 4, 10, 12, (80, 160, 235, 255))
rect(img, 6, 4, 6, 12, (140, 205, 255, 255))
rect(img, 6, 2, 10, 2, (100, 105, 115, 255))
rect(img, 7, 14, 9, 14, (100, 105, 115, 255))
rect(img, 8, 5, 9, 6, (255, 220, 70, 255))
rect(img, 7, 7, 8, 8, (255, 220, 70, 255))
rect(img, 8, 9, 9, 10, (255, 220, 70, 255))
rect(img, 7, 11, 8, 11, (255, 220, 70, 255))
outline(img, 4, 2, 12, 14, (20, 50, 95, 255))
img.save(os.path.join(OUT, "future_battery.png"))

print("generated:", sorted(os.listdir(OUT)))
