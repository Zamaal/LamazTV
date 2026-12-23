import colorsys
import json
from pathlib import Path

res = Path(__file__).resolve().parents[2] / "app/src/main/res"
tile = "M 28,5 H 80 Q 103,5 103,28 V 80 Q 103,103 80,103 H 28 Q 5,103 5,80 V 28 Q 5,5 28,5 Z"
letter = "M 30,23 H 42 Q 48,23 48,29 V 67 Q 48,69 50,69 H 76 Q 82,69 82,75 V 81 Q 82,87 76,87 H 30 Q 24,87 24,81 V 29 Q 24,23 30,23 Z"
reflection = "M 24,49 Q 32,36 48,30 V 44 Q 33,49 24,65 Z"
triangle = "M 60,28 L 86,43 Q 93,47 86,51 L 60,65 Q 53,69 53,61 V 33 Q 53,24 60,28 Z"

def rotate_hue(color, change):
    color = color.lstrip("#")
    r, g, b = [int(color[index:index+2], 16) / 255 for index in (0, 2, 4)]
    hue, lightness, saturation = colorsys.rgb_to_hls(r, g, b)
    return "#" + "".join(f"{round(c*255):02X}" for c in colorsys.hls_to_rgb((hue + change) % 1, lightness, saturation))

def gradient_path(path, start, end, stops, stroke=None):
    line = f'        <path android:pathData="{path}"'
    if stroke:
        line += f' android:strokeColor="{stroke}" android:strokeWidth="0.8"'
    lines = [line + ">", '            <aapt:attr name="android:fillColor">',
             f'                <gradient android:startX="{start[0]}" android:startY="{start[1]}" android:endX="{end[0]}" android:endY="{end[1]}">']
    for offset, color in stops:
        lines.append(f'                    <item android:offset="{offset}" android:color="{color}" />')
    lines.extend(["                </gradient>", "            </aapt:attr>", "        </path>"])
    return "\n".join(lines)

hues = {"cobalt": 0.0, "eggshell": 0.14, "petrol": -0.15, "sunflower": -0.50,
        "tomato": 0.43, "board": -0.24, "olive": -0.42, "olive_cream": -0.37, "pixel": -0.31}
base_stops = [(0.0, "#75EDFF"), (0.32, "#358BFF"), (0.68, "#233DEB"), (1.0, "#628AFF")]
tile_stops = [(0.0, "#211540"), (1.0, "#100C24")]
triangle_stops = [(0.0, "#FFE6FF"), (0.49, "#C188FF"), (1.0, "#7742F1")]

palettes = {}
for name, shift in hues.items():
    letter_stops = [(offset, rotate_hue(color, shift)) for offset, color in base_stops]
    palettes[name] = letter_stops
    for family, scale in (("mark", ""), ("launcher", ' android:scaleX="0.65" android:scaleY="0.65"')):
        xml = "\n".join([
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
            '    xmlns:aapt="http://schemas.android.com/aapt"',
            '    android:width="108dp" android:height="108dp"',
            '    android:viewportWidth="108" android:viewportHeight="108">',
            f'    <group android:name="lamaz_mark" android:pivotX="54" android:pivotY="54"{scale}>',
            gradient_path(tile, (10, 4), (97, 102), tile_stops, "#554779A4"),
            gradient_path(letter, (24, 21), (77, 84), letter_stops, "#906CC6FF"),
            f'        <path android:pathData="{reflection}" android:fillColor="#24BBE4FF" />',
            gradient_path(triangle, (52, 25), (79, 63), triangle_stops, "#90ECD2FF"),
            "    </group>",
            "</vector>",
            "",
        ])
        (res / "drawable" / f"lamaz_{family}_{name}.xml").write_text(xml, encoding="utf-8", newline="\n")

print(json.dumps({
    "palette": palettes, "tile": tile, "letter": letter, "reflection": reflection, "triangle": triangle,
    "tileStops": tile_stops, "triangleStops": triangle_stops,
}))
