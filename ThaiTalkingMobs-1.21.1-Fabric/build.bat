@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo === Thai Talking Mobs - Build ===
where gradle >nul 2>nul
if errorlevel 1 (
  echo ไม่พบคำสั่ง gradle กรุณาเปิดโฟลเดอร์นี้ด้วย IntelliJ IDEA หรือ ติดตั้ง Gradle 8.10+
  pause
  exit /b 1
)
gradle build
if errorlevel 1 (
  echo Build ไม่สำเร็จ กรุณาตรวจสอบข้อความ error ด้านบน
  pause
  exit /b 1
)
echo.
echo สำเร็จ! ไฟล์ม็อดอยู่ใน build\libs\
explorer "%~dp0build\libs"
pause
