# Atlas · Sơ đồ gian hàng

Atlas vẽ mặt bằng một tầng trung tâm thương mại bằng Java trên Android. Chạm một gian để xem tên và trạng thái, đánh dấu yêu thích, thêm vào lộ trình rồi chạm một điểm ghé để quay lại đúng vị trí. Toàn bộ dữ liệu là giả lập và có sẵn khi mở ứng dụng.

**[Xem video 1 phút 50 giây trên máy ảo có phụ đề tiếng Việt](docs/atlas-demo.mp4)** · [Tệp phụ đề (.srt)](docs/atlas-demo.vi.srt) · [Mã nguồn trên GitHub](https://github.com/t4lf4n/24120503-Interactive-Spatial-Map)

## Chạy ứng dụng

Môi trường đã dùng trên Windows gồm OpenJDK 25.0.3 (JBR của Android Studio), Gradle Wrapper 9.6.0, Android Gradle Plugin 9.4.1, SDK Platform 37.0 và Build Tools 36.0.0. Thiết bị thử là AVD Medium Phone, Android 17 / API 37, màn hình 1080 × 2400. Ứng dụng khai báo hỗ trợ từ Android 7.0 (API 24).

1. Clone repo và mở thư mục gốc trong Android Studio. Trong SDK Manager, cài Android SDK Platform 37.0, Build Tools 36.0.0 và Platform-Tools. Lần build đầu cần kết nối mạng để tải Gradle và thư viện.
2. Trong Device Manager, tạo và khởi động máy ảo hoặc kết nối điện thoại đã bật USB debugging. Chọn thiết bị ở thanh công cụ, chọn cấu hình `app` và bấm **Run**.
3. Để chạy bằng PowerShell, đặt `JAVA_HOME` và `ANDROID_HOME` theo thư mục đã cài. Ví dụ với đường dẫn mặc định trên Windows:

```powershell
git clone https://github.com/t4lf4n/24120503-Interactive-Spatial-Map.git
cd 24120503-Interactive-Spatial-Map
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat assembleDebug installDebug
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n vn.mall.atlas/.MainActivity
```

APK debug nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Trên Linux/macOS dùng `./gradlew` và cấu hình đường dẫn JDK/SDK tương ứng.

## Thử trong hai phút

1. Bấm **Chú thích** để mở hoặc thu gọn bảng ký hiệu. Chọn **A03**, bấm **☆** để lưu yêu thích. Bật **Chỉ hiện ★** để xem gian đã lưu, bấm **Xóa** rồi **Thêm điểm** để thêm A03 vào lộ trình. Viền lam chỉ gian đang xem, chấm lam chỉ điểm ghé, sao tím chỉ gian yêu thích.
2. Kéo sơ đồ và pinch quanh **C07**. Trên Android Emulator cho Windows, giữ **Ctrl**, di chuột tới tâm mong muốn, sau đó giữ chuột trái và kéo để thay đổi khoảng cách hai ngón. Chạm sát mép trong C07, chạm lại để bỏ chọn, chọn lại và thêm điểm.
3. Chạm dòng tóm tắt dưới sơ đồ hoặc vuốt dòng này lên để mở Bottom Sheet. Chạm **A03** trong danh sách để định vị. Danh sách cuộn khi vượt chiều cao của sheet.
4. Nhập `A0` rồi nhấn phím tìm trên bàn phím. Có 9 gian khớp và 1/2 điểm ghé hiển thị. Bấm **Toàn tầng** để xem góc mặc định. A03 vẫn được chọn. Nhập `ZZZ` để xem thông báo rỗng rồi bấm **Xóa** để thấy cả hai điểm ghé.
5. Khi sheet đang mở và có hai điểm ghé, định vị C07 rồi xoay ngang. Bốn khu A–B–C–D nằm trên một hàng, C07 vẫn có viền chọn. Chạm C08 bên cạnh, cuộn danh sách ở phần dưới bên phải rồi chạm dòng C07 để định vị lại. Xoay về dọc, bấm **Gỡ** trên dòng C07 và kiểm tra A03 vẫn có chấm điểm ghé.

## Dữ liệu và kiến trúc

Các lớp chính nằm trong [vn.mall.atlas](app/src/main/java/vn/mall/atlas).

| Lớp | Trách nhiệm |
| --- | --- |
| `Mall`, `Mall.Shop` | Tạo bốn khu 5 cột × 9 hàng. Mỗi gian có ID ổn định, tên, khu, trạng thái và tọa độ nội bộ trong khu. `Mall.Layout` đặt khu theo lưới 2 × 2 khi dọc (664 × 856 đơn vị) và một hàng A–B–C–D khi ngang (1332 × 426 đơn vị). |
| `Viewport` | Giữ tỷ lệ, độ dịch, giới hạn pan và phép biến đổi theo tâm pinch. Tính lại tỷ lệ vừa khung khi kích thước View thay đổi. |
| `VisitModel` | AndroidX ViewModel giữ dữ liệu, gian đang xem, từ khóa, trạng thái mở sheet và lộ trình. `LinkedHashSet` duy trì thứ tự thêm và tính duy nhất của ID. |
| `MallMapView` | Một Custom View vẽ nền khu, nhãn, 180 gian cùng các dấu trạng thái, tiếp nhận chuỗi sự kiện chạm. |
| `MainActivity` | Hiển thị tìm kiếm, chú thích, Bottom Sheet và kết nối các thao tác giao diện với ViewModel. Khi xoay, Activity mới lấy lại cùng ViewModel. |

Các mã A01–A45, B01–B45, C01–C45 và D01–D45 lần lượt thuộc Thời trang, Ẩm thực, Công nghệ và Gia dụng. Số thứ tự chia hết cho 8 là gian tạm đóng, các số còn lại chia hết cho 5 là gian sắp mở, các gian khác đang mở. Lối đi nằm giữa các hình chữ nhật.

## Tọa độ và hit-testing

Với điểm bản đồ `(x, y)`, điểm trên View là `(x × s + tx, y × s + ty)`. Tỷ lệ mặc định lấy giá trị nhỏ hơn giữa tỷ lệ vừa chiều rộng và vừa chiều cao. Mức zoom cho phép là 1–6 lần tỷ lệ mặc định.

Khi pinch, lấy tọa độ bản đồ dưới trung điểm cũ bằng phép nghịch đảo. Sau khi giới hạn tỷ lệ mới, tính `tx = focusX_mới − x × s_mới` và tương tự cho trục y. Cuối cùng giới hạn độ dịch để vẫn thấy mặt bằng khi kéo đến biên.

Khi tap, đổi ngược vị trí chạm thành `((px − tx) / s, (py − ty) / s)`. Phần vẽ, dò điểm chạm và định vị từ sheet đều dùng tọa độ của gian trong bố cục hiện tại. Dò các gian đang hiển thị theo quy ước `trái ≤ x < phải`, `trên ≤ y < dưới`. Chạm lối đi sẽ bỏ chọn. Vượt ngưỡng kéo của hệ thống hoặc đặt ngón thứ hai sẽ loại thao tác đó khỏi xử lý tap.

## Trạng thái và hiệu năng

- Canvas và Bottom Sheet đọc cùng một ViewModel. Chọn lại trên Canvas bỏ viền chọn. Nút **Gỡ** chỉ cập nhật ID tương ứng trong lộ trình.
- Yêu thích và lộ trình dùng hai tập ID riêng. Nút **☆ / ★** đổi trạng thái yêu thích của gian đang xem. `SharedPreferences` lưu các ID yêu thích trên máy để lần mở sau vẫn xem được. Khi vừa lọc yêu thích vừa nhập mã, một gian phải thỏa cả hai điều kiện. Bỏ sao dưới bộ lọc này sẽ ẩn gian và bỏ viền chọn, đồng thời giữ điểm ghé đã thêm.
- Tìm theo tiền tố mã, bỏ qua hoa thường và khoảng trắng đầu cuối. Ẩn các gian và dòng không khớp, đồng thời bỏ chọn gian vừa bị ẩn. Đếm điểm ghé phù hợp trên tổng số. Nút **Toàn tầng** chỉ nội suy tâm và tỷ lệ.
- Dữ liệu hình học, mã gian, Paint và Typeface được tạo trước. Vòng vẽ dùng các tọa độ có sẵn trên một Canvas. Chỉ yêu cầu vẽ lại khi có thay đổi hoặc trong hoạt ảnh reset.
- Khi xoay, ứng dụng tính góc nhìn cho kích thước mới và khôi phục lựa chọn, từ khóa, độ mở sheet và thứ tự điểm ghé. Lộ trình có phạm vi phiên làm việc.

## Kiểm thử

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

| Phép kiểm tra | Kết quả trên phiên bản bàn giao |
| --- | --- |
| [5 unit test](app/src/test/java/vn/mall/atlas/FloorTest.java) | Đạt. Kiểm tra 180 ID, 45 gian/khu, ba trạng thái, vị trí trong khu và biên của cả 180 gian khi xếp ngang, biên trong/ngoài A03, tâm pinch, giới hạn camera và thứ tự lộ trình khi lọc. |
| [2 kiểm thử trên máy ảo](app/src/androidTest/java/vn/mall/atlas/VisitFlowTest.java) | Đạt. Phát chuỗi chạm một và hai ngón, kiểm tra chọn sát mép C07, lọc A0/ZZZ, reset, xoay dọc/ngang, chạm C08 khi sheet đang mở, cuộn để định vị lại C07 và gỡ một điểm ghé. Bài thử tính năng yêu thích thực hiện mở lại ứng dụng, kết hợp hai điều kiện lọc, reset, tạo lại Activity rồi bỏ sao và đối chiếu lộ trình. |
| Bản bàn giao ban đầu, clone từ GitHub | Build APK bằng wrapper, chạy lại kiểm thử và mở MainActivity trên Medium Phone API 37. |
| Danh sách dài | Thêm A01–A12, cuộn Bottom Sheet từ dòng A01 tới A12. |
| Lưu yêu thích trên máy | Đánh sao A03, xác nhận nút đổi sang ★, dừng tiến trình ứng dụng rồi mở lại. Khi chọn A03, nút vẫn hiện ★ và cho bỏ yêu thích. |
| Pan khi hiện 180 gian | Tám lần kéo trên AVD dùng bộ dựng hình phần mềm, không ghi video trong lúc đo. Android gfxinfo ghi 169 khung, trung vị 8 ms, phân vị 90 là 17 ms và 8 khung trễ (4,73%). |

## Nhật ký sử dụng AI

**AI Agent đã sử dụng:** OpenAI Codex cho các mốc dưới đây.

| Mốc và nhiệm vụ giao cho Codex | Phần mã hoặc tài liệu Codex sinh, chỉnh sửa | Lỗi hoặc giới hạn của kết quả | Cách sinh viên kiểm tra, điều chỉnh |
| --- | --- | --- | --- |
| Lập kế hoạch và khởi tạo dự án Android | Đối chiếu `plans.md` với PDF. Tạo Gradle Wrapper, cấu hình SDK, manifest, Activity và hướng dẫn chạy. | Lần chạy đầu phải chọn đúng tên AVD trên máy. Môi trường đã thử là Windows và Android API 37. | So số lượng 180 gian với mục 6. Build bằng wrapper, chọn thiết bị và mở ứng dụng theo hướng dẫn. |
| Vẽ mặt bằng, phân khu và trạng thái | `Mall` tạo dữ liệu bốn khu. `MallMapView` vẽ gian, mã và ký hiệu trên Canvas. | Mã nhỏ ở góc nhìn toàn tầng. Mặt bằng 2 × 2 ban đầu thu quá nhỏ khi xoay ngang. | Ở góc mặc định, tìm đủ nhãn A–D, xem chú thích và phóng to để đọc mã. Phản hồi về chiều ngang dẫn đến lần sửa bên dưới. |
| Xử lý pan, pinch và chọn sát biên | `Viewport` tính tỷ lệ, độ dịch và giới hạn. `MallMapView` xử lý sự kiện ngón tay và đổi tọa độ. | Tâm pinch chịu giới hạn khi camera tới biên. Chạm nhầm lối đi có thể làm mất lựa chọn. | Phóng quanh C07, chạm ngay trong rồi ngay ngoài mép phải, đối chiếu mã ở sheet. Kéo tới bốn biên rồi thử lại. |
| Quản lý lộ trình và Bottom Sheet | `VisitModel` giữ ID. `MainActivity` thêm, gỡ, định vị và cuộn. `MallMapView` vẽ viền chọn và dấu điểm ghé. | Lộ trình tham quan chỉ khả dụng trong phiên mở app hiện tại. Khi danh sách dài cần cuộn để thấy các mục cuối. | Thêm A03 và C07, chạm lại A03, gỡ C07 và so dấu trên Canvas với số điểm trong sheet. |
| Tìm theo mã và khôi phục góc nhìn | `VisitModel.search`, ô tìm trong `MainActivity` và `MallMapView.resetView`. | Gian đang xem sẽ mất viền chọn nếu bị bộ lọc ẩn. | Tìm `A0` với hai điểm ghé, bấm **Toàn tầng**, kiểm tra còn 1/2 điểm phù hợp. Thử `ZZZ` rồi xóa. |
| Kiểm thử và bàn giao ban đầu | `FloorTest`, `VisitFlowTest`, README và video quay trên máy ảo. | Kiểm thử tự động xác nhận dữ liệu khi xoay nhưng ban đầu chưa phát hiện vùng chạm quá nhỏ. Chưa có kết quả từ điện thoại thật. | Chạy hai lệnh ở mục Kiểm thử rồi làm lại chuỗi thao tác trong video trên thiết bị dùng để chấm. Khi xoay ngang, sinh viên nhận thấy vùng chọn gian quá nhỏ, sinh viên ghi nhận vấn đề này cho lần sửa đổi tới. |
| Sửa bố cục ngang và thêm phụ đề theo phản hồi | `Mall.Layout`, `Viewport`, `MallMapView`, Bottom Sheet và bài test xoay màn hình. Cập nhật MP4 và phụ đề tiếng Việt. | Ở chiều ngang, sheet có vùng cuộn riêng cho các điểm ghé. | Mở sheet khi đang chọn C07 và có hai điểm ghé. Xoay ngang, chạm C08 bên cạnh, cuộn và định vị lại C07. |
| Đối chiếu đề, bổ sung yêu thích và sửa nhật ký | `VisitModel` quản lý danh sách sao và điều kiện lọc. `MainActivity` lưu sao trên máy, hiển thị chú thích thu gọn. `MallMapView` vẽ sao. Cập nhật kiểm thử thiết bị, README và video. | Bản trước có lộ trình theo phương án của đề tài 3, mục 1 nhưng chưa có thao tác đánh sao. Nhật ký cũ gộp kiểm thử của Agent và cách sinh viên kiểm tra vào cùng một cột. | Đánh sao C07 rồi mở lại ứng dụng. Thêm C07 vào lộ trình, bật **Chỉ hiện ★**, tìm `C07`, bỏ sao rồi xóa lọc. Kiểm tra C07 vẫn là điểm ghé. |
