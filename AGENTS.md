# AGENTS.md — Samsung Galaxy Watch: Lịch âm Việt Nam

## 1. Mục tiêu
Xây dựng mặt đồng hồ điện tử cho Samsung Galaxy Watch, hiển thị đồng thời giờ, lịch dương và lịch âm Việt Nam, hoạt động offline. Ưu tiên tương thích tối đa với các thế hệ Galaxy Watch chạy Wear OS. Người dùng phát triển bằng VS Code, không cần Android Studio.

## 2. Phạm vi và yêu cầu
### Bắt buộc (MVP)
- Hiển thị giờ/phút, hỗ trợ 12h/24h theo cấu hình hệ thống.
- Hiển thị thứ, ngày/tháng/năm dương lịch.
- Hiển thị ngày/tháng âm lịch Việt Nam, phân biệt tháng nhuận, năm Can Chi.
- Hiển thị phần trăm pin và hỗ trợ Always On Display (AOD).
- Cập nhật lịch âm khi sang ngày mới, sau reboot và khi thay đổi thời gian/múi giờ; xử lý trường hợp hệ điều hành trì hoãn cập nhật.
- Giao diện tròn, dễ đọc, không cắt chữ, phù hợp nhiều kích thước màn hình.
- Không cần backend, database, Internet hay kết nối điện thoại để tính lịch.
### Mở rộng sau MVP
- Đồng hồ kim, Can Chi ngày/tháng, tùy chỉnh màu, số bước, nhịp tim, thời tiết. Không làm tăng phạm vi MVP nếu chưa được yêu cầu.

## 3. Tương thích
- Galaxy Watch 4/4 Classic, 5/5 Pro, 6/6 Classic, 7, FE, 8/8 Classic, Ultra và các thế hệ Wear OS tương thích tiếp theo.
- Baseline: Wear OS 4, Android API 33, Watch Face Format (WFF) v1.
- Watch 4/5/FE cần kiểm tra phiên bản hệ điều hành thực tế. Không khẳng định tương thích khi chưa thử nghiệm.
- Galaxy Watch đời đầu, Active/Active2 và Watch 3 dùng Tizen: không hỗ trợ bằng cùng APK. Nếu cần hỗ trợ thực sự tất cả đời máy, phải đánh giá dự án Tizen riêng; ngoài phạm vi MVP.
- Kiểm tra yêu cầu WFF, target SDK và chính sách phân phối hiện hành trước khi chọn cấu hình cuối cùng. Cài ADB và phát hành Google Play là hai phạm vi khác nhau.

## 4. Stack kỹ thuật
| Thành phần | Định hướng |
|---|---|
| IDE | VS Code |
| JDK | 17 |
| Ngôn ngữ | Java 17 cho nghiệp vụ, XML cho WFF |
| Build | Gradle Wrapper + Kotlin DSL |
| Android SDK | Command-line Tools, Platform Tools, Build Tools |
| minSdk | 33 |
| compileSdk | 36 (baseline đề xuất) |
| targetSdk | Chọn sau khi kiểm tra tài liệu và yêu cầu phân phối |
| WFF | v1, ưu tiên tương thích ngược |
| Test | JUnit, WFF validator, ADB |

Chọn AGP/Gradle/AndroidX tương thích với JDK và SDK, pin phiên bản dependency; không dùng phiên bản động `+`. Không nâng WFF hoặc minSdk tùy tiện. Nếu Java không phù hợp với API complication đã chọn, ưu tiên adapter Kotlin nhỏ và giải thích quyết định, giữ engine lịch âm độc lập bằng Java.

## 5. Kiến trúc
Một repository, hai application module với applicationId khác nhau, hai APK:
- `watchface`: resource-only WFF, không nhúng mã Java/Kotlin thực thi. Hiển thị giờ, lịch dương, pin bằng nguồn dữ liệu WFF; lịch âm qua complication SHORT_TEXT hoặc LONG_TEXT phù hợp.
- `lunar-provider`: Wear OS Complication Data Source, gọi engine lịch âm, cung cấp text cho complication. Khai báo manifest, permission và metadata theo tài liệu chính thức. Ưu tiên cấu hình provider mặc định bằng component nếu WFF hỗ trợ; có hướng dẫn chọn thủ công nếu không tự gắn.

