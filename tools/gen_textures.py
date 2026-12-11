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

# Weather Box: metal box with sun, cloud and rain panels.
img = new()
rect(img, 2, 3, 13, 12, (120, 120, 135, 255))
rect(img, 3, 4, 12, 11, (168, 168, 184, 255))
rect(img, 3, 4, 12, 4, (205, 205, 220, 255))
rect(img, 4, 5, 6, 7, (255, 205, 60, 255))
outline(img, 3, 4, 7, 8, (155, 110, 20, 255))
rect(img, 8, 5, 12, 6, (230, 240, 250, 255))
rect(img, 9, 4, 11, 4, (255, 255, 255, 255))
px(img, 9, 8, (80, 150, 230, 255))
px(img, 11, 9, (80, 150, 230, 255))
px(img, 6, 9, (255, 230, 80, 255))
px(img, 5, 10, (255, 230, 80, 255))
px(img, 6, 10, (255, 230, 80, 255))
px(img, 6, 11, (255, 230, 80, 255))
outline(img, 1, 2, 14, 13, (60, 60, 75, 255))
img.save(os.path.join(OUT, "weather_box.png"))

# Anywhere Faucet: metal tap with a red handle and a water drop.
img = new()
rect(img, 3, 4, 10, 6, (170, 175, 185, 255))
rect(img, 3, 4, 10, 4, (210, 215, 225, 255))
rect(img, 8, 4, 10, 9, (150, 155, 165, 255))
rect(img, 9, 7, 12, 9, (185, 190, 200, 255))
rect(img, 9, 9, 11, 9, (120, 125, 135, 255))
rect(img, 3, 2, 7, 3, (200, 70, 60, 255))
rect(img, 4, 3, 5, 4, (150, 50, 45, 255))
px(img, 11, 10, (80, 160, 240, 255))
px(img, 11, 11, (80, 160, 240, 255))
px(img, 12, 11, (120, 200, 255, 255))
px(img, 11, 12, (120, 200, 255, 255))
outline(img, 2, 2, 12, 10, (70, 70, 80, 255))
img.save(os.path.join(OUT, "anywhere_faucet.png"))

# Flower Blooming Ash: paper packet of ash with pink petals.
img = new()
rect(img, 4, 5, 11, 13, (210, 205, 195, 255))
rect(img, 5, 6, 10, 12, (238, 233, 224, 255))
rect(img, 4, 5, 11, 6, (180, 175, 165, 255))
px(img, 6, 9, (120, 120, 120, 255))
px(img, 9, 10, (120, 120, 120, 255))
px(img, 7, 11, (120, 120, 120, 255))
px(img, 9, 8, (120, 120, 120, 255))
rect(img, 3, 1, 4, 2, (255, 140, 180, 255))
px(img, 2, 2, (255, 185, 215, 255))
px(img, 5, 2, (255, 185, 215, 255))
px(img, 3, 3, (255, 185, 215, 255))
px(img, 7, 3, (255, 140, 180, 255))
px(img, 12, 3, (255, 195, 220, 255))
px(img, 13, 4, (255, 140, 180, 255))
px(img, 12, 5, (255, 185, 215, 255))
outline(img, 3, 4, 12, 14, (95, 85, 75, 255))
img.save(os.path.join(OUT, "flower_blooming_ash.png"))

# Fetching Bag: leather bag with a golden arrow pulling an item.
img = new()
rect(img, 3, 6, 12, 13, (160, 110, 70, 255))
rect(img, 4, 7, 11, 12, (192, 142, 96, 255))
rect(img, 3, 5, 12, 7, (120, 80, 50, 255))
rect(img, 4, 6, 11, 6, (150, 105, 65, 255))
rect(img, 6, 3, 9, 4, (120, 80, 50, 255))
px(img, 7, 2, (120, 80, 50, 255))
px(img, 8, 2, (120, 80, 50, 255))
px(img, 7, 9, (255, 220, 120, 255))
px(img, 8, 9, (255, 220, 120, 255))
px(img, 9, 8, (255, 220, 120, 255))
px(img, 9, 10, (255, 220, 120, 255))
px(img, 10, 9, (255, 240, 170, 255))
outline(img, 2, 4, 13, 14, (80, 55, 35, 255))
img.save(os.path.join(OUT, "fetching_bag.png"))

