# Point Diskusi — Nebula 3D Studio
Terakhir diperbarui: 22 Desember 2026

## Untuk melanjutkan di akun lain
Unggah: point.md, Nebula-3D-Studio.zip (atau link repo), build.yml, prompt master, dan 2 gambar referensi.
Aturan saya: setiap poin diskusi dicatat di point.md, terutama sebelum limit token.

## Permintaan
- App Android native 3D modeling, com.nebula3d.studio, v0.1.0, repo Nebula-3D-Studio (spesifikasi lengkap di prompt master, 8 fase).
- Dikelola dari HP; APK lewat GitHub Actions. Tidak boleh fitur palsu atau klaim tanpa bukti.
- Referensi: gambar Home (sidebar + kartu proyek) dan gambar editor (menu atas, toolbar kiri, joystick kiri).

## Status Fase 1
Sudah ditulis:
- Home: New / Open / Rename / Duplicate / Delete / cari / urut terakhir dibuka
- Simpan proyek JSON (termasuk posisi kamera)
- Viewport OpenGL ES 3.0: kubus 2×2×2, grid, sumbu
- Joystick kiri, orbit 1 jari, pinch zoom + pan 2 jari, reset kamera
- Mesh Engine C++: kubus, extrude, triangulasi (tes host LULUS)
- Workflow build.yml

Belum diverifikasi: build APK (belum pernah dijalankan), aplikasi belum dicoba di HP.

Belum dibuat: animasi splash/welcome, thumbnail, folder, grid view, sidebar lain, drawer HP, menu editor & toolbar, seleksi/gizmo, undo/redo, pengaturan joystick, double-tap fokus, tes Kotlin, workflow release bertanda tangan.

## Keputusan teknis
- Tanpa Jetpack/Filament dulu agar build pertama sederhana (Filament menyusul di fase material).
- Sumbu Y ke atas (seperti Roblox/glTF), gambar referensi memakai Z ke atas.

## Langkah berikutnya
1. Jalankan build di GitHub; kirim log bila gagal.
2. Sisa Fase 1: menu editor, toolbar, seleksi objek, gizmo, thumbnail.
3. Fase 2: seleksi vertex/edge/face, extrude dari UI, inset, bevel, undo/redo.