Luồng: ngày hiện tại theo chính sách múi giờ -> LunarCalendar -> LunarDate -> LunarComplicationService -> complication slot -> WFF.

```text
vietnamese-watch-face/
├── AGENTS.md
├── README.md
├── .gitignore
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/
├── gradlew
├── gradlew.bat
├── watchface/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── res/
│           ├── raw/watchface.xml
│           ├── xml/watch_face_info.xml
│           └── drawable/
└── lunar-provider/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   └── java/vn/watchface/lunar/
        │       ├── LunarCalendar.java
        │       ├── LunarDate.java
        │       ├── CanChiUtils.java
        │       └── LunarComplicationService.java
        └── test/java/vn/watchface/lunar/
```
Tên package và cấu trúc là đề xuất, điều chỉnh khi cần. Không commit local.properties, signing key hoặc APK build trung gian.

## 6. Quy tắc lịch âm
- Không thay thế lịch âm Việt Nam bằng lịch Trung Quốc/CHINESE calendar vì có thể khác ngày/tháng.
- Engine thuần Java, deterministic, không phụ thuộc Android API hoặc mạng; input LocalDate, output immutable LunarDate(day, month, year, leapMonth).
- Tính lịch Việt Nam theo UTC+7; mặc định lấy ngày hiện tại tại Asia/Ho_Chi_Minh cho lịch âm, lịch dương và giờ theo hệ thống. Khi ra nước ngoài, hai lịch có thể đổi ngày ở thời điểm khác nhau; ghi rõ chính sách trong README.
- Dùng thuật toán có nguồn và giấy phép phù hợp, ghi attribution; không copy mã không rõ license. Công bố khoảng năm đã kiểm chứng, đề xuất kiểm thử 1900–2100 nếu thuật toán hỗ trợ.
- Kiểm thử Tết, tháng 29/30 ngày, tháng nhuận, ngày cuối năm âm, năm dương nhuận, biên 00:00 UTC+7 và trường hợp lịch Việt/Trung khác nhau. Đối chiếu bộ dữ liệu tham chiếu độc lập. Ví dụ 17/02/2026 = 01/01 Bính Ngọ; 10/02/2024 = 01/01 Giáp Thìn.
- Không ghi cứng lịch âm hoặc dùng polling mỗi giây. Nghiên cứu cơ chế cập nhật complication theo ngày, timeline/validity và request update được API hỗ trợ; không cam kết cập nhật chính xác từng giây lúc nửa đêm nếu OS không đảm bảo. Không yêu cầu exact alarm hay chạy foreground service liên tục nếu không cần thiết.

## 7. UI/UX mặc định
Phong cách Digital Minimal, nền đen AMOLED, chữ trắng, lịch âm vàng nhạt. Bố cục tham khảo (dữ liệu minh họa):

```text
          THỨ BA
        17/02/2026

          19:06
      ─────────────
          ÂM LỊCH
           01/01
         Bính Ngọ
           85%
```
- Canvas logic vuông (ví dụ 450x450) và safe area tròn, kiểm tra scaling thực tế.
- AOD giảm độ sáng và chi tiết; không dùng hiệu ứng liên tục hoặc giây nếu không cần.
- Font hỗ trợ đầy đủ dấu tiếng Việt; nếu dùng font bên ngoài cần license phù hợp.
- Khi provider chưa có dữ liệu, hiển thị placeholder hoặc hướng dẫn cấu hình, không hiển thị ngày âm giả.
- Giao diện là mặc định đề xuất, chưa phải thiết kế đã được người dùng duyệt.

## 8. Môi trường VS Code (Windows; hỗ trợ Linux nếu có)
Cài JDK 17 và Android SDK Command-line Tools tại https://developer.android.com/studio#command-tools. Ví dụ thư mục Windows: `C:\Android\Sdk\cmdline-tools\latest\bin`.

Thiết lập JAVA_HOME, ANDROID_HOME và PATH chứa `%ANDROID_HOME%\cmdline-tools\latest\bin`, `%ANDROID_HOME%\platform-tools`. Linux dùng đường dẫn và cú pháp shell tương ứng.

```powershell
java -version
javac -version
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"
sdkmanager --list_installed
adb version
```