# Lost Item Rod: fishing rod with a line and a cyan hooked item.
img = new()
for i in range(0, 9):
    px(img, 3 + i, 12 - i, (150, 105, 60, 255))
px(img, 12, 3, (200, 200, 200, 255))
px(img, 13, 4, (220, 220, 220, 255))
px(img, 13, 5, (220, 220, 220, 255))
px(img, 13, 6, (220, 220, 220, 255))
px(img, 12, 7, (220, 220, 220, 255))
px(img, 13, 7, (90, 200, 240, 255))
px(img, 12, 8, (90, 200, 240, 255))
px(img, 14, 8, (90, 200, 240, 255))
px(img, 13, 9, (150, 225, 255, 255))
px(img, 4, 11, (190, 140, 90, 255))
px(img, 5, 10, (190, 140, 90, 255))
outline(img, 2, 2, 14, 13, (80, 60, 35, 255))
img.save(os.path.join(OUT, "lost_item_rod.png"))

# Shock Gun: ray gun with a blue muzzle and a lightning bolt.
img = new()
rect(img, 2, 6, 9, 9, (120, 125, 135, 255))
rect(img, 2, 6, 9, 7, (175, 180, 190, 255))
rect(img, 9, 5, 13, 10, (90, 95, 105, 255))
rect(img, 10, 6, 12, 9, (150, 220, 255, 255))
rect(img, 5, 10, 7, 13, (80, 85, 95, 255))
px(img, 10, 7, (255, 230, 70, 255))
px(img, 11, 8, (255, 230, 70, 255))
px(img, 10, 8, (255, 230, 70, 255))
px(img, 11, 9, (255, 245, 140, 255))
px(img, 3, 5, (255, 245, 140, 255))
px(img, 1, 8, (150, 220, 255, 255))
outline(img, 2, 5, 13, 10, (50, 52, 60, 255))
img.save(os.path.join(OUT, "shock_gun.png"))

# X-Ray Glasses: two cyan lenses with a bridge and sparkles.
img = new()
outline(img, 2, 5, 7, 10, (90, 90, 100, 255))
outline(img, 8, 5, 13, 10, (90, 90, 100, 255))
rect(img, 3, 6, 6, 9, (150, 230, 255, 255))
rect(img, 9, 6, 12, 9, (150, 230, 255, 255))
rect(img, 7, 7, 8, 7, (90, 90, 100, 255))
rect(img, 1, 6, 2, 6, (90, 90, 100, 255))
rect(img, 13, 6, 14, 6, (90, 90, 100, 255))
px(img, 4, 7, (255, 255, 255, 255))
px(img, 10, 7, (255, 255, 255, 255))
px(img, 6, 2, (190, 245, 255, 255))
px(img, 12, 12, (190, 245, 255, 255))
outline(img, 1, 4, 14, 11, (55, 55, 65, 255))
img.save(os.path.join(OUT, "xray_glasses.png"))

# Efficiency Pill: white/blue capsule with a yellow bolt and speed lines.
img = new()
rect(img, 5, 3, 10, 12, (230, 235, 240, 255))
rect(img, 5, 3, 10, 5, (255, 255, 255, 255))
rect(img, 5, 10, 10, 12, (80, 180, 230, 255))
px(img, 7, 6, (255, 200, 50, 255))
px(img, 8, 7, (255, 200, 50, 255))
px(img, 7, 8, (255, 200, 50, 255))
px(img, 8, 9, (255, 220, 90, 255))
px(img, 2, 5, (150, 220, 255, 255))
px(img, 1, 7, (150, 220, 255, 255))
px(img, 2, 9, (150, 220, 255, 255))
px(img, 13, 6, (150, 220, 255, 255))
px(img, 14, 8, (150, 220, 255, 255))
outline(img, 4, 2, 11, 13, (60, 90, 120, 255))
img.save(os.path.join(OUT, "efficiency_pill.png"))

# Memory Bread: golden bread with an open book stamped on it.
img = new()
rect(img, 3, 5, 12, 12, (215, 170, 100, 255))
rect(img, 4, 6, 11, 11, (240, 200, 135, 255))
rect(img, 3, 5, 12, 6, (180, 130, 70, 255))
rect(img, 6, 6, 10, 10, (250, 248, 240, 255))
outline(img, 6, 6, 10, 10, (120, 120, 120, 255))
px(img, 8, 7, (150, 150, 150, 255))
px(img, 7, 8, (150, 150, 150, 255))
px(img, 8, 8, (150, 150, 150, 255))
px(img, 9, 8, (150, 150, 150, 255))
px(img, 7, 9, (150, 150, 150, 255))
px(img, 9, 9, (150, 150, 150, 255))
outline(img, 2, 4, 13, 13, (120, 80, 40, 255))
img.save(os.path.join(OUT, "memory_bread.png"))

