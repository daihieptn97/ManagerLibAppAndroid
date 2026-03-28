# Tài Liệu Phân Tích - Ứng Dụng Quản Lý Thư Viện Android

## 1. Giới Thiệu Dự Án

### 1.1 Tổng Quan
**Tên Ứng Dụng:** Ứng Dụng Quản Lý Thư Viện  
**Nền Tảng:** Android  
**Ngôn Ngữ Lập Trình:** Java  
**Cơ Sở Dữ Liệu:** SQLite  
**Mục Đích:** Giải pháp toàn diện cho việc quản lý sách, độc giả, và quy trình mượn-trả tại thư viện

### 1.2 Mục Tiêu Chính
- Cung cấp giao diện thân thiện cho độc giả tìm kiếm và mượn sách
- Hỗ trợ thủ thư quản lý danh mục sách và xác nhận giao dịch
- Cho phép quản trị viên kiểm soát toàn bộ hệ thống và phân quyền
- Tự động hóa quy trình mượn-trả và thống kê

---

## 2. Phân Tích Yêu Cầu Chức Năng

### 2.1 Bảng Chức Năng Chi Tiết

#### **A. Chức Năng Dành Cho Độc Giả (Reader)**

| Chức Năng | Mô Tả | Quyền Hạn | Ghi Chú |
|-----------|-------|----------|--------|
| **Đăng ký tài khoản** | Độc giả tạo tài khoản mới với email, mật khẩu, thông tin cá nhân | Public | Yêu cầu xác thực email |
| **Đăng nhập hệ thống** | Đăng nhập bằng email/mật khẩu | Public | Hỗ trợ "Nhớ mật khẩu" |
| **Tìm kiếm sách** | Tìm sách theo tên, tác giả, thể loại, ISBN | Reader | Hỗ trợ lọc và sắp xếp |
| **Xem chi tiết sách** | Xem thông tin đầy đủ sách: tóm tắt, tác giả, năm xuất bản, tình trạng | Reader | Hiển thị số lượng còn lại |
| **Gửi yêu cầu mượn** | Gửi yêu cầu mượn sách (tối đa 3 quyển/lần) | Reader | Chờ xác nhận từ thủ thư |
| **Xem lịch sử mượn** | Xem danh sách sách đang mượn và lịch sử mượn | Reader | Hiển thị hạn trả và phí quá hạn |
| **Quản lý tài khoản cá nhân** | Cập nhật thông tin cá nhân, đổi mật khẩu | Reader | Bảo mật thông tin |
| **Nhận thông báo** | Nhận thông báo về hạn trả, phê duyệt mượn | Reader | Sử dụng hệ thống notification |

#### **B. Chức Năng Dành Cho Thủ Thư (Librarian)**

| Chức Năng | Mô Tả | Quyền Hạn | Ghi Chú |
|-----------|-------|----------|--------|
| **Quản lý sách** | Thêm, sửa, xóa thông tin sách | Librarian | Nhập từng quyển hoặc hàng loạt |
| **Kiểm tra tồn kho** | Xem số lượng sách còn lại theo thể loại | Librarian | Cảnh báo khi hết sách |
| **Xác nhận mượn sách** | Phê duyệt/từ chối yêu cầu mượn từ độc giả | Librarian | Quét mã ISBN để xác nhận |
| **Xác nhận trả sách** | Ghi nhận việc độc giả trả sách | Librarian | Cập nhật tình trạng sách |
| **Quản lý độc giả** | Xem danh sách độc giả, vô hiệu hóa tài khoản | Librarian | Kiểm tra lịch sử mượn |
| **Quản lý phiếu mượn** | Xem tất cả phiếu mượn, phiếu quá hạn | Librarian | In báo cáo phiếu mượn |
| **Thống kê cơ bản** | Xem số lượng sách, số lượt mượn trong ngày | Librarian | Biểu đồ thống kê hàng tháng |
| **Quản lý giá phạt** | Cấu hình mức phạt quá hạn, mất sách | Librarian | Thiết lập chính sách phạt |

#### **C. Chức Năng Dành Cho Quản Trị Viên (Admin)**

| Chức Năng | Mô Tả | Quyền Hạn | Ghi Chú |
|-----------|-------|----------|--------|
| **Quản lý tài khoản** | Xem, khóa/mở tài khoản người dùng | Admin | Quản lý tất cả người dùng |
| **Phân quyền người dùng** | Gán vai trò (Admin, Librarian, Reader) cho người dùng | Admin | Kiểm soát quyền truy cập |
| **Xem báo cáo tổng hợp** | Báo cáo toàn diện: thống kê mượn, tài chính, sách | Admin | Xuất báo cáo PDF/Excel |
| **Cấu hình hệ thống** | Thiết lập giờ mở cửa, thời gian mượn, phí phạt | Admin | Lưu toàn bộ cấu hình |
| **Quản lý sao lưu dữ liệu** | Sao lưu/khôi phục dữ liệu hệ thống | Admin | Tự động sao lưu hàng ngày |
| **Xem log hoạt động** | Xem nhật ký tất cả hoạt động trong hệ thống | Admin | Theo dõi an niệm |