Agent phải cung cấp Gradle Wrapper đầy đủ (bao gồm wrapper JAR hợp lệ, không phải file giả); nếu cần bootstrap, ghi lệnh tạo wrapper bằng Gradle đã cài. Các lệnh dự kiến:

```powershell
.\gradlew.bat clean assembleDebug
.\gradlew.bat :lunar-provider:testDebugUnitTest
```

Linux: `./gradlew` thay cho `.\gradlew.bat`. Chạy validator WFF tương thích theo tài liệu chính thức. Không yêu cầu Android Studio hoặc emulator bắt buộc.

## 9. Cài lên đồng hồ
Bật Developer Options và Wireless debugging theo hướng dẫn cho model/OS. Máy tính và đồng hồ cùng mạng; dùng đúng IP, pairing port và debug port hiển thị trên đồng hồ.

```bash
adb pair WATCH_IP:PAIRING_PORT
adb connect WATCH_IP:DEBUG_PORT
adb devices
adb install -r lunar-provider/build/outputs/apk/debug/lunar-provider-debug.apk
adb install -r watchface/build/outputs/apk/debug/watchface-debug.apk
```

Kiểm tra đường dẫn APK thực tế sau build. Chọn mặt đồng hồ vừa cài, chọn Lunar Provider trong slot lịch âm nếu cần, kiểm tra dữ liệu. Tắt wireless debugging sau khi hoàn tất. Không thay đổi dữ liệu hoặc ứng dụng khác trên đồng hồ.

## 10. Kế hoạch thực hiện cho AI agent
1. Kiểm tra repo, môi trường và tài liệu chính thức; chốt ma trận phiên bản và xác minh WFF v1 hỗ trợ complication cần dùng.
2. Khởi tạo project Gradle multi-module, build skeleton hai APK.
3. Xây engine lịch âm và bộ unit test trước khi tích hợp Android.
4. Triển khai Complication Data Source, cập nhật dữ liệu và fallback.
5. Viết WFF, complication slot, preview resource, AOD và cấu hình manifest đúng schema.
6. Build, chạy unit test, validator, kiểm tra APK, sửa toàn bộ lỗi trong khả năng môi trường.
7. Viết README tiếng Việt: cài SDK, build Windows/Linux, ADB, cấu hình provider, troubleshooting.
8. Kiểm thử thiết bị/emulator nếu có; ghi rõ model, API, kích thước màn hình và kết quả. Không tuyên bố đã kiểm thử nếu chưa có thiết bị.

## 11. Tiêu chí hoàn thành
- Source code đầy đủ, không chỉ pseudocode, không để TODO ở chức năng MVP.
- Build hai APK thành công bằng CLI, unit test pass và WFF validator pass.
- Cài được trên Wear OS baseline và kiểm tra thêm phiên bản mới nếu có thiết bị.
- Lịch âm đúng dữ liệu tham chiếu, tháng nhuận rõ ràng, chuyển ngày đúng chính sách.
- Giao diện không tràn chữ, AOD đọc được, chạy offline sau reboot.
- README có lệnh tái lập, danh sách dependencies/license, hạn chế và các kiểm thử chưa thực hiện.

## 12. Nguyên tắc làm việc
- Tự triển khai từng bước, ưu tiên giải pháp ổn định, dễ bảo trì; không vá lỗi tạm thời hoặc mở rộng scope tùy ý.
- Kiểm tra source hiện hữu trước khi sửa. Không xóa file hoặc thay đổi môi trường ngoài phạm vi dự án nếu chưa được phép.
- Không bịa API, schema XML, phiên bản dependency, kết quả build hoặc test. Khi thiếu SDK/thiết bị, ghi chính xác blocker và lệnh người dùng cần chạy.
- Tài liệu kỹ thuật và báo cáo bằng tiếng Việt, identifier trong code bằng tiếng Anh.

## 13. Tài liệu chính thức cần đối chiếu
- WFF: https://developer.android.com/training/wearables/wff
- Complications: https://developer.android.com/training/wearables/complications
- Android CLI: https://developer.android.com/tools
- ADB: https://developer.android.com/tools/adb
- Samsung Developer: https://developer.samsung.com/watch-face-studio

Trạng thái: tài liệu yêu cầu và định hướng triển khai, chưa có source code thực thi hay kết quả build/test. Các lựa chọn phiên bản, giao diện và chính sách cập nhật cần được agent xác minh trước khi triển khai.
