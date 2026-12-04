# Nova TV Launcher 1.1.1 — Test Raporu

## Bu sürümde yapılanlar
- Uygulamalar arasında odak taşındığında kısa, yumuşak navigasyon sesi.
- OK ile uygulama başlatılırken ayrı bir onay tonu.
- Ses ayarını kalıcı olarak saklayan SES AÇIK / SES KAPALI kontrolü.
- Ana ekran ilk odak aldığında ses çalmaması ve hızlı D-pad tekrarlarında 78 ms sınırlandırma.
- İnternet veya dış ses dosyası gerektirmeyen iki küçük WAV kaynağı.
- Sürüm 1.1.1 / versionCode 3.

## Kaynak kontrolleri
- WAV biçimi doğrulandı: mono, PCM 16-bit, 44.1 kHz.
- `nav_tick.wav`: yaklaşık 58 ms.
- `activate_chime.wav`: yaklaşık 116 ms.
- Manifestte yeni izin gerektiren bir değişiklik yok.
- Kaynak çağrıları ve ses ayarı akışı statik olarak gözden geçirildi.
- `UiSoundEffects.kt`, Android API isimlerini temsil eden geçici test iskeletleriyle Kotlin tip/sözdizimi kontrolünden geçirildi.
- Proje Kotlin dosyalarında parser sözdizimi hatası belirtisi bulunmadı; Compose ve Android bağımlılıkları olmadığı için bu kontrol gerçek derleme yerine geçmez.

## Bu ortamda çalıştırılamayanlar
- Android SDK ve gerekli Gradle bağımlılıkları bu çalışma ortamında mevcut değil; bu nedenle Android derlemesi ve birim testleri çalıştırılamadı.
- Gerçek Android TV cihazında ses şiddeti, uzaktan kumanda odağı ve cihazların ses yönlendirmesi doğrulanamadı.

## Televizyonda kontrol listesi
1. Ana ekran açıldığında istemsiz başlangıç sesi gelmemeli.
2. Uygulama kartları arasında yön tuşlarıyla ilerlerken kısa ve yumuşak bir tick duyulmalı.
3. OK ile uygulama seçildiğinde kısa, farklı bir onay tonu duyulmalı.
4. Hızlı tuş tekrarlarında sesler rahatsız edici şekilde üst üste binmemeli.
5. Üst çubuktaki SES KAPALI seçildiğinde navigasyon ve açılış sesleri susmalı.
6. Launcher kapatılıp tekrar açıldığında ses tercihi korunmalı.
7. Ses açıkken TV'nin medya ses düzeyiyle normal şekilde kontrol edilebilmeli.
