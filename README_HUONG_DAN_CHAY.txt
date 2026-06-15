MSHOES_V2 - BẢN VIẾT LẠI CÓ KÍCH CỠ GIÀY VÀ TỒN KHO

Công nghệ: Java Servlet/JSP (javax.servlet), JSTL, JDBC SQL Server, Tomcat 9, NetBeans Ant Project.

1. TẠO DATABASE
- Mở SQL Server Management Studio.
- Chạy file database/MShoes_v2.sql.
- Database mới có tên MShoes_v2.
- Script đã có bảng product_stock để lưu size và tồn kho từng size.

2. KIỂM TRA KẾT NỐI
- Mở src/java/context/DBContext.java.
- Sửa userID và password theo tài khoản SQL Server máy bạn.
- Mặc định: localhost:1433, database MShoes_v2, user sa, password 1234.

3. MỞ PROJECT
- Trong NetBeans: File > Open Project > chọn thư mục MShoes_v2.
- Chọn Apache Tomcat 9. Không dùng Tomcat 10/11 vì project dùng javax.servlet.
- Thư viện JDBC và JSTL đã nằm trong thư mục lib của project.

4. RUN
- Clean and Build, sau đó Run.
- URL mặc định: http://localhost:8080/MShoes_v2/home
- Có thể deploy file dist/MShoes_v2.war nếu muốn chạy trực tiếp WAR.

5. TÀI KHOẢN DEMO
- Admin: admin / admin123
- Khách hàng: user / user123
- Mật khẩu lưu công khai trong cột account.password để dễ theo dõi dữ liệu demo.

6. CHỨC NĂNG TEST CHÍNH
- User: xem/tìm/lọc sản phẩm; xem chi tiết; chọn size; thêm giỏ; tăng/giảm/xóa giỏ theo từng size; đặt hàng; xem lịch sử đơn có size.
- Admin: thêm/sửa/ẩn-hiện sản phẩm; nhập size và tồn kho; xem đơn hàng có chi tiết size; thống kê doanh thu/sản phẩm bán chạy theo size.

7. LUỒNG NGHIỆP VỤ KÍCH CỠ VÀ TỒN KHO
- product lưu thông tin mẫu giày chung.
- product_stock lưu từng size và số lượng tồn của mẫu giày.
- Giỏ hàng lưu bằng Map<Integer, CartItem>, key là productStockId, không còn dùng productId.
- Khi thêm giỏ: hệ thống kiểm tra productStockId hợp lệ và size còn hàng.
- Khi tăng số lượng: không cho vượt quá tồn kho đang lưu trong CartItem.
- Khi checkout: OrderDAO dùng transaction để tạo orders, tạo order_detail, kiểm tra tồn kho lần cuối và trừ stock trong product_stock.
- Nếu tồn kho không đủ, transaction rollback và người dùng nhận thông báo lỗi ở trang giỏ hàng.