# Trampoline Spray: blue spray can with a spring and a spray cloud.
img = new()
rect(img, 4, 5, 11, 13, (90, 160, 220, 255))
rect(img, 5, 6, 10, 12, (130, 200, 245, 255))
rect(img, 6, 2, 9, 4, (160, 165, 175, 255))
rect(img, 6, 4, 9, 5, (120, 125, 135, 255))
px(img, 7, 9, (255, 255, 255, 255))
px(img, 8, 9, (255, 255, 255, 255))
px(img, 7, 10, (255, 240, 150, 255))
px(img, 8, 10, (255, 240, 150, 255))
px(img, 6, 11, (255, 255, 255, 255))
px(img, 9, 11, (255, 255, 255, 255))
px(img, 12, 4, (180, 230, 255, 255))
px(img, 13, 3, (180, 230, 255, 255))
px(img, 13, 5, (180, 230, 255, 255))
px(img, 14, 4, (210, 240, 255, 255))
px(img, 14, 2, (210, 240, 255, 255))
outline(img, 3, 2, 11, 14, (50, 90, 130, 255))
img.save(os.path.join(OUT, "trampoline_spray.png"))

# Weather cards: paper card with a colored border and a weather icon.
def weather_card(path, border, icon):
    img = new()
    rect(img, 2, 2, 13, 14, border)
    rect(img, 3, 3, 12, 13, (248, 246, 238, 255))
    rect(img, 3, 3, 12, 4, (255, 255, 255, 255))
    if icon == "sun":
        rect(img, 6, 6, 9, 9, (255, 205, 60, 255))
        px(img, 7, 5, (255, 230, 110, 255))
        px(img, 7, 10, (255, 230, 110, 255))
        px(img, 5, 7, (255, 230, 110, 255))
        px(img, 10, 7, (255, 230, 110, 255))
    elif icon == "rain":
        rect(img, 5, 5, 10, 7, (230, 240, 250, 255))
        rect(img, 6, 4, 9, 4, (255, 255, 255, 255))
        px(img, 6, 9, (80, 150, 230, 255))
        px(img, 8, 10, (80, 150, 230, 255))
        px(img, 10, 9, (80, 150, 230, 255))
    else:
        px(img, 8, 4, (255, 230, 70, 255))
        px(img, 7, 6, (255, 230, 70, 255))
        px(img, 8, 6, (255, 230, 70, 255))
        px(img, 6, 8, (255, 230, 70, 255))
        px(img, 7, 8, (255, 230, 70, 255))
        px(img, 8, 8, (255, 230, 70, 255))
        px(img, 7, 10, (255, 245, 150, 255))
    outline(img, 2, 2, 13, 14, (70, 70, 80, 255))
    img.save(os.path.join(OUT, path))


weather_card("weather_card_clear.png", (240, 190, 60, 255), "sun")
weather_card("weather_card_rain.png", (80, 150, 230, 255), "rain")
weather_card("weather_card_thunder.png", (190, 80, 60, 255), "thunder")


# ---- 0.3.6 新增 20 件道具的占位贴图 ----
def save(img, name):
    img.save(os.path.join(OUT, name))


# Feather Goggles: two cyan lenses with a white feather above.
img = new()
outline(img, 2, 6, 7, 11, (80, 80, 90, 255))
outline(img, 8, 6, 13, 11, (80, 80, 90, 255))
rect(img, 3, 7, 6, 10, (170, 230, 255, 255))
rect(img, 9, 7, 12, 10, (170, 230, 255, 255))
rect(img, 7, 8, 8, 8, (80, 80, 90, 255))
rect(img, 1, 5, 2, 5, (80, 80, 90, 255))
rect(img, 13, 5, 14, 5, (80, 80, 90, 255))
px(img, 5, 3, (245, 245, 255, 255))
rect(img, 4, 4, 6, 4, (245, 245, 255, 255))
px(img, 3, 5, (210, 210, 230, 255))
outline(img, 1, 5, 14, 11, (55, 55, 65, 255))
save(img, "feather_goggles.png")

