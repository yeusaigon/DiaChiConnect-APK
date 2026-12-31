# Địa Chỉ Mới: Tra Cứu Sáp Nhập (`v1.2.0`)

Ứng dụng Android tra cứu và quy đổi 2 chiều địa chỉ hành chính Việt Nam sau sáp nhập (**34 Tỉnh/Thành mới**, **3.321 Xã/Phường/Đặc khu**, **11.036 đối chiếu cũ ↔ mới**, cập nhật văn bản đến `20/09/2026`), kèm định vị GPS đối chiếu ranh giới đa giác **100% Offline** với giao diện **Sắc Xanh Công Dân Trẻ** (*Aqua Cyan & Vermilion Orange* + tùy chọn *Material You*, tối/sáng OLED).

- **Tên hiển thị Google Play:** `Địa Chỉ Mới: Tra Cứu Sáp Nhập`
- **Tên ngắn trên điện thoại:** `Địa Chỉ Mới` (`New Address VN`)
- **Package ID:** `vn.connectopen.diachi`
- **Phiên bản:** `v1.2.0` (`versionCode = 4`)

---

## Tính năng chính (`v1.2.0`)

- **3 chế độ quy đổi (`1 Địa chỉ` · `Hàng loạt` · `Xã tách`):** Hỗ trợ tìm kiếm không dấu, viết tắt phổ biến (`P.`, `Q.`, `TP.HCM`, `HN`...), quy đổi hàng loạt nhiều dòng cùng lúc và duyệt riêng danh sách đơn vị hành chính chia tách (`một phần` / `phần còn lại` / `sáp nhập trước 7/2025`).
- **Sao chép theo ngữ cảnh 1 chạm & Nhận chia sẻ hệ thống:** Tự định dạng theo mẫu `Form VNeID`, `Gửi Ship` (kèm so sánh cũ/mới + mã bưu chính), `Sao chép địa chỉ mới`, và nhận văn bản địa chỉ trực tiếp từ Google Maps, Zalo, Chrome qua Android Share Sheet (`ACTION_SEND`).
- **Thẻ QR Địa chỉ Mới Offline & Chia sẻ ảnh PNG:** Tạo mã QR UTF-8 tức thì bằng ZXing trên thiết bị, kèm nút xuất thẻ ảnh PNG chia sẻ nhanh qua Zalo/Facebook qua `FileProvider`.
- **34 Tỉnh/Thành với minh họa tự do (`CC0`) & Cẩm nang Giấy tờ:** Lọc tỉnh hợp nhất (`23`), giữ nguyên (`11`), tra ngược `63 Tỉnh cũ`, xem minh họa danh thắng đặc trưng cho toàn bộ 34 tỉnh mới, cùng mục `Giấy tờ` giải đáp quy định CCCD, sổ đỏ, mã số thuế và hợp đồng sau sáp nhập.
- **Sổ nhớ Đã ghim & Định vị GPS Offline 100%:** Lưu nhãn (`Nhà riêng`, `Cơ quan`, `Quê nhà`...) có thẻ QR nổi bật; quét GPS đối chiếu trực tiếp với `3.321` đa giác ranh giới ngay trên máy.
- **Đồng bộ Data OTA an toàn (`github` flavor) & Chuẩn Google Play (`play` flavor):**
  - Biến thể `play`: **0 quyền Internet**, 0 quảng cáo, 0 theo dõi.
  - Biến thể `github`: kiểm tra `data/data_manifest.json` và tải cập nhật SQLite có kiểm định **SHA-256** + `PRAGMA quick_check` + hoán đổi nguyên tử, cùng nút **Báo sai sót dữ liệu** qua GitHub Issues.

---

## Nguồn dữ liệu đối chiếu, hình ảnh & Ghi công

- **Văn bản pháp quy & Cổng chính thức đối chiếu:**
  - Nghị quyết `202/2025/QH15`, các Nghị quyết `NQ-UBTVQH15/16` và Nghị quyết `39/2026/QH16` về sắp xếp đơn vị hành chính (hiệu lực đến `20/09/2026`).
  - Đối chiếu thực địa với Cổng thông tin Chính phủ (`chinhphu.vn`), Thư viện Pháp luật và dữ liệu Danh mục ĐVHC Việt Nam (Tổng cục Thống kê / Bộ Nội vụ).
- **Nguồn dữ liệu mở trên GitHub & HuggingFace:**
  - **Cây 34 tỉnh, 3.321 xã/phường & bảng đối chiếu cũ–mới:** [Địa Chỉ Việt (`chuongkt/vietnam-administrative-units`)](https://huggingface.co/datasets/chuongkt/vietnam-administrative-units) (**CC BY 4.0**).
  - **Ranh giới đa giác GeoJSON & Mã bưu chính:** [thanglequoc/vietnamese-provinces-database `v5.2.0`](https://github.com/thanglequoc/vietnamese-provinces-database) (**MIT License**).
  - **Đối chiếu các đơn vị sáp nhập đợt trước `07/2025`:** [quangtam/vietnam-address-database](https://github.com/quangtam/vietnam-address-database) (**MIT License**).
- **Hình ảnh danh thắng 34 Tỉnh/Thành:** Đồ họa vector nguyên bản dựng trực tiếp bằng Compose Canvas (`ProvinceArtwork.kt`) phát hành tự do theo giấy phép **CC0 1.0 Universal (Public Domain)**, không ràng buộc bản quyền.

> **Tuyên bố miễn trừ:** `Địa Chỉ Mới` là ứng dụng tiện ích cộng đồng độc lập, **không thuộc và không đại diện** cho bất kỳ cơ quan Chính phủ hay đơn vị hành chính nhà nước nào. Dữ liệu chỉ mang tính chất hỗ trợ tra cứu đối chiếu thuận tiện; trường hợp phát sinh thủ tục pháp lý quan trọng vui lòng đối chiếu lại với văn bản công bố chính thức của UBND tỉnh/thành phố hoặc VNeID.
