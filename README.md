# Nova TV Launcher

Nova TV, Android TV / Google TV cihazlarında denenmek üzere geliştirilmiş sade, sinematik ve düşük kaynak tüketimini önceleyen bir ana ekran prototipidir.

## Bu sürümde yapılanlar

- Sabit uygulama listesi kaldırıldı. Kurulu uygulamalar `LEANBACK_LAUNCHER` ve `LAUNCHER` kategorilerinden keşfedilir.
- Android'in paket görünürlüğü için iki sınırlı `<queries>` bildirimi eklendi; `QUERY_ALL_PACKAGES` gibi geniş bir izin kullanılmıyor.
- TV uygulama etkinliği varsa o tercih edilir; aynı paketin normal launcher etkinliği yedek seçenek olarak kullanılır.
- Uygulama adları ve ikonları gerçek kurulumdan alınır. İkonlar arka planda 80×80 piksel bitmap'lere dönüştürülür.
- Paket taraması ve ikon yükleme ana UI iş parçacığı dışında gerçekleştirilir.
- Uygulama listesi boş veya yükleme başarısız olduğunda anlaşılır durum ve yeniden deneme ekranı gösterilir.
- Kullanıcı başka bir uygulamadan veya Ayarlar'dan geri döndüğünde katalog yeniden taranır.
- Arayüzde uzak sunuculardan görsel indirme, video arka planı, blur veya sürekli çalışan animasyonlar yoktur. Odak animasyonu kısa ve sınırlıdır.
- CI akışındaki hatayı gizleyen `|| echo` davranışı kaldırıldı. Derleme veya test başarısız olursa GitHub Actions işi de başarısız olur.
- Gradle Wrapper JAR'ı kaynak arşivinde bulunmadığı için `gradlew` ve `gradlew.bat`, Gradle 8.9 dağıtımını ilk kullanımda kullanıcı önbelleğine indirip çalıştıran küçük bootstrap betikleri olarak eklendi.

## Kumanda sesleri (1.1.1)

- Uygulama kartları arasında odak taşındığında çok kısa, yumuşak bir navigasyon sesi çalar.
- OK ile uygulama açılırken ayrı ve hafif bir onay sesi kullanılır.
- Ana ekran ilk kez açılırken ses çalmaz; hızlı kumanda tekrarlarında sesler sınırlandırılır.
- Sesler internetten indirilmez; uygulama içindeki küçük WAV dosyaları ve Android `SoundPool` kullanılır.
- Üst çubuktaki **SES AÇIK / SES KAPALI** düğmesi tercihi cihazda saklar. Varsayılan olarak açıktır.
- Ses seviyesi düşük tutulmuştur; televizyonun kendi ses düzeyi yine geçerlidir.

## Gereksinimler

- JDK 17
- Android SDK Platform 35 ve Build Tools 35.0.0
- İnternet bağlantısı: ilk Gradle dağıtımı ve Android bağımlılıkları indirilirken gereklidir
- Android Studio'nun güncel bir sürümü önerilir

## Derleme

### Windows

Proje klasöründe Komut İstemi veya PowerShell açıp çalıştırın:

```bat
gradlew.bat clean testDebugUnitTest assembleDebug
```

### Linux / macOS

```sh
./gradlew clean testDebugUnitTest assembleDebug
```

APK şu konumda oluşur:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Alternatif olarak Android Studio'da projeyi açıp Gradle eşitlemesinin tamamlanmasını bekleyin ve `app` yapılandırması için `assembleDebug` çalıştırın.

## TV'ye yükleme

1. Geliştirici seçeneklerini ve ağ hata ayıklamayı TV üzerinde açın.
2. Bilgisayarda ADB kuruluysa şu komutları kullanın:

```sh
adb connect TV_IP_ADRESI:5555
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

3. TV'de Nova TV'yi açın. Ana ekran olarak seçme seçeneği cihazın Android sürümüne ve üretici arayüzüne bağlıdır; her Google TV cihazında bu seçeneğin sunulacağı garanti edilemez.

## Performans yaklaşımı

- Uygulama listesi yalnızca açılışta ve uygulamaya dönüşte taranır.
- İkonlar küçük bitmap'ler olarak hazırlanır ve yatay listelerde tembel/lazy içerik kullanılır.
- Görseller uzaktan indirilmez; ağ bağlantısı launcher'ın ana ekranını oluşturmak için gerekli değildir.
- Blur, video arka planı, parçacık efektleri ve ağır gölge katmanları kullanılmaz.

## Bilinen sınırlar

- Uygulamaların keşfedilmesi, o uygulamanın tüm cihazlarda kesin açılacağı anlamına gelmez. Bazı üreticiler veya uygulamalar özel davranışlar gösterebilir.
- Bazı cihazlar üçüncü taraf Home uygulamalarının varsayılan olarak seçilmesini veya Home tuşuna atanmasını engelleyebilir.
- Bu sürümün gerçek cihazlarda APK derlemesi ve üretici uyumluluğu henüz bu kaynak paketinden doğrulanmış değildir. İlk TV testinden sonra cihaz modeli, Android sürümü ve oluşan hata mesajlarıyla uyumluluk sorunları hedefli olarak düzeltilebilir.