# Flying Toilet Paper: white roll with a trailing sheet.
img = new()
rect(img, 3, 2, 10, 7, (245, 245, 245, 255))
rect(img, 4, 3, 9, 6, (255, 255, 255, 255))
rect(img, 3, 2, 10, 3, (220, 220, 225, 255))
rect(img, 10, 8, 13, 9, (250, 250, 250, 255))
rect(img, 8, 9, 11, 10, (250, 250, 250, 255))
rect(img, 9, 10, 12, 11, (250, 250, 250, 255))
px(img, 6, 4, (210, 210, 215, 255))
px(img, 12, 12, (255, 255, 255, 255))
outline(img, 2, 1, 11, 8, (150, 150, 160, 255))
save(img, "toilet_paper_flight.png")

# Balance Roller Skates: boot with two wheels.
img = new()
rect(img, 4, 3, 10, 8, (200, 60, 60, 255))
rect(img, 5, 4, 9, 7, (235, 90, 90, 255))
rect(img, 4, 8, 13, 9, (120, 120, 130, 255))
rect(img, 5, 10, 7, 10, (60, 60, 70, 255))
rect(img, 10, 10, 12, 10, (60, 60, 70, 255))
px(img, 6, 11, (90, 90, 100, 255))
px(img, 11, 11, (90, 90, 100, 255))
px(img, 5, 5, (255, 200, 200, 255))
outline(img, 3, 2, 13, 11, (80, 40, 40, 255))
save(img, "balance_skates.png")

# Chameleon Tea: cup with green tea and a leaf.
img = new()
rect(img, 4, 6, 11, 13, (240, 240, 240, 255))
rect(img, 5, 7, 10, 12, (120, 190, 90, 255))
rect(img, 5, 5, 10, 6, (150, 210, 120, 255))
rect(img, 8, 9, 9, 9, (80, 140, 60, 255))
rect(img, 9, 3, 12, 4, (90, 160, 70, 255))
px(img, 8, 4, (90, 160, 70, 255))
px(img, 10, 2, (120, 190, 90, 255))
outline(img, 3, 5, 12, 14, (70, 90, 70, 255))
save(img, "chameleon_tea.png")

# Monster Hat: purple hat with stretching arms.
img = new()
rect(img, 4, 4, 11, 8, (140, 80, 180, 255))
rect(img, 5, 3, 10, 4, (170, 110, 210, 255))
rect(img, 3, 8, 12, 9, (110, 60, 150, 255))
rect(img, 1, 10, 3, 11, (190, 130, 230, 255))
rect(img, 12, 10, 14, 11, (190, 130, 230, 255))
px(img, 7, 5, (255, 230, 120, 255))
px(img, 8, 6, (255, 230, 120, 255))
outline(img, 2, 2, 13, 9, (70, 40, 100, 255))
save(img, "monster_hat.png")

# Animal Finger Caps: four colored caps.
img = new()
caps = [(3, 4, (210, 70, 70, 255)), (9, 4, (70, 160, 210, 255)),
        (3, 9, (90, 190, 90, 255)), (9, 9, (230, 180, 60, 255))]
for (x, y, c) in caps:
    rect(img, x, y, x + 3, y + 3, c)
    px(img, x + 1, y - 1, (240, 240, 240, 255))
    outline(img, x - 1, y - 1, x + 4, y + 4, (60, 60, 70, 255))
save(img, "animal_finger_caps.png")

# Champion Glove: red boxing glove.
img = new()
rect(img, 3, 3, 10, 9, (200, 50, 50, 255))
rect(img, 4, 4, 9, 8, (235, 80, 80, 255))
rect(img, 3, 9, 9, 11, (170, 40, 40, 255))
rect(img, 10, 5, 12, 8, (200, 50, 50, 255))
px(img, 5, 5, (255, 190, 190, 255))
px(img, 6, 6, (255, 190, 190, 255))
outline(img, 2, 2, 12, 12, (90, 25, 25, 255))
save(img, "champion_glove.png")

# Repair Band: blue bandage with a white cross.
img = new()
rect(img, 3, 6, 12, 10, (90, 160, 220, 255))
rect(img, 4, 7, 11, 9, (150, 210, 245, 255))
rect(img, 7, 4, 8, 12, (255, 255, 255, 255))
rect(img, 3, 7, 12, 8, (240, 250, 255, 255))
outline(img, 2, 5, 13, 11, (50, 90, 130, 255))
save(img, "repair_band.png")

