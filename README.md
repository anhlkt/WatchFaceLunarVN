# Lịch âm Việt Nam cho Galaxy Watch

Mặt đồng hồ kim hiển thị thứ, ngày dương lịch, lịch âm Việt Nam, năm Can Chi, pin và số bước. Số bước và tiến độ mục tiêu lấy từ Wear OS. Khi bật AOD, mặt đồng hồ giữ kim giờ/phút và hai lịch với độ sáng thấp hơn. Lịch âm chạy offline trên đồng hồ.

- `watchface` (`vn.watchface.vietnamese`) là APK tài nguyên Watch Face Format v1.
- `lunar-provider` (`vn.watchface.lunar`) là APK cung cấp complication `LONG_TEXT`. Engine lịch âm viết bằng Java 17.

Mục tiêu tương thích là Wear OS 4 / API 33 trở lên. Galaxy Watch 4/5/FE cần kiểm tra phiên bản Wear OS thực tế. Các mẫu Galaxy Watch chạy Tizen nằm ngoài phạm vi hai APK này. Project dùng `compileSdk 36` và `targetSdk 35`, phù hợp ngưỡng target API được Google Play công bố cho Wear OS tại thời điểm triển khai. Cài APK debug bằng ADB và phát hành lên Play là hai quy trình riêng. [Chính sách target API của Google Play](https://support.google.com/googleplay/android-developer/answer/11926878).

## Build bằng VS Code và CLI

Cài JDK 17 và Android SDK Command-line Tools. Các lệnh môi trường dưới đây chỉ áp dụng cho cửa sổ terminal hiện tại. Sửa đường dẫn nếu máy cài công cụ ở vị trí khác. [Android Command-line Tools](https://developer.android.com/studio#command-tools).

PowerShell trên Windows:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17.0.19'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
java -version
javac -version
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"
sdkmanager --list_installed
adb version
.\gradlew.bat clean assembleDebug :lunar-provider:testDebugUnitTest
```

Trên Linux dùng đường dẫn tương ứng:

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"
chmod +x gradlew
./gradlew clean assembleDebug :lunar-provider:testDebugUnitTest
```

Gradle Wrapper đầy đủ đã có trong project. Lần build đầu cần mạng để tải Gradle và dependency chưa có trong cache. Hai APK debug nằm tại:

- `lunar-provider/build/outputs/apk/debug/lunar-provider-debug.apk`
- `watchface/build/outputs/apk/debug/watchface-debug.apk`

Nếu Gradle báo thiếu SDK, kiểm tra `ANDROID_HOME` trỏ vào thư mục có `platforms/android-36/android.jar`. Cảnh báo về phiên bản XML metadata SDK có thể xuất hiện khi các công cụ đọc SDK khác phiên bản. Nếu lệnh vẫn chạy thành công, có thể tiếp tục build.

## Cài và chọn mặt đồng hồ

Bật Developer Options và Wireless debugging trên đồng hồ. Máy tính và đồng hồ dùng cùng mạng. Dùng cổng trong màn hình ghép đôi cho `adb pair` và cổng trong màn hình Wireless debugging cho `adb connect`. [Hướng dẫn ADB](https://developer.android.com/tools/adb).

```bash
adb pair WATCH_IP:PAIRING_PORT
adb connect WATCH_IP:DEBUG_PORT
adb devices -l
adb install -r lunar-provider/build/outputs/apk/debug/lunar-provider-debug.apk
adb install -r watchface/build/outputs/apk/debug/watchface-debug.apk
```

Nếu ADB liệt kê nhiều thiết bị, thêm `-s WATCH_IP:DEBUG_PORT` sau `adb` ở từng lệnh install. Nhấn giữ mặt đồng hồ, chọn thêm mặt **Lịch âm Việt Nam**. APK provider nên được cài trước để Wear OS thử chọn nguồn mặc định. Nếu ô **ÂM LỊCH** hiện dấu gạch ngang, vào **Tùy chỉnh** mặt đồng hồ và chọn nguồn **Lịch âm Việt Nam** cho ô đó. Tắt Wireless debugging khi hoàn tất.

## Múi giờ và cập nhật lịch âm

Kim đồng hồ và lịch dương theo múi giờ hệ thống, tên thứ theo ngôn ngữ hệ thống. Ngày hiện tại cho lịch âm lấy ở `Asia/Ho_Chi_Minh`. Khi đi nước ngoài, hai lịch có thể sang ngày mới ở các thời điểm khác nhau.

Provider gửi sẵn timeline cho hôm nay và ba ngày tiếp theo. Mỗi mục bắt đầu vào 00:00 giờ Việt Nam. Provider yêu cầu làm mới sau khi khởi động, chỉnh giờ hoặc đổi múi giờ, và đặt chu kỳ dự phòng một giờ khi slot đang hoạt động. Wear OS quyết định khi nào xử lý yêu cầu, đặc biệt trong AOD. Nếu timeline hết hạn trước khi được làm mới, dữ liệu dự phòng chỉ có hiệu lực trong ngày đã tính. Không dùng exact alarm, polling theo giây hoặc foreground service. [API complication của Wear OS](https://developer.android.com/training/wearables/complications/exposing-data).

## Kiểm chứng lịch âm

Engine nhận `LocalDate` và trả `LunarDate` bất biến. Phạm vi tính là 1900–2100 theo quy tắc UTC+7 hiện đại chiếu ngược, nên ngày lịch dân sự được dùng trước đây ở từng vùng có thể khác. Unit test kiểm tra tính liên tục trên toàn dải và các mốc Tết, tháng 29/30 ngày, tháng nhuận, ngày dương nhuận, thời điểm 00:00 tại Việt Nam và trường hợp Việt–Trung khác nhau.

Đối chiếu độc lập 2.461 đầu tháng từ 11/12/1901 đến 02/11/2100 với các ngày Sóc JPL DE440 và Trung khí IMCCE, làm tròn theo ngày UTC+7. Kết quả khớp 2.458 mốc ngày, số tháng và cờ nhuận. Ba mốc trong tháng 7/1967, 11/2077 và 10/2085 lệch một ngày do giới hạn của mô hình thiên văn gần nửa đêm. Mọi mốc trong các năm dương 1968–2076 của phép đối chiếu này đều khớp. Phép so sánh dùng dữ liệu thiên văn, không dùng bảng lịch âm trong APK. [Dữ liệu DE440, IMCCE và ΔT Skyfield tại bản d0cc621](https://github.com/Nhat-Nguyet/nhatnguyet-lunar-ziwei-bazi-numerology/tree/d0cc621e0bf71bb13b9f98db53da4da34c598711/docs/paper/data).

## Kiểm tra WFF v1

Tải mã nguồn validator của Google và build JAR với JDK 17. Trên Linux thay `gradlew.bat` bằng `./gradlew` trong thư mục `third_party/wff`.

```powershell
git clone https://github.com/google/watchface.git .gradle/watchface-upstream
git -C .gradle/watchface-upstream checkout 111c649240761936879f559d4b55effbcf631696
Push-Location .gradle/watchface-upstream/third_party/wff
try {
    .\gradlew.bat "-Dfile.encoding=UTF-8" :specification:validator:executable-jar
} finally {
    Pop-Location
}
java -jar .gradle/watchface-upstream/third_party/wff/specification/validator/build/libs/wff-validator.jar 1 watchface/src/main/res/raw/watchface.xml
```

Validator kiểm tra XML theo schema. Bản mặt kim đã cài và kiểm tra hiển thị ở chế độ thường trên Galaxy Watch SM-R940 (API 36, 480 × 480). Các hạng mục cần kiểm tra thêm trên thiết bị gồm màn hình nhỏ hơn, AOD, chuyển ngày và cập nhật sau reboot khi offline. [Cách xác thực và debug WFF](https://developer.android.com/training/wearables/wff/debug).

## Thư viện và nguồn thuật toán

- Gradle 8.14 và Android Gradle Plugin 8.13.1 dùng cho build. [Gradle](https://github.com/gradle/gradle/blob/master/LICENSE) · [Android Gradle Plugin](https://developer.android.com/build/releases/agp-8-13-0-release-notes).
- AndroidX Wear Watch Face Complications Data Source 1.2.1 (Apache 2.0) cung cấp giao diện provider. JUnit 4.13.2 (EPL 1.0) chỉ dùng khi test. [AndroidX](https://developer.android.com/jetpack/androidx/releases/wear-watchface) · [JUnit](https://github.com/junit-team/junit4/blob/r4.13.2/LICENSE-junit.txt).
- Engine hiện thực quy tắc lịch Việt do Hồ Ngọc Đức mô tả và công thức thiên văn trong các chương 25, 49 của *Astronomical Algorithms* (Jean Meeus, ấn bản 2). Đa thức ΔT dựa trên công thức công bố của Espenak và Meeus. Mã engine viết cho dự án từ các quy tắc và công thức này. [Quy tắc lịch Việt](https://xemamlich.uhm.vn/calrules_en.html) · [NASA về pha Mặt Trăng](https://eclipse.gsfc.nasa.gov/phase/phasecat.html) · [Đa thức ΔT](https://eclipse.gsfc.nasa.gov/SEcat5/deltatpoly.html).
