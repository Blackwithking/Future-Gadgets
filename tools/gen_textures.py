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

# Floating Pill: white/cyan capsule with air bubbles.
img = new()
rect(img, 5, 3, 10, 12, (210, 245, 255, 255))
rect(img, 5, 3, 10, 5, (255, 255, 255, 255))
rect(img, 5, 10, 10, 12, (90, 205, 235, 255))
rect(img, 5, 8, 10, 9, (125, 220, 245, 255))
rect(img, 6, 4, 7, 10, (245, 255, 255, 255))
px(img, 2, 4, (160, 230, 250, 255))
px(img, 3, 3, (160, 230, 250, 255))
px(img, 13, 6, (160, 230, 250, 255))
px(img, 12, 11, (160, 230, 250, 255))
px(img, 3, 12, (160, 230, 250, 255))
outline(img, 4, 2, 11, 13, (45, 105, 140, 255))
img.save(os.path.join(OUT, "floating_pill.png"))

# Momotaro Dango: three dango on a stick.
img = new()
rect(img, 7, 5, 8, 14, (170, 125, 70, 255))
rect(img, 5, 3, 10, 6, (255, 245, 225, 255))
rect(img, 5, 7, 10, 10, (255, 205, 215, 255))
rect(img, 5, 11, 10, 14, (255, 245, 225, 255))
rect(img, 6, 2, 9, 2, (120, 190, 90, 255))
rect(img, 9, 1, 10, 2, (120, 190, 90, 255))
px(img, 6, 4, (255, 255, 255, 255))
px(img, 6, 8, (255, 235, 240, 255))
px(img, 6, 12, (255, 255, 255, 255))
outline(img, 4, 2, 11, 15, (95, 70, 35, 255))
img.save(os.path.join(OUT, "momotaro_dango.png"))

# Adaptation Light: yellow torch with a blue lens.
img = new()
rect(img, 2, 6, 10, 10, (235, 190, 65, 255))
rect(img, 3, 7, 9, 9, (255, 215, 95, 255))
rect(img, 6, 10, 8, 14, (150, 110, 35, 255))
rect(img, 11, 5, 14, 11, (85, 150, 220, 255))
rect(img, 12, 6, 14, 10, (150, 220, 255, 255))
rect(img, 12, 7, 13, 9, (220, 250, 255, 255))
px(img, 4, 8, (255, 245, 180, 255))
outline(img, 2, 5, 14, 11, (65, 55, 35, 255))
img.save(os.path.join(OUT, "adaptation_light.png"))

# Restoration Light: white/green torch with sparkles.
img = new()
rect(img, 2, 6, 10, 10, (225, 235, 225, 255))
rect(img, 3, 7, 9, 9, (245, 255, 240, 255))
rect(img, 6, 10, 8, 14, (105, 125, 105, 255))
rect(img, 11, 5, 14, 11, (70, 165, 120, 255))
rect(img, 12, 6, 14, 10, (125, 235, 175, 255))
rect(img, 12, 7, 13, 9, (220, 255, 235, 255))
px(img, 1, 4, (170, 255, 200, 255))
px(img, 3, 2, (170, 255, 200, 255))
px(img, 14, 13, (170, 255, 200, 255))
px(img, 4, 13, (170, 255, 200, 255))
outline(img, 2, 5, 14, 11, (45, 80, 60, 255))
img.save(os.path.join(OUT, "restoration_light.png"))

# Barrier Ball: blue orb with a shield ring.
img = new()
for y in range(3, 13):
    for x in range(3, 13):
        dx = x - 7.5
        dy = y - 7.5
        if dx * dx + dy * dy <= 20:
            img.putpixel((x, y), (70, 150, 225, 255))
for y in range(4, 12):
    for x in range(4, 12):
        dx = x - 7.5
        dy = y - 7.5
        if dx * dx + dy * dy <= 10:
            img.putpixel((x, y), (135, 215, 255, 255))
rect(img, 7, 2, 8, 3, (200, 245, 255, 255))
rect(img, 7, 12, 8, 13, (200, 245, 255, 255))
rect(img, 2, 7, 3, 8, (200, 245, 255, 255))
rect(img, 12, 7, 13, 8, (200, 245, 255, 255))
px(img, 5, 5, (255, 255, 255, 255))
px(img, 10, 10, (255, 255, 255, 255))
outline(img, 2, 2, 13, 13, (35, 70, 120, 255))
img.save(os.path.join(OUT, "barrier_ball.png"))