# Power Pickaxe: pickaxe with a red boost aura.
img = new()
rect(img, 3, 2, 12, 3, (170, 175, 185, 255))
rect(img, 3, 3, 4, 4, (120, 125, 135, 255))
rect(img, 11, 3, 12, 4, (120, 125, 135, 255))
rect(img, 7, 4, 8, 12, (150, 105, 60, 255))
px(img, 2, 1, (255, 90, 60, 255))
px(img, 13, 1, (255, 90, 60, 255))
px(img, 1, 5, (255, 150, 70, 255))
px(img, 14, 6, (255, 150, 70, 255))
outline(img, 2, 1, 13, 13, (70, 50, 30, 255))
save(img, "power_pickaxe.png")

# Lucky Charm: white sticker with a struck-through character mark.
img = new()
rect(img, 3, 3, 12, 12, (245, 240, 225, 255))
rect(img, 4, 4, 11, 11, (255, 252, 240, 255))
rect(img, 6, 6, 9, 9, (200, 50, 50, 255))
px(img, 7, 7, (255, 230, 230, 255))
outline(img, 2, 2, 13, 13, (120, 90, 50, 255))
save(img, "lucky_charm.png")

# Premonition Antenna: antenna with warning waves.
img = new()
rect(img, 7, 4, 8, 13, (150, 150, 160, 255))
rect(img, 6, 12, 9, 13, (100, 100, 110, 255))
px(img, 7, 3, (255, 80, 60, 255))
rect(img, 4, 4, 5, 7, (255, 150, 60, 255))
rect(img, 10, 4, 11, 7, (255, 150, 60, 255))
rect(img, 2, 3, 3, 9, (255, 200, 80, 255))
rect(img, 12, 3, 13, 9, (255, 200, 80, 255))
outline(img, 6, 2, 9, 13, (70, 70, 80, 255))
save(img, "premonition_antenna.png")

# Treasure Paper: parchment with a red X.
img = new()
rect(img, 2, 2, 13, 13, (235, 215, 165, 255))
rect(img, 3, 3, 12, 12, (248, 232, 190, 255))
px(img, 5, 5, (200, 60, 60, 255))
px(img, 10, 5, (200, 60, 60, 255))
px(img, 6, 6, (200, 60, 60, 255))
px(img, 9, 6, (200, 60, 60, 255))
px(img, 7, 7, (230, 80, 80, 255))
px(img, 8, 7, (230, 80, 80, 255))
px(img, 6, 8, (200, 60, 60, 255))
px(img, 9, 8, (200, 60, 60, 255))
px(img, 5, 9, (200, 60, 60, 255))
px(img, 10, 9, (200, 60, 60, 255))
outline(img, 1, 1, 14, 14, (120, 95, 50, 255))
save(img, "treasure_paper.png")

# Mini Rain Cloud: small cloud with drops.
img = new()
for y in range(2, 7):
    for x in range(3, 13):
        dx = x - 7.5
        dy = y - 4.2
        if dx * dx / 20.0 + dy * dy / 5.0 <= 1.0:
            px(img, x, y, (235, 240, 250, 255))
rect(img, 4, 6, 11, 7, (205, 215, 230, 255))
px(img, 5, 9, (80, 150, 230, 255))
px(img, 8, 10, (80, 150, 230, 255))
px(img, 11, 9, (80, 150, 230, 255))
px(img, 7, 12, (120, 190, 255, 255))
px(img, 10, 13, (120, 190, 255, 255))
outline(img, 2, 1, 13, 7, (90, 120, 150, 255))
save(img, "mini_rain_cloud.png")

# Eskimo Extract: bottle with snowflake.
img = new()
rect(img, 5, 4, 10, 13, (120, 190, 230, 255))
rect(img, 6, 5, 9, 12, (180, 225, 250, 255))
rect(img, 6, 2, 9, 4, (235, 235, 240, 255))
rect(img, 6, 1, 9, 1, (160, 160, 170, 255))
px(img, 7, 7, (255, 255, 255, 255))
px(img, 8, 7, (255, 255, 255, 255))
px(img, 7, 8, (255, 255, 255, 255))
px(img, 8, 8, (255, 255, 255, 255))
px(img, 6, 9, (255, 255, 255, 255))
px(img, 9, 9, (255, 255, 255, 255))
outline(img, 4, 1, 11, 14, (60, 100, 130, 255))
save(img, "eskimo_extract.png")

