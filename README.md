# Keyboard Gaul

Project Android keyboard (IME) dengan:
- Layout QWERTY dan angka/simbol.
- Konversi kata formal ↔ bahasa gaul melalui tombol ⇄.
- Koreksi typo dasar yang dapat diaktif/nonaktifkan.
- Statistik jumlah ketikan dan kata.
- Halaman Wrapped sederhana.

## Build APK melalui GitHub Actions
Workflow ada di `.github/workflows/build.yml`. Push ke branch `main` atau `master`, lalu buka tab **Actions**. Setelah workflow berhasil, unduh artifact **KeyboardGaul-APK**.

Tidak memerlukan `gradlew` atau folder `gradle/wrapper`; workflow memasang Gradle 8.2.1 pada runner GitHub.