---

## 3. Thiết Kế Cơ Sở Dữ Liệu

### 3.1 Sơ Đồ Quan Hệ Thực Thể (ERD)

```
┌─────────────────┐      ┌──────────────────┐      ┌─────────────────┐
│     Users       │      │      Books       │      │ BorrowRecords   │
├─────────────────┤      ├──────────────────┤      ├─────────────────┤
│ user_id (PK)    │◄─────│ book_id (PK)     │◄─────│ record_id (PK)  │
│ email           │      │ isbn             │      │ user_id (FK)    │
│ password        │      │ title            │      │ book_id (FK)    │
│ full_name       │      │ author           │      │ borrow_date     │
│ role            │      │ year             │      │ due_date        │
│ status          │      │ category         │      │ return_date     │
│ created_at      │      │ quantity         │      │ status          │
│ updated_at      │      │ available        │      │ penalty_fee     │
│                 │      │ created_at       │      │ created_at      │
│                 │      │ updated_at       │      │ updated_at      │
└─────────────────┘      └──────────────────┘      └─────────────────┘
                                                              ▲
                                 ┌──────────────────────────┐ │
                                 │      Logs                 │ │
                                 ├──────────────────────────┤ │
                                 │ log_id (PK)              │ │
                                 │ user_id (FK)             │ │
                                 │ action                   │ │
                                 │ details                  │ │
                                 │ timestamp                │ │
                                 └──────────────────────────┘
```

### 3.2 Chi Tiết Các Bảng Dữ Liệu