# Karaoke King: microphone with music notes.
img = new()
rect(img, 5, 6, 10, 11, (90, 90, 100, 255))
rect(img, 6, 7, 9, 10, (180, 180, 195, 255))
rect(img, 7, 11, 8, 14, (120, 120, 130, 255))
rect(img, 6, 14, 9, 14, (90, 90, 100, 255))
px(img, 12, 3, (255, 210, 60, 255))
px(img, 12, 4, (255, 210, 60, 255))
px(img, 11, 5, (255, 210, 60, 255))
px(img, 3, 5, (120, 200, 255, 255))
px(img, 3, 6, (120, 200, 255, 255))
px(img, 2, 7, (120, 200, 255, 255))
outline(img, 4, 5, 11, 12, (50, 50, 60, 255))
save(img, "karaoke_king.png")

# Ability Cassette: cassette tape.
img = new()
rect(img, 2, 4, 13, 12, (70, 70, 80, 255))
rect(img, 3, 5, 12, 11, (120, 120, 135, 255))
rect(img, 4, 6, 11, 8, (235, 235, 240, 255))
rect(img, 4, 9, 6, 10, (60, 60, 70, 255))
rect(img, 9, 9, 11, 10, (60, 60, 70, 255))
px(img, 5, 9, (200, 200, 210, 255))
px(img, 10, 9, (200, 200, 210, 255))
outline(img, 1, 3, 14, 13, (40, 40, 50, 255))
save(img, "ability_cassette.png")

# Forgetting Stick: stick with a swirling forget spiral.
img = new()
for i in range(0, 9):
    px(img, 3 + i, 12 - i, (150, 105, 60, 255))
    px(img, 4 + i, 12 - i, (120, 80, 45, 255))
rect(img, 10, 2, 13, 5, (170, 120, 200, 255))
px(img, 11, 3, (240, 220, 255, 255))
px(img, 12, 4, (220, 190, 250, 255))
px(img, 13, 6, (190, 150, 230, 255))
px(img, 9, 4, (190, 150, 230, 255))
outline(img, 2, 1, 14, 13, (70, 50, 30, 255))
save(img, "forget_stick.png")

# Age Spring Rope: rope circle with red and blue drops.
img = new()
for x in range(3, 13):
    px(img, x, 3, (180, 140, 90, 255))
    px(img, x, 12, (180, 140, 90, 255))
for y in range(3, 13):
    px(img, 3, y, (180, 140, 90, 255))
    px(img, 12, y, (180, 140, 90, 255))
rect(img, 6, 6, 7, 9, (220, 60, 60, 255))
rect(img, 8, 6, 9, 9, (70, 110, 220, 255))
px(img, 6, 10, (255, 140, 140, 255))
px(img, 9, 10, (140, 180, 255, 255))
outline(img, 2, 2, 13, 13, (90, 70, 45, 255))
save(img, "age_rope.png")

# Pencil Missile: pencil with fins and a flame.
img = new()
for i in range(0, 8):
    px(img, 3 + i, 12 - i, (230, 200, 90, 255))
    px(img, 3 + i, 13 - i, (180, 150, 60, 255))
rect(img, 10, 2, 13, 5, (210, 180, 80, 255))
px(img, 12, 1, (255, 80, 60, 255))
rect(img, 4, 10, 5, 13, (200, 70, 60, 255))
rect(img, 7, 8, 8, 10, (200, 70, 60, 255))
px(img, 2, 13, (255, 200, 80, 255))
outline(img, 2, 1, 14, 14, (90, 70, 30, 255))
save(img, "pencil_missile.png")

# Date Change Watch: watch face with a date window.
img = new()
for y in range(3, 13):
    for x in range(4, 13):
        dx = x - 8.0
        dy = y - 8.0
        if dx * dx + dy * dy <= 18:
            px(img, x, y, (230, 200, 80, 255))
rect(img, 6, 6, 10, 9, (255, 255, 245, 255))
rect(img, 7, 7, 9, 8, (80, 80, 90, 255))
rect(img, 7, 2, 8, 3, (160, 160, 170, 255))
rect(img, 7, 12, 8, 13, (160, 160, 170, 255))
outline(img, 3, 2, 13, 13, (100, 80, 30, 255))
save(img, "date_watch.png")

print("generated:", sorted(os.listdir(OUT)))

