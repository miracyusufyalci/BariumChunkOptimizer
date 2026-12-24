# VeloxChunk — Minecraft Fabric Optimizasyon Modu

Bu paket, yapılandırdığınız ayarlara göre üretilmiş tam teşekküllü bir **Fabric mod kaynak projesidir**.

## Öne Çıkan Özellikler
- **Hedef Sürüm**: Minecraft `26.3` (Java `25`, Fabric Loader `0.19.5`, Resmi Mojang Mappings)
- **Çoklu Sürüm Desteği**: Açık (1.16.5 – 26.3 sürüm köprüsü)
- **Genişletilmiş Chunk Sınırı**: `32` yerine `256` chunk (Aktif varsayılan: `128`)
- **4 Katmanlı LOD Halkaları**:
  - Halka 0 (Tam Detay): `0 – 16` chunk
  - Halka 1 (Hafif Mesh): `16 – 44` chunk
  - Halka 2 (Sütun Vekilleri): `44 – 96` chunk
  - Halka 3 (Ufuk Karosu): `96 – 128` chunk
- **Bellek Optimizasyonu**: Aktif (`512 MB` DirectByteBuffer havuzu, palet sıkıştırması: Açık)
- **Ağır Mod Uyumluluk Köprüleri**: Sodium, Iris Shaders, Lithium, Create Fabric, FerriteCore, ImmediatelyFast

## `.jar` Dosyasına Derleme
1. Bu ZIP arşivini bir klasöre çıkartın.
2. Bilgisayarınızda **Java 25** ve **Gradle** kurulu ise terminalde şu komutu çalıştırın:
   ```bash
   gradle build
   ```
3. Oluşan `.jar` dosyasını `build/libs/` klasöründen alıp Minecraft `mods/` klasörüne kopyalayın.
4. Bilgisayarınızda Gradle kurulu değilse projeyi GitHub deponuza yükleyip `.github/workflows/build.yml` iş akışını çalıştırarak hazır `.jar` çıktısını indirebilirsiniz.

## Düşük Sistemli Bilgisayarlar İçin Önerilen JVM Bayrakları
```text
-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40
```

## Konfigürasyon Dosyası
Mod ilk açılışta `config/veloxchunk.json` dosyasını oluşturur. Tüm chunk limitleri, RAM bütçesi ve uyarlamalı yük dengeleyici ayarları oyun içinden veya bu dosyadan düzenlenebilir.
