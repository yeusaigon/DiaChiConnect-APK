# Địa Chỉ Mới: Tra Cứu Sáp Nhập (`v1.1.0`)

Ứng dụng Android tra cứu và quy đổi 2 chiều địa chỉ hành chính Việt Nam sau sáp nhập (**34 Tỉnh/Thành mới**, **3.321 Xã/Phường/Đặc khu**, **11.036 đối chiếu cũ ↔ mới**, cập nhật văn bản đến `20/09/2026`), kèm định vị GPS đối chiếu ranh giới đa giác **100% Offline** với giao diện **Tối Giản Tương Phản (Converter Bento · Cobalt & Mint)**.

- **Tên hiển thị Google Play:** `Địa Chỉ Mới: Tra Cứu Sáp Nhập`
- **Tên ngắn trên điện thoại:** `Địa Chỉ Mới` (`New Address VN`)
- **Package ID:** `vn.connectopen.diachi`

---

## Tính năng chính (`v1.1.0`)

- **Quy đổi 2 chiều Cũ ↔ Mới (`Cũ ⇅ Mới`) & Dán địa chỉ thông minh:** Hỗ trợ tìm kiếm không dấu, viết tắt phổ biến (`P.`, `Q.`, `TP.HCM`, `HN`...), tách giữ nguyên số nhà/tên đường và cảnh báo các đơn vị chia tách (`một phần` / `phần còn lại` / `sáp nhập trước 7/2025`).
- **Định vị GPS Offline 100%:** Đối chiếu tọa độ hiện tại với `3.321` đa giác ranh giới phường/xã tích hợp sẵn ngay trên thiết bị, không gửi tọa độ lên máy chủ.
- **Duyệt cây 34 Tỉnh mới & 63 Tỉnh cũ:** Lọc tỉnh hợp nhất (`23`), giữ nguyên (`11`), thành phố (`9`), và tra ngược `Tỉnh cũ → Quận/Huyện cũ → Xã/Phường cũ → ĐV mới`.
- **Sổ nhớ Địa chỉ Đã ghim & Bento chép nhanh:** Lưu nhãn (`Nhà riêng`, `Cơ quan`, `Quê nhà`...) hiển thị song song tên **MỚI** và tên **CŨ** để chép nhanh 1 chạm hoặc mở Google Maps.
- **Chuẩn Google Play & Riêng tư:** 0 quảng cáo, 0 theo dõi; tách riêng biến thể `play` (**0 quyền Internet**) và `github` (tự kiểm tra cập nhật từ GitHub Releases), minh bạch tuyên bố miễn trừ cơ quan Nhà nước và nguồn dữ liệu mở.

---

## Nguồn dữ liệu mở & Ghi công

- **Danh mục 34 tỉnh, 3.321 xã/phường & đối chiếu xã cũ–mới:** Tổng hợp theo Nghị quyết `202/2025/QH15`, các Nghị quyết `NQ-UBTVQH15/16` và Nghị quyết `39/2026/QH16` từ dữ liệu mở [Địa Chỉ Việt (`chuongkt/vietnam-administrative-units`)](https://huggingface.co/datasets/chuongkt/vietnam-administrative-units) theo giấy phép **CC BY 4.0**.
- **Ranh giới địa lý (`GeoJSON`) & mã bưu chính:** [thanglequoc/vietnamese-provinces-database `v5.2.0`](https://github.com/thanglequoc/vietnamese-provinces-database) (**MIT License**).
- **Đối chiếu các đơn vị sáp nhập đợt trước `07/2025`:** [quangtam/vietnam-address-database](https://github.com/quangtam/vietnam-address-database) (**MIT License**).

> **Tuyên bố miễn trừ:** `Địa Chỉ Mới` là ứng dụng tiện ích cộng đồng độc lập, **không thuộc và không đại diện** cho bất kỳ cơ quan Chính phủ hay đơn vị hành chính nhà nước nào.
