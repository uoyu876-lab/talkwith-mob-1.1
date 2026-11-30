# Thai Talking Mobs — Minecraft Java 1.21.1 / Fabric

ม็อดเพิ่มเสียงพูดภาษาไทยแบบสุ่มให้ชาวบ้านและมอนสเตอร์ โดยมีเสียง AI ภาษาไทยชายและหญิง โทนตลกมีชีวิตชีวา

## สิ่งที่มีในโปรเจกต์

- ชาวบ้าน, Zombie, Skeleton, Creeper, Witch, Enderman, Spider และมอนสเตอร์กลุ่มอื่น
- สุ่มเสียงพูดจากหลายประโยคต่อกลุ่ม
- เล่นเสียงเมื่อสิ่งมีชีวิตอยู่ใกล้ผู้เล่น (ระยะประมาณ 14 บล็อก)
- มี cooldown ต่อสิ่งมีชีวิตเพื่อลดการพูดถี่เกินไป
- สคริปต์สร้างเสียง AI ภาษาไทย 29 คลิป และแปลงเป็น OGG Mono ให้ Minecraft

## สิ่งที่ต้องติดตั้ง

1. Minecraft Java Edition 1.21.1
2. Fabric Loader 0.16.0 หรือใหม่กว่า
3. Fabric API สำหรับ 1.21.1
4. Java 21 (สำหรับ Build)
5. Gradle 8.10+ หรือเปิดโปรเจกต์ด้วย IntelliJ IDEA ที่รองรับ Gradle
6. Python 3.10+ และ FFmpeg (เฉพาะตอนสร้างเสียง)

## ขั้นตอนที่ 1 — สร้างไฟล์เสียง AI ภาษาไทย

เปิด Command Prompt ในโฟลเดอร์โปรเจกต์ แล้วรัน:

```bat
py -m pip install -r requirements-audio.txt
py scripts\generate_audio.py
```

สคริปต์จะใช้เสียงภาษาไทยจาก Microsoft Edge TTS ผ่านแพ็กเกจ `edge-tts` และต้องเชื่อมต่ออินเทอร์เน็ต จากนั้นจะสร้างไฟล์ `.ogg` ไว้ใน:

`src/main/resources/assets/thaitalkingmobs/sounds/voice/`

ถ้าแจ้งว่าไม่พบ `ffmpeg` ให้ติดตั้ง FFmpeg และเพิ่มโฟลเดอร์ `bin` ของ FFmpeg ลงใน PATH แล้วเปิด Command Prompt ใหม่

## ขั้นตอนที่ 2 — Build เป็นไฟล์ JAR

วิธีง่ายที่สุด:

1. เปิด IntelliJ IDEA
2. เลือก Open แล้วเลือกโฟลเดอร์ `ThaiTalkingMobs-1.21.1-Fabric`
3. รอ Gradle Sync ให้เสร็จ
4. เปิด Gradle Tasks > build > build หรือเปิด Command Prompt แล้วรัน `gradle build`
5. ไฟล์ม็อดจะอยู่ใน `build/libs/ThaiTalkingMobs-1.0.0.jar`

**สำคัญ:** ต้องสร้างเสียงตามขั้นตอนที่ 1 ก่อน Build เพื่อให้เสียงภาษาไทยอยู่ใน JAR

## ขั้นตอนที่ 3 — ติดตั้งใน Minecraft

1. ปิดเกม Minecraft
2. กด `Win + R` แล้วพิมพ์ `%appdata%\.minecraft\mods`
3. นำ `ThaiTalkingMobs-1.0.0.jar` ไปวางในโฟลเดอร์ `mods`
4. ตรวจสอบว่ามี Fabric API สำหรับ Minecraft 1.21.1 อยู่ใน `mods` ด้วย
5. เปิด Launcher แล้วเลือกโปรไฟล์ Fabric 1.21.1
6. เข้าโลก แล้วเข้าใกล้ชาวบ้านหรือมอนสเตอร์เพื่อรอฟังเสียงพูด

## การปรับแต่ง

- แก้ประโยค/เสียงชายหญิงได้ใน `scripts/generate_audio.py`
- รายชื่อเสียงของแต่ละกลุ่มอยู่ใน `src/main/resources/assets/thaitalkingmobs/sounds.json`
- ระยะตรวจจับเสียงและความถี่สุ่มอยู่ใน `ThaiTalkingMobsClient.java`

## หมายเหตุ

- ZIP นี้เป็น **โปรเจกต์ซอร์สโค้ดพร้อมสคริปต์สร้างเสียง** ไม่ใช่ไฟล์ JAR ที่ Build แล้ว
- ไฟล์เสียง AI ยังไม่ได้ฝังมาใน ZIP เพราะต้องสร้างผ่าน TTS ออนไลน์บนเครื่องของผู้ใช้
- เสียงพูดทำงานฝั่ง Client ผู้เล่นแต่ละคนต้องติดตั้งม็อดนี้เองเพื่อได้ยินเสียง
- หากใช้เซิร์ฟเวอร์ Multiplayer ม็อดนี้ไม่จำเป็นต้องติดตั้งฝั่งเซิร์ฟเวอร์
