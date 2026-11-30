"""Generate Thai AI voice clips for ThaiTalkingMobs.
Requires: pip install edge-tts and FFmpeg available on PATH.
Run from the project root: python scripts/generate_audio.py
Internet connection is required for text-to-speech generation.
"""
import asyncio
import shutil
import subprocess
from pathlib import Path
import edge_tts

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/thaitalkingmobs/sounds/voice"
OUT.mkdir(parents=True, exist_ok=True)

MALE = "th-TH-NiwatNeural"
FEMALE = "th-TH-PremwadeeNeural"

CLIPS = [
    ("villager_01", FEMALE, "สวัสดีจ้า วันนี้มาซื้ออะไรดี?"),
    ("villager_02", MALE, "ยินดีต้อนรับครับ ร้านเราเด็ดทุกร้าน เอ๊ย เด็ดทุกชิ้น!"),
    ("villager_03", FEMALE, "เอมเมอรัลด์พร้อมไหมจ๊ะ?"),
    ("villager_04", MALE, "ลดให้ไม่ได้แล้วครับ ขาดทุนจนจะกินหญ้าแทนข้าวแล้ว!"),
    ("villager_05", FEMALE, "อย่าวิ่งในหมู่บ้านสิจ๊ะ เดี๋ยวชนแปลงแครอท!"),
    ("villager_06", MALE, "วันนี้อากาศดี เหมาะกับการปลูกมันฝรั่งจริง ๆ"),
    ("zombie_01", MALE, "หิวแล้ววว มีสมองเหลือไหม?"),
    ("zombie_02", FEMALE, "อย่าเพิ่งหนีสิ เราแค่อยากทักทาย!"),
    ("zombie_03", MALE, "สมองอยู่ไหน สมองอยู่ไหน!"),
    ("zombie_04", FEMALE, "คืนนี้มีใครไม่นอนบ้างจ๊ะ?"),
    ("skeleton_01", MALE, "ใจเย็น ๆ กระดูกฉันลั่น!"),
    ("skeleton_02", FEMALE, "ยิงแม่นไหมล่ะ ลองหลบดูสิ!"),
    ("skeleton_03", MALE, "ขอเวลาหากระดูกตัวเองก่อน!"),
    ("creeper_01", MALE, "ขอเข้าไปใกล้ ๆ หน่อยนะ เพื่อน!"),
    ("creeper_02", FEMALE, "มีเรื่องจะคุยด้วย... ใกล้อีกนิดสิ!"),
    ("creeper_03", MALE, "อย่าตกใจนะ ฉันแค่ตื่นเต้น!"),
    ("witch_01", FEMALE, "ฮ่า ๆ วันนี้มีโพชั่นสูตรใหม่!"),
    ("witch_02", FEMALE, "อยากได้ยาเพิ่มพลังไหมจ๊ะ?"),
    ("witch_03", MALE, "เอ๊ะ! หยิบขวดผิดอีกแล้ว!"),
    ("enderman_01", MALE, "มองอะไรอยู่เหรอ..."),
    ("enderman_02", FEMALE, "บล็อกนี้ฉันขอยืมนะ!"),
    ("enderman_03", MALE, "อย่าจ้องตาสิ เขินนะ!"),
    ("spider_01", FEMALE, "ใยแมงมุมติดหัวแล้วจ้า!"),
    ("spider_02", MALE, "เดินดี ๆ ระวังใยฉันด้วย!"),
    ("spider_03", FEMALE, "คืนนี้ฉันเข้าเวรเฝ้าถ้ำ!"),
    ("other_01", MALE, "ใครเรียกฉันเมื่อกี้?"),
    ("other_02", FEMALE, "วันนี้เรามาสร้างความวุ่นวายกัน!"),
    ("other_03", MALE, "เดี๋ยวก่อน ขอวอร์มเสียงก่อน!"),
    ("other_04", FEMALE, "เจอกันแล้วนะนักผจญภัย!")
]

async def make_clip(name: str, voice: str, text: str):
    mp3 = OUT / f"{name}.mp3"
    ogg = OUT / f"{name}.ogg"
    communicate = edge_tts.Communicate(text, voice)
    await communicate.save(str(mp3))
    subprocess.run([
        "ffmpeg", "-y", "-i", str(mp3), "-ac", "1", "-c:a", "libvorbis", "-q:a", "4", str(ogg)
    ], check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    mp3.unlink(missing_ok=True)
    print(f"สร้างแล้ว: {ogg.name}")

async def main():
    if not shutil.which("ffmpeg"):
        raise SystemExit("ไม่พบ FFmpeg กรุณาติดตั้ง FFmpeg และเพิ่มลง PATH ก่อน")
    for clip in CLIPS:
        await make_clip(*clip)
    print(f"\nเสร็จแล้ว! สร้างไฟล์เสียง {len(CLIPS)} ไฟล์ใน {OUT}")

if __name__ == "__main__":
    asyncio.run(main())
