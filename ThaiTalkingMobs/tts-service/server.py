from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import asyncio
import json
import os
import subprocess
import tempfile

import edge_tts

HOST = "127.0.0.1"
PORT = 8765
ALLOWED_VOICES = {"th-TH-NiwatNeural", "th-TH-PremwadeeNeural"}


class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/tts":
            self.send_error(404)
            return

        try:
            length = int(self.headers.get("Content-Length", "0"))
            if length <= 0 or length > 16_384:
                self.send_error(413, "Request too large")
                return

            payload = json.loads(self.rfile.read(length).decode("utf-8"))
            text = str(payload.get("text", "")).strip()
            voice = payload.get("voice", "th-TH-NiwatNeural")

            if not text or len(text) > 300:
                self.send_error(400, "Text must contain 1-300 characters")
                return
            if voice not in ALLOWED_VOICES:
                voice = "th-TH-NiwatNeural"

            with tempfile.TemporaryDirectory() as folder:
                mp3_path = os.path.join(folder, "speech.mp3")
                wav_path = os.path.join(folder, "speech.wav")

                async def create_audio():
                    communicator = edge_tts.Communicate(text, voice)
                    await communicator.save(mp3_path)

                asyncio.run(create_audio())
                subprocess.run(
                    ["ffmpeg", "-y", "-loglevel", "error", "-i", mp3_path,
                     "-ac", "1", "-ar", "22050", wav_path],
                    check=True,
                    timeout=30
                )

                with open(wav_path, "rb") as audio_file:
                    audio = audio_file.read()

            self.send_response(200)
            self.send_header("Content-Type", "audio/wav")
            self.send_header("Content-Length", str(len(audio)))
            self.send_header("Cache-Control", "no-store")
            self.end_headers()
            self.wfile.write(audio)

        except Exception as exc:
            print("TTS error:", exc)
            self.send_error(500, "Could not generate speech")

    def log_message(self, fmt, *args):
        print("[TTS]", fmt % args)


if __name__ == "__main__":
    print(f"ThaiTalkingMobs TTS listening at http://{HOST}:{PORT}")
    print("Press Ctrl+C to stop.")
    ThreadingHTTPServer((HOST, PORT), Handler).serve_forever()