# Anywhere Door: pink frame with a light portal.
img = new()
rect(img, 2, 1, 4, 14, (225, 115, 165, 255))
rect(img, 11, 1, 13, 14, (225, 115, 165, 255))
rect(img, 2, 1, 13, 3, (245, 150, 195, 255))
rect(img, 5, 3, 10, 12, (210, 240, 255, 255))
rect(img, 6, 4, 9, 11, (245, 250, 255, 255))
px(img, 6, 5, (255, 200, 230, 255))
px(img, 9, 8, (255, 200, 230, 255))
px(img, 7, 10, (255, 200, 230, 255))
rect(img, 3, 14, 12, 15, (150, 70, 105, 255))
outline(img, 2, 1, 13, 15, (90, 40, 70, 255))
img.save(os.path.join(OUT, "anywhere_door.png"))

# Bamboo Horse: a standing bamboo stalk with leaves.
img = new()
rect(img, 7, 2, 8, 15, (120, 170, 70, 255))
rect(img, 6, 3, 6, 14, (90, 135, 50, 255))
rect(img, 9, 4, 9, 13, (90, 135, 50, 255))
for y in range(4, 15, 4):
    rect(img, 6, y, 9, y, (70, 105, 40, 255))
rect(img, 2, 3, 5, 4, (100, 160, 60, 255))
rect(img, 3, 2, 4, 2, (130, 190, 80, 255))
rect(img, 10, 5, 13, 6, (100, 160, 60, 255))
rect(img, 11, 4, 12, 4, (130, 190, 80, 255))
rect(img, 5, 8, 6, 9, (100, 160, 60, 255))
rect(img, 3, 9, 6, 10, (115, 165, 65, 255))
rect(img, 3, 10, 6, 10, (75, 110, 40, 255))
px(img, 7, 2, (180, 220, 110, 255))
outline(img, 2, 1, 13, 15, (45, 65, 30, 255))
img.save(os.path.join(OUT, "bamboo_horse.png"))

# Invisibility Cloak: pale blue hood and cloak with a sparkle.
img = new()
for y in range(3, 14):
    half = 3 if y < 8 else 6
    rect(img, 8 - half, y, 7 + half, y, (185, 205, 225, 255))
rect(img, 5, 3, 10, 4, (220, 235, 250, 255))
rect(img, 6, 5, 9, 7, (70, 85, 105, 255))
rect(img, 7, 6, 8, 7, (240, 250, 255, 255))
px(img, 3, 4, (255, 255, 255, 255))
px(img, 12, 7, (255, 255, 255, 255))
px(img, 4, 12, (255, 255, 255, 255))
outline(img, 1, 3, 14, 14, (75, 95, 120, 255))
img.save(os.path.join(OUT, "invisibility_cloak.png"))

# Tracking Badge: gold badge with a red target dot.
img = new()
for y in range(2, 14):
    for x in range(3, 13):
        dx = x - 7.5
        dy = y - 7.5
        if dx * dx + dy * dy <= 26:
            px(img, x, y, (225, 185, 65, 255))
rect(img, 6, 4, 9, 4, (255, 225, 120, 255))
rect(img, 7, 7, 8, 8, (200, 55, 55, 255))
rect(img, 6, 9, 9, 9, (150, 40, 40, 255))
px(img, 7, 6, (255, 245, 220, 255))
px(img, 10, 10, (255, 245, 220, 255))
outline(img, 2, 2, 13, 13, (110, 80, 25, 255))
img.save(os.path.join(OUT, "tracking_badge.png"))

# Cloud Maker: white cloud above a small blue gadget.
img = new()
for y in range(2, 8):
    for x in range(2, 14):
        dx = x - 7.5
        dy = y - 4.5
        if dx * dx / 24.0 + dy * dy / 7.0 <= 1.0:
            px(img, x, y, (235, 245, 255, 255))
rect(img, 3, 6, 12, 7, (200, 220, 240, 255))
rect(img, 5, 9, 10, 13, (85, 130, 165, 255))
rect(img, 6, 10, 9, 12, (130, 195, 230, 255))
rect(img, 7, 8, 8, 9, (210, 230, 245, 255))
px(img, 4, 3, (255, 255, 255, 255))
px(img, 11, 4, (255, 255, 255, 255))
outline(img, 2, 2, 13, 13, (70, 95, 120, 255))
img.save(os.path.join(OUT, "cloud_maker.png"))

# Radar Map: parchment map with grid lines and colored target blips.
img = new()
rect(img, 1, 1, 14, 14, (225, 205, 155, 255))
rect(img, 2, 2, 13, 13, (240, 225, 185, 255))
for i in range(3, 13, 4):
    rect(img, i, 2, i, 13, (205, 185, 140, 255))
    rect(img, 2, i, 13, i, (205, 185, 140, 255))
rect(img, 6, 6, 7, 7, (200, 60, 60, 255))
rect(img, 10, 4, 10, 4, (60, 160, 200, 255))
rect(img, 4, 10, 4, 10, (220, 180, 50, 255))
outline(img, 1, 1, 14, 14, (110, 85, 45, 255))
img.save(os.path.join(OUT, "radar_map.png"))

print("generated:", sorted(os.listdir(OUT)))

