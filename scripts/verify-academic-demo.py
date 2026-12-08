"""Smoke-test the shared academic demo on Android with networking disabled."""

from pathlib import Path
import re
import subprocess
import time
from xml.etree import ElementTree


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=30).strip()


def find(text):
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        filename = "/sdcard/academic-demo.xml"
        adb("shell", "uiautomator", "dump", filename)
        for node in ElementTree.fromstring(adb("shell", "cat", filename)).iter("node"):
            if node.get("text") == text or node.get("content-desc") == text:
                bounds = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
                if len(bounds) == 4 and bounds[2] > bounds[0] and bounds[3] > bounds[1]:
                    return bounds
        time.sleep(0.5)
    raise AssertionError(f"Android control not found: {text}")


def tap(text):
    x1, y1, x2, y2 = find(text)
    adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))


def capture(name):
    Path(f"academic-{name}.png").write_bytes(subprocess.check_output(["adb", "exec-out", "screencap", "-p"]))


apk, = Path("composeApp/build/outputs/apk/debug").glob("*.apk")
adb("install", "-r", str(apk))
adb("shell", "svc", "wifi", "disable")
adb("shell", "svc", "data", "disable")
adb("shell", "am", "start", "-W", "-n", "com.example.marsphotos/com.example.sicedroid.MainActivity", "--ez", "demo_academic", "true")
find("Próxima clase")
capture("home")
tap("Horario")
tap("Martes")
find("Lab. 1")
capture("schedule")
tap("Inicio")
tap("Calificaciones")
tap("Finales")
find("96")
capture("grades")
tap("Inicio")
tap("Horario")
find("Lab. 1")
tap("Inicio")
tap("Calificaciones")
find("96")
print("Horario y calificaciones verificados en Android sin conexión.")
