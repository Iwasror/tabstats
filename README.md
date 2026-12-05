# TabStats — Minecraft 1.21.1 NeoForge (server-side only)

Format TAB pemain: `Nama | HP/MaxHP | playtime` — contoh `Iwas | 20/20 | 12h 35m`, `Player3 | 7/20 | 45m`.

- HP: `getHealth()` / `getMaxHealth()` asli, dibulatkan ke atas.
- Playtime: statistik bawaan `minecraft:play_time` (tersimpan di `world/stats/<uuid>.json`, tahan restart).
- Refresh 1x/detik per pemain; paket hanya dikirim jika teks berubah.
- Memakai `PlayerEvent.TabListNameFormat` + `ServerPlayer.refreshTabListName()`; tanpa custom packet, scoreboard tidak disentuh.
- Client vanilla bisa join tanpa mod.

## Build
Butuh JDK 21 + Gradle (atau buat wrapper: `gradle wrapper`), lalu:

    gradle build

Hasil: `build/libs/tabstats-1.0.0.jar`

## Status
Source ini BELUM dikompilasi dan BELUM diuji di dedicated server.