#### **Bảng Users** (Thông tin người dùng)
```sql
CREATE TABLE Users (
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    full_name TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'reader', -- 'admin', 'librarian', 'reader'
    status TEXT NOT NULL DEFAULT 'active', -- 'active', 'inactive', 'blocked'
    phone TEXT,
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### **Bảng Books** (Thông tin sách)
```sql
CREATE TABLE Books (
    book_id INTEGER PRIMARY KEY AUTOINCREMENT,
    isbn TEXT UNIQUE NOT NULL,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    year INTEGER,
    category TEXT,
    description TEXT,
    quantity INTEGER DEFAULT 0, -- Tổng số quyển
    available INTEGER DEFAULT 0, -- Số quyển còn lại
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### **Bảng BorrowRecords** (Thông tin mượn-trả)
```sql
CREATE TABLE BorrowRecords (
    record_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    book_id INTEGER NOT NULL,
    borrow_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP NOT NULL,
    return_date TIMESTAMP,
    status TEXT NOT NULL DEFAULT 'pending', -- 'pending', 'approved', 'borrowed', 'returned', 'overdue', 'lost'
    penalty_fee REAL DEFAULT 0.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id),
    FOREIGN KEY (book_id) REFERENCES Books(book_id)
);
```

#### **Bảng Logs** (Lịch sử hoạt động)
```sql
CREATE TABLE Logs (
    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER,
    action TEXT NOT NULL,
    details TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id)
);
```

---

## 4. Tác Nhân (Actors) và Chức Năng Chính

### 4.1 Phân Tích Tác Nhân

| Tác Nhân | Vai Trò | Quyền Hạn | Mục Tiêu Chính |
|----------|---------|----------|-----------------|
| **Độc Giả (Reader)** | Người sử dụng cuối | Đăng ký, tìm sách, mượn, xem lịch sử | Tìm và mượn sách dễ dàng |
| **Thủ Thư (Librarian)** | Nhân viên thư viện | Quản lý sách, xác nhận mượn-trả | Giám sát thư viện, kiểm soát sách |
| **Quản Trị Viên (Admin)** | Người quản lý hệ thống | Toàn quyền, quản lý người dùng | Kiểm soát toàn bộ hệ thống |

### 4.2 Use Case Chính Cho Từng Tác Nhân

#### **Độc Giả**
- UC-1: Đăng ký tài khoản mới
- UC-2: Đăng nhập hệ thống
- UC-3: Tìm kiếm sách
- UC-4: Xem chi tiết sách
- UC-5: Gửi yêu cầu mượn
- UC-6: Xem lịch sử mượn
- UC-7: Cập nhật tài khoản cá nhân

#### **Thủ Thư**
- UC-8: Quản lý sách (CRUD)
- UC-9: Xác nhận yêu cầu mượn
- UC-10: Ghi nhận việc trả sách
- UC-11: Xem danh sách độc giả
- UC-12: Thống kê mượn-trả

#### **Quản Trị Viên**
- UC-13: Quản lý tài khoản người dùng
- UC-14: Phân quyền người dùng
- UC-15: Xem báo cáo tổng hợp
- UC-16: Quản lý cấu hình hệ thống
- UC-17: Xem log hoạt động

---

## 5. Các Màn Hình (Screens) Chi Tiết

### 5.1 Sơ Đồ Luồng Màn Hình

```
                        ┌─────────────────────┐
                        │   Splash Screen     │
                        │   (2 giây)          │
                        └──────────┬──────────┘
                                   │
                    ┌──────────────┴──────────────┐
                    ▼                             ▼
         ┌──────────────────┐        ┌──────────────────┐
         │  Login Screen    │        │  Register Screen │
         │                  │        │                  │
         │ - Email          │        │ - Email          │
         │ - Password       │        │ - Password       │
         │ - Login          │        │ - Full Name      │
         │ - Register Link  │        │ - Confirm Pass   │
         └────────┬─────────┘        │ - Register       │
                  │                  │ - Login Link     │
                  └────────┬─────────┘
                           │
        ┌──────────────────┴──────────────────┐
        │                                     │
        ▼                                     ▼
┌──────────────────────┐          ┌──────────────────────┐
│ Reader Main Screen   │          │ Librarian Dashboard  │
│                      │          │                      │
│ - Home               │          │ - Dashboard          │
│ - Search Books       │          │ - Manage Books       │
│ - My Borrows         │          │ - Approve Requests   │
│ - Account            │          │ - View Reports       │
│ - Settings           │          │ - Statistics         │
│ - Logout             │          │ - Settings           │
│                      │          │ - Logout             │
└──────────┬───────────┘          └──────────┬───────────┘
           │                                 │
    ┌──────┼──────┬──────────┬──────────┐    │
    │      │      │          │          │    │
    ▼      ▼      ▼          ▼          ▼    ▼
┌──────┐┌──────┐┌────────┐┌────────┐┌──────┐┌──────────┐
│Search││Books ││Borrow  ││History ││My     ││Manage
│Books ││List  ││Request ││        ││Acct   ││Books
└──────┘└──────┘└────────┘└────────┘└──────┘└──────────┘
```

### 5.2 Chi Tiết Các Màn Hình

#### **5.2.1 Màn Hình Khởi Động (Splash Screen)**
- **Mục đích:** Hiển thị logo ứng dụng, kiểm tra trạng thái đăng nhập
- **Thành phần:**
  - Logo thư viện
  - Tiêu đề ứng dụng
  - Progress bar
- **Thời gian hiển thị:** 2 giây
- **Chuyển tiếp:** Sang Login hoặc Main Screen (nếu đã đăng nhập)

#### **5.2.2 Màn Hình Đăng Nhập (Login Screen)**
- **Mục đích:** Xác thực người dùng
- **Thành phần:**
  - TextInput: Email
  - TextInput: Mật khẩu (mã hóa)
  - CheckBox: "Nhớ mật khẩu"
  - Button: Đăng nhập
  - Link: "Đăng ký tài khoản mới"
- **Xác thực:** Email hợp lệ, mật khẩu >= 6 ký tự
- **Hành động:** Xác thực với cơ sở dữ liệu, lưu token phiên

#### **5.2.3 Màn Hình Đăng Ký (Register Screen)**
- **Mục đích:** Tạo tài khoản mới
- **Thành phần:**
  - TextInput: Họ tên đầy đủ
  - TextInput: Email
  - TextInput: Số điện thoại
  - TextInput: Mật khẩu
  - TextInput: Xác nhận mật khẩu
  - Button: Đăng ký
  - Link: "Quay lại đăng nhập"
- **Xác thực:** Email unique, mật khẩu >= 8 ký tự, số điện thoại 10 chữ số
- **Hành động:** Tạo tài khoản mới, lưu vào cơ sở dữ liệu, tự động đăng nhập

#### **5.2.4 Màn Hình Chính - Độc Giả (Reader Dashboard)**
- **Mục đích:** Điểm trung tâm cho độc giả
- **Thành phần:**
  - SearchBar: Tìm kiếm sách
  - RecyclerView: Sách được đề xuất
  - Navigation Drawer/Bottom Navigation: Menu chính
    * Home
    * Search
    * My Borrows
    * Account
    * Logout

#### **5.2.5 Màn Hình Tìm Kiếm Sách (Search Books Screen)**
- **Mục đích:** Tìm sách theo nhiều tiêu chí
- **Thành phần:**
  - SearchBar: Nhập từ khóa
  - Filter Options:
    * Thể loại (Spinner)
    * Tác giả (AutoComplete)
    * Năm xuất bản (RangeSlider)
  - Button: Tìm kiếm
  - RecyclerView: Kết quả tìm kiếm (hiển thị tên, tác giả, thể loại, số lượng còn)
  - Chip: Sắp xếp (A-Z, Z-A, Mới nhất)

#### **5.2.6 Màn Hình Chi Tiết Sách (Book Detail Screen)**
- **Mục đích:** Hiển thị thông tin chi tiết sách
- **Thành phần:**
  - ImageView: Bìa sách (placeholder nếu chưa có)
  - TextViews:
    * Tiêu đề sách
    * Tác giả
    * ISBN
    * Năm xuất bản
    * Thể loại
    * Tóm tắt
    * Số lượng còn
  - RatingBar: Đánh giá từ độc giả
  - Button: "Gửi yêu cầu mượn" (nếu còn sách)
  - RecyclerView: Bình luận/Đánh giá từ độc giả khác

#### **5.2.7 Màn Hình Gửi Yêu Cầu Mượn (Borrow Request Screen)**
- **Mục đích:** Gửi yêu cầu mượn sách
- **Thành phần:**
  - TextView: Tên sách đã chọn
  - Spinner: Chọn thời gian mượn (7 ngày, 14 ngày, 30 ngày)
  - TextInput: Ghi chú (tùy chọn)
  - Button: "Gửi yêu cầu"
  - ProgressBar: Hiển thị khi gửi
  - Dialog: Xác nhận yêu cầu thành công

#### **5.2.8 Màn Hình Lịch Sử Mượn (Borrow History Screen)**
- **Mục đích:** Xem các sách đang mượn và lịch sử
- **Thành phần:**
  - Tab 1: "Đang mượn" (RecyclerView)
    * Tên sách
    * Ngày mượn
    * Hạn trả
    * Tình trạng (Sắp hết hạn, Quá hạn)
    * Button: "Gia hạn" (nếu có thể)
  - Tab 2: "Đã trả" (RecyclerView)
    * Lịch sử trả sách
  - Alert: Hiển thị phí quá hạn nếu có

#### **5.2.9 Màn Hình Tài Khoản Cá Nhân (Account Screen)**
- **Mục đích:** Quản lý thông tin cá nhân
- **Thành phần:**
  - Avatar: Ảnh đại diện
  - Thông tin hiển thị:
    * Họ tên
    * Email
    * Số điện thoại
    * Địa chỉ
    * Ngày tạo tài khoản
  - Buttons:
    * "Chỉnh sửa thông tin"
    * "Đổi mật khẩu"
    * "Cài đặt"
    * "Đăng xuất"

#### **5.2.10 Màn Hình Dashboard - Thủ Thư (Librarian Dashboard)**
- **Mục đích:** Tổng quan quản lý thư viện
- **Thành phần:**
  - Cards: Thống kê nhanh
    * Tổng sách
    * Sách đang mượn
    * Yêu cầu chưa xử lý
    * Sách quá hạn
  - RecyclerView: Yêu cầu mươn mới (chưa xử lý)
  - Navigation Menu:
    * Dashboard
    * Quản lý sách
    * Xác nhận mượn-trả
    * Quản lý độc giả
    * Thống kê
    * Cài đặt

#### **5.2.11 Màn Hình Quản Lý Sách (Manage Books Screen)**
- **Mục đích:** Thêm, sửa, xóa sách
- **Thành phần:**
  - SearchBar: Tìm sách cần chỉnh sửa
  - RecyclerView: Danh sách sách
    * Tên, Tác giả, Số lượng, Nút Sửa/Xóa
  - FloatingActionButton: Thêm sách mới
  - Dialog/Screen: Form quản lý sách
    * ISBN (QR code scan)
    * Tiêu đề
    * Tác giả
    * Năm xuất bản
    * Thể loại
    * Số lượng
    * Tóm tắt
    * Save/Cancel buttons

#### **5.2.12 Màn Hình Xác Nhận Mượn-Trả (Approve Borrow/Return Screen)**
- **Mục đích:** Xác nhận giao dịch mượn-trả
- **Thành phần:**
  - Tabs: "Mượn" | "Trả"
  - Tab Mượn:
    * RecyclerView: Yêu cầu mượn chưa xử lý
    * Mỗi item: Tên độc giả, Sách, Button: Phê duyệt/Từ chối
  - Tab Trả:
    * RecyclerView: Sách cần nhận trả
    * TextInput: Quét mã vạch/QR sách
    * Button: Xác nhận trả
  - Dialog: Hiển thị kết quả phê duyệt

#### **5.2.13 Màn Hình Thống Kê (Statistics Screen)**
- **Mục đích:** Báo cáo thống kê
- **Thành phần:**
  - DateRangePicker: Chọn khoảng thời gian
  - Tabs: "Mượn-Trả" | "Sách" | "Độc giả"
  - Tab Mượn-Trả:
    * BarChart: Số lượt mượn theo ngày/tháng
    * LineChart: Xu hướng mượn-trả
    * TextViews: Thống kê: Tổng lượt mượn, Quá hạn, Trung bình/người
  - Tab Sách:
    * Sách được mượn nhiều nhất
    * Sách hết lâu nhất
  - Tab Độc giả:
    * Độc giả mượn nhiều nhất
    * Độc giả có nợ phí cao nhất

#### **5.2.14 Màn Hình Admin - Quản Lý Người Dùng (User Management)**
- **Mục đích:** Quản lý tài khoản người dùng
- **Thành phần:**
  - SearchBar: Tìm người dùng
  - RecyclerView: Danh sách người dùng
    * Email, Vai trò, Trạng thái, Nút Chỉnh sửa/Khóa
  - Dialog: Chỉnh sửa người dùng
    * Email (không sửa được)
    * Vai trò (Spinner: Admin/Librarian/Reader)
    * Trạng thái (Active/Inactive/Blocked)
    * Save/Cancel buttons

#### **5.2.15 Màn Hình Quản Lý Cấu Hình (System Settings)**
- **Mục đích:** Cấu hình hệ thống
- **Thành phần:**
  - TextInputs:
    * Giờ mở cửa
    * Giờ đóng cửa
  - Spinners:
    * Thời gian mượn mặc định (ngày)
    * Phí quá hạn (đồng/ngày)
    * Giới hạn mượn tối đa (quyển)
  - Buttons:
    * "Lưu cấu hình"
    * "Đặt lại mặc định"

---

## 6. Hướng Dẫn Xây Dựng Ứng Dụng Chi Tiết

### 6.1 Yêu Cầu Hệ Thống
- **Android SDK:** API 21 (Android 5.0) trở lên
- **Java:** JDK 11 hoặc cao hơn
- **IDE:** Android Studio
- **Gradle:** 7.0+
- **SQLite:** Tích hợp sẵn trong Android

### 6.2 Cài Đặt Môi Trường

#### Bước 1: Tải và Cài Đặt Android Studio
- Truy cập https://developer.android.com/studio
- Tải bản cài đặt cho hệ điều hành của bạn
- Cài đặt và chạy Android Studio
- Chọn "Standard Setup"

#### Bước 2: Tạo Project Mới
- Mở Android Studio
- Click "New Project"
- Chọn "Empty Activity" template
- Đặt tên project: "LibraryManagement"
- Chọn Language: Java
- Đặt Minimum SDK: API 21
- Click "Finish"

#### Bước 3: Cấu Hình Dependencies
- Mở file `build.gradle` (Module: app)
- Thêm dependencies cần thiết:

```gradle
dependencies {
    // AndroidX
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Material Design
    implementation 'com.google.android.material:material:1.9.0'
    
    // SQLite
    implementation 'androidx.sqlite:sqlite:2.3.1'
    
    // Room (ORM cho SQLite)
    implementation 'androidx.room:room-runtime:2.5.2'
    annotationProcessor 'androidx.room:room-compiler:2.5.2'
    
    // LiveData
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.6.1'
    
    // RecyclerView
    implementation 'androidx.recyclerview:recyclerview:1.3.0'
    
    // Picasso (Xử lý hình ảnh)
    implementation 'com.squareup.picasso:picasso:2.8'
    
    // Retrofit (HTTP Client)
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    
    // SharedPreferences
    implementation 'androidx.preference:preference:1.2.0'
    
    // Testing
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
}
```

- Sync Now

### 6.3 Xây Dựng Cơ Sở Dữ Liệu

#### Bước 4: Tạo Entity Classes
- Tạo package `entity` trong `java/com/example/librarymanagement/`
- Tạo class `User.java`:

```java
package com.example.librarymanagement.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int userId;
    public String email;
    public String password;
    public String fullName;
    public String role; // admin, librarian, reader
    public String status; // active, inactive, blocked
    public String phone;
    public String address;
    public long createdAt;
    public long updatedAt;
    
    // Constructor, Getters, Setters...
}
```

- Tạy class `Book.java`:

```java
package com.example.librarymanagement.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class Book {
    @PrimaryKey(autoGenerate = true)
    public int bookId;
    public String isbn;
    public String title;
    public String author;
    public int year;
    public String category;
    public String description;
    public int quantity;
    public int available;
    public long createdAt;
    public long updatedAt;
    
    // Constructor, Getters, Setters...
}
```

- Tạo class `BorrowRecord.java`:

```java
package com.example.librarymanagement.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "borrow_records",
    foreignKeys = {
        @ForeignKey(entity = User.class, parentColumns = "userId", childColumns = "userId"),
        @ForeignKey(entity = Book.class, parentColumns = "bookId", childColumns = "bookId")
    })
public class BorrowRecord {
    @PrimaryKey(autoGenerate = true)
    public int recordId;
    public int userId;
    public int bookId;
    public long borrowDate;
    public long dueDate;
    public long returnDate;
    public String status; // pending, approved, borrowed, returned, overdue, lost
    public double penaltyFee;
    public long createdAt;
    public long updatedAt;
    
    // Constructor, Getters, Setters...
}
```

- Tạo class `Log.java`:

```java
package com.example.librarymanagement.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "logs",
    foreignKeys = {
        @ForeignKey(entity = User.class, parentColumns = "userId", childColumns = "userId")
    })
public class Log {
    @PrimaryKey(autoGenerate = true)
    public int logId;
    public int userId;
    public String action;
    public String details;
    public long timestamp;
    
    // Constructor, Getters, Setters...
}
```

#### Bước 5: Tạo DAO (Data Access Objects)
- Tạo package `dao`
- Tạo interface `UserDao.java`:

```java
package com.example.librarymanagement.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.librarymanagement.entity.User;
import java.util.List;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);
    
    @Update
    void update(User user);
    
    @Delete
    void delete(User user);
    
    @Query("SELECT * FROM users WHERE userId = :userId")
    User getUserById(int userId);
    
    @Query("SELECT * FROM users WHERE email = :email")
    User getUserByEmail(String email);
    
    @Query("SELECT * FROM users WHERE role = :role")
    List<User> getUsersByRole(String role);
    
    @Query("SELECT * FROM users")
    List<User> getAllUsers();
    
    @Query("SELECT * FROM users WHERE status = :status")
    List<User> getUsersByStatus(String status);
}
```

- Tương tự tạo `BookDao.java`, `BorrowRecordDao.java`, `LogDao.java`

#### Bước 6: Tạo Database Class
- Tạo package `database`
- Tạo abstract class `LibraryDatabase.java`:

```java
package com.example.librarymanagement.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.librarymanagement.dao.UserDao;
import com.example.librarymanagement.dao.BookDao;
import com.example.librarymanagement.dao.BorrowRecordDao;
import com.example.librarymanagement.dao.LogDao;
import com.example.librarymanagement.entity.User;
import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.entity.BorrowRecord;
import com.example.librarymanagement.entity.Log;

@Database(entities = {User.class, Book.class, BorrowRecord.class, Log.class}, version = 1)
public abstract class LibraryDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract BookDao bookDao();
    public abstract BorrowRecordDao borrowRecordDao();
    public abstract LogDao logDao();
    
    private static volatile LibraryDatabase INSTANCE;
    
    public static LibraryDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (LibraryDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        LibraryDatabase.class,
                        "library_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
```

### 6.4 Xây Dựng Lớp Models và Repositories

#### Bước 7: Tạo Repository Classes
- Tạo package `repository`
- Tạo class `UserRepository.java`:

```java
package com.example.librarymanagement.repository;

import android.content.Context;
import com.example.librarymanagement.database.LibraryDatabase;
import com.example.librarymanagement.dao.UserDao;
import com.example.librarymanagement.entity.User;
import java.util.List;

public class UserRepository {
    private UserDao userDao;
    
    public UserRepository(Context context) {
        LibraryDatabase db = LibraryDatabase.getDatabase(context);
        this.userDao = db.userDao();
    }
    
    public User getUserByEmail(String email) {
        return userDao.getUserByEmail(email);
    }
    
    public long insertUser(User user) {
        return userDao.insert(user);
    }
    
    public void updateUser(User user) {
        userDao.update(user);
    }
    
    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }
}
```

- Tương tự tạo các Repository khác

### 6.5 Xây Dựng Giao Diện Người Dùng

#### Bước 8: Tạo Activities
- Tạo package `activity`
- Tạo `SplashActivity.java`:

```java
package com.example.librarymanagement.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import com.example.librarymanagement.R;
import com.example.librarymanagement.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {
    private static final int SPLASH_TIME = 2000;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            SessionManager sessionManager = new SessionManager(this);
            if (sessionManager.isLoggedIn()) {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
            }
            finish();
        }, SPLASH_TIME);
    }
}
```

- Tạo `LoginActivity.java`:

```java
package com.example.librarymanagement.activity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.example.librarymanagement.R;
import com.example.librarymanagement.repository.UserRepository;
import com.example.librarymanagement.entity.User;
import com.example.librarymanagement.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {
    private EditText emailInput, passwordInput;
    private Button loginButton, registerButton;
    private UserRepository userRepository;
    private SessionManager sessionManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);
        
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        loginButton = findViewById(R.id.login_button);
        registerButton = findViewById(R.id.register_button);
        
        loginButton.setOnClickListener(v -> handleLogin());
        registerButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
    
    private void handleLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }
        
        User user = userRepository.getUserByEmail(email);
        
        if (user != null && user.password.equals(password)) {
            sessionManager.createLoginSession(user.userId, user.email, user.role);
            
            Intent intent;
            if (user.role.equals("admin")) {
                intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
            } else if (user.role.equals("librarian")) {
                intent = new Intent(LoginActivity.this, LibrarianDashboardActivity.class);
            } else {
                intent = new Intent(LoginActivity.this, MainActivity.class);
            }
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Email hoặc mật khẩu không chính xác", Toast.LENGTH_SHORT).show();
        }
    }
}
```

#### Bước 9: Tạo Layout Files
- Tạo file `res/layout/activity_splash.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:gravity="center"
    android:orientation="vertical"
    android:background="@color/primary">
    
    <ImageView
        android:id="@+id/splash_logo"
        android:layout_width="150dp"
        android:layout_height="150dp"
        android:src="@drawable/ic_library_logo"
        android:contentDescription="Library Logo" />
    
    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Quản Lý Thư Viện"
        android:textSize="28sp"
        android:textStyle="bold"
        android:textColor="@color/white"
        android:layout_marginTop="16dp" />
    
    <ProgressBar
        android:layout_width="100dp"
        android:layout_height="100dp"
        android:layout_marginTop="32dp" />
    
</LinearLayout>
```

- Tạo file `res/layout/activity_login.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:gravity="center"
    android:padding="16dp"
    android:background="@color/light_gray">
    
    <ImageView
        android:layout_width="100dp"
        android:layout_height="100dp"
        android:src="@drawable/ic_library_logo"
        android:contentDescription="Logo" />
    
    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Đăng Nhập"
        android:textSize="24sp"
        android:textStyle="bold"
        android:layout_marginTop="24dp" />
    
    <EditText
        android:id="@+id/email_input"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:hint="Email"
        android:inputType="textEmailAddress"
        android:padding="12dp"
        android:layout_marginTop="24dp"
        android:background="@drawable/edit_text_bg" />
    
    <EditText
        android:id="@+id/password_input"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:hint="Mật khẩu"
        android:inputType="textPassword"
        android:padding="12dp"
        android:layout_marginTop="16dp"
        android:background="@drawable/edit_text_bg" />
    
    <Button
        android:id="@+id/login_button"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:text="Đăng Nhập"
        android:layout_marginTop="24dp"
        android:background="@color/primary"
        android:textColor="@color/white"
        android:textSize="16sp"
        android:textStyle="bold" />
    
    <Button
        android:id="@+id/register_button"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:text="Đăng Ký Tài Khoản Mới"
        android:layout_marginTop="12dp"
        android:background="@color/secondary"
        android:textColor="@color/white"
        android:textSize="16sp" />
    
</LinearLayout>
```

### 6.6 Xây Dựng Các Tính Năng Chính

#### Bước 10: Tạo SessionManager
- Tạo package `utils`
- Tạo class `SessionManager.java`:

```java
package com.example.librarymanagement.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "LibraryPrefs";
    private static final String KEY_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    
    private SharedPreferences sharedPreferences;
    
    public SessionManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    public void createLoginSession(int userId, String email, String role) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_ROLE, role);
        editor.apply();
    }
    
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_LOGGED_IN, false);
    }
    
    public void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}
```

#### Bước 11: Tạo Fragment cho Chức Năng Tìm Kiếm
- Tạo package `fragment`
- Tạo class `SearchBooksFragment.java`:

```java
package com.example.librarymanagement.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Button;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.example.librarymanagement.R;
import com.example.librarymanagement.adapter.BooksAdapter;
import com.example.librarymanagement.repository.BookRepository;

public class SearchBooksFragment extends Fragment {
    private EditText searchInput;
    private Button searchButton;
    private RecyclerView booksRecyclerView;
    private BookRepository bookRepository;
    private BooksAdapter adapter;
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search_books, container, false);
        
        searchInput = view.findViewById(R.id.search_input);
        searchButton = view.findViewById(R.id.search_button);
        booksRecyclerView = view.findViewById(R.id.books_recycler_view);
        
        bookRepository = new BookRepository(requireContext());
        
        searchButton.setOnClickListener(v -> performSearch());
        
        return view;
    }
    
    private void performSearch() {
        String query = searchInput.getText().toString().trim();
        if (!query.isEmpty()) {
            // Tìm kiếm sách
            // adapter.setBooks(bookRepository.searchBooks(query));
        }
    }
}
```

### 6.7 Build và Testing

#### Bước 12: Build Ứng Dụng
- Trong Android Studio, click Menu "Build" → "Build Bundle(s) / APK(s)" → "Build APK(s)"
- Chờ quá trình build hoàn tất
- File APK được lưu tại: `app/build/outputs/apk/debug/app-debug.apk`

#### Bước 13: Test Ứng Dụng
- Kết nối thiết bị Android hoặc chạy Android Emulator
- Click "Run" hoặc nhấn Shift+F10
- Ứng dụng sẽ tự động cài đặt và chạy
- Test các chức năng: Đăng nhập, Tìm kiếm, Mượn sách, Xem lịch sử

### 6.8 Triển Khai

#### Bước 14: Chuẩn Bị Release Build
- Click Menu "Build" → "Generate Signed Bundle / APK"
- Chọn "APK"
- Tạo hoặc chọn keystore
- Điền thông tin ký
- Chọn "Release"
- Build hoàn tất, file APK sẵn sàng phân phối

---

## 7. Biểu Đồ Luồng Hệ Thống

### 7.1 Biểu Đồ Luồng Tổng Thể

```
START
  │
  ▼
┌─────────────────┐
│  Splash Screen  │
└────────┬────────┘
         │
    ┌────┴────┐
    │ Timeout │
    ▼         ▼
┌────────┐ ┌──────────────┐
│Logged? │ │ LOGIN SCREEN │
└───┬────┘ └──────────────┘
    │            │
    │ Yes        │ Register
    ▼            ▼
┌──────────┐ ┌────────────────┐
│Dashboard │ │Register Screen │
└──────────┘ └────────┬───────┘
                      │
                      ▼
              ┌──────────────┐
              │Login Screen  │
              └──────┬───────┘
                     │
                     ▼
              ┌──────────────┐
              │  Dashboard   │
              └──────────────┘
```

### 7.2 Biểu Đồ Luồng Mượn Sách

```
START (Reader)
  │
  ▼
┌──────────────────┐
│ Search Books     │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│ View Book Detail │
└────────┬─────────┘
         │
         ▼
┌──────────────────────────┐
│ Send Borrow Request      │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────┐         ┌──────────────────┐
│ Request Status: Pending  │────────►│ Librarian Check  │
└──────────────────────────┘         └────────┬─────────┘
                                              │
                                    ┌─────────┴──────────┐
                                    │                    │
                              Approve              Reject
                                    ▼                    ▼
                          ┌──────────────────┐ ┌──────────────┐
                          │ Status: Approved │ │Status: Denied│
                          └────────┬─────────┘ └──────────────┘
                                   │
                                   ▼
                          ┌──────────────────┐
                          │ Reader Borrows   │
                          │ Status: Borrowed │
                          └────────┬─────────┘
                                   │
                                   ▼
                          ┌──────────────────┐
                          │ Due Date Expires │
                          └────────┬─────────┘
                                   │
                    ┌──────────────┴───────────────┐
                    │                              │
                  Return            Not Return (Overdue)
                    ▼                              ▼
         ┌──────────────────┐        ┌──────────────────────┐
         │ Librarian Check  │        │ System Marks Overdue │
         │ Return Book      │        │ Calculate Penalty    │
         └────────┬─────────┘        └──────────┬───────────┘
                  │                             │
                  ▼                             ▼
         ┌──────────────────┐        ┌──────────────────────┐
         │Status: Returned  │        │ Reader Pays Penalty  │
         └────────┬─────────┘        └──────────┬───────────┘
                  │                             │
                  └──────────────┬──────────────┘
                                 │
                                 ▼
                          ┌──────────────────┐
                          │      END         │
                          └──────────────────┘
```

### 7.3 Biểu Đồ Luồng Xác Nhận Mượn-Trả (Thủ Thư)

```
Librarian Dashboard
        │
   ┌────┴────┐
   │          │
   ▼          ▼
┌─────────┐┌──────────┐
│Approve  ││Check     │
│Borrow   ││Return    │
└────┬────┘└────┬─────┘
     │          │
     ▼          ▼
┌──────────────────┐
│View Pending List │
└────────┬─────────┘
         │
         ▼
┌──────────────────────────┐
│Click Item (Scan QR/ID)   │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────┐
│Confirm Action            │
│(Approve/Confirm Return)  │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────┐
│Update Database           │
│- Change Status           │
│- Update Quantity         │
│- Record Log              │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────┐
│Show Success Message      │
│Remove from Pending List  │
└──────────────────────────┘
```

---

## 8. Những Thách Thức và Giải Pháp

### 8.1 Thách Thức Kỹ Thuật

| Thách Thức | Giải Pháp |
|-----------|----------|
| Quản lý dữ liệu lớn | Sử dụng SQLite với indexed queries, phân trang danh sách |
| Đồng bộ dữ liệu | Sử dụng Room ORM với LiveData, tránh blocking UI thread |
| Bảo mật mật khẩu | Hash mật khẩu using BCrypt, không lưu plaintext |
| Xử lý offline | Cache dữ liệu locally, sync khi có kết nối |
| Performance | Tối ưu hóa database queries, lazy loading hình ảnh |

### 8.2 Bảo Mật

- **Mã hóa mật khẩu:** Sử dụng BCrypt hoặc SHA-256
- **Input validation:** Kiểm tra dữ liệu đầu vào trước khi lưu
- **Session timeout:** Tự động logout sau 30 phút không hoạt động
- **Quyền truy cập:** Kiểm tra role trước mỗi hành động nhạy cảm
- **Sao lưu dữ liệu:** Định kỳ backup cơ sở dữ liệu

---

## 9. Kế Hoạch Phát Triển Tương Lai

### 9.1 Tính Năng Nâng Cao (V2.0)
- Thêm hỗ trợ đặc trước sách
- Tích hợp thanh toán trực tuyến (VNPay, Momo)
- Gửi thông báo qua email và SMS
- Đồng bộ với hệ thống quốc gia
- Ứng dụng web admin

### 9.2 Cải Thiện Hiệu Năng
- Implement caching strategy
- Optimize database indexes
- Add background services untuk auto-check overdue
- Implement image compression

---

## 10. Tài Liệu Tham Khảo

- Android Developer Documentation: https://developer.android.com/docs
- Room Persistence Library: https://developer.android.com/training/data-storage/room
- SQLite Documentation: https://www.sqlite.org/docs.html
- Material Design: https://material.io/design
- Firebase Documentation: https://firebase.google.com/docs

---

## 11. Liên Hệ và Hỗ Trợ

Để có thêm thông tin hoặc hỗ trợ trong quá trình phát triển, vui lòng liên hệ đội ngũ phát triển.

**Ngày tạo:** 28/03/2026  
**Phiên bản:** 1.0  
**Trạng thái:** Sẵn sàng triển khai
