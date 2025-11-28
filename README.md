# 🌾 IoT Land Management System

Hệ thống quản lý đất nông nghiệp thông minh, thu thập dữ liệu cảm biến, hiển thị dashboard và quản lý người dùng.  

### Công nghệ sử dụng

- **Java(JDK) 21.0.8**
- **SpringBoot 4.0.0** (Spring Security, JWT)
- **MyBatis 3.0.4** (Tương tác SQL)
- **Thymleaf 3.4.0** (Trả ra View)
- **HTML + CSS + JavaScript** (Giao diện)
- **ApexCharts + Axios + Bootstrap 5** (Biểu đồ + API + Style component)
- **MariaDB** (Database)
---

## 🧱 Cấu trúc thư mục tổng quan
```
iot-land/
│
├── pom.xml # File cấu hình Maven (dependencies, plugin build)
│
├── src/
│ ├── main/
│ │ ├── java/com/iot/iotland/
│ │ │
│ │ │── IotLandApplication.java              # Entry point của Spring Boot
│ │ │
│ │ ├── auth/                                # 🔐 Module xác thực & bảo mật
│ │ │ ├── config/                            # Cấu hình Security, JWT, PasswordEncoder, CORS
│ │ │ ├── controller/
│ │ │ │ ├── api/                             # REST API: /api/auth/login, /api/auth/refresh-token
│ │ │ │ └── view/                            # Trang login (HTML - Thymeleaf)
│ │ │ ├── dto/request|response/              # Dữ liệu vào/ra cho AuthController
│ │ │ ├── entity/                            # Entity UserAuth, Token, RefreshToken
│ │ │ ├── service/impl/                      # AuthServiceImpl, UserAuthServiceImpl
│ │ │ └── security/                          # JWTProvider, JWTFilter, CustomUserDetailsService
│ │ │
│ │ ├── common/                              # ⚙️ Thành phần dùng chung
│ │ │ ├── config/                            # WebConfig, ValidatorConfig
│ │ │ ├── entity/                            # BaseEntity (id, createdAt, updatedAt)
│ │ │ ├── enums/                             # ApiPath, ErrorCode, DomainType, SensorType...
│ │ │ ├── exception/                         # AppException, GlobalExceptionHandler
│ │ │ ├── handlers/                          # ApiResponse<T>, PageResponse<T> (format Response)
│ │ │ └── utils/                             # IoTCodeGenerator, DateUtil, StringUtil,...
│ │ │
│ │ ├── dashboard/                           # 📊 Module Dashboard tổng hợp dữ liệu
│ │ │
│ │ ├── domain/                              # 🌍 Quản lý khu vực canh tác (Domain)
│ │ │
│ │ ├── landplot/                           # 🟫 Quản lý lô đất
│ │ │
│ │ ├── sensor/                             # 🌡️ Quản lý cảm biến
│ │ │
│ │ ├── sensor_history/                     # 📜 Lịch sử dữ liệu cảm biến
│ │ │
│ │ └── user/                               # 👤 Quản lý người dùng
│ │     ├── controller/api/UserApiController.java           # API /api/user (CRUD)
│ │     ├── controller/view/UserViewController.java         # Giao diện trang /user
│ │     ├── converter/UserConverter.java                    # Entity ↔ DTO chuyển đổi
│ │     ├── dto/request/UserRequestDto.java                 # Input từ frontend (create/update)
│ │     ├── dto/response/UserResponseDto.java               # Output trả về frontend
│ │     ├── entity/User.java                                # Entity ánh xạ bảng "user"
│ │     ├── mapper/UserMapper.java                          # Interface MyBatis
│ │     ├── service/UserService.java                        # Interface nghiệp vụ
│ │     └── service/impl/UserServiceImpl.java               # Triển khai logic
│ │
│ │ ├── resources/
│ │ │ ├── application.yml                    # ⚙️ Config Spring Boot: DB, JWT, server port,...
│ │ │
│ │ │ ├── mybatis/                           # MyBatis - Tương tác chính với DB
│ │ │   ├── mybatis-config.xml               # Config MyBatis
│ │ │   └── mapper/
│ │ │   ├── auth/UserAuthMapper.xml          # Tương tác SQL với DB (<select>, <insert>,...)
│ │ │   ├── domain/DomainMapper.xml
│ │ │   ├── landplot/LandPlotMapper.xml
│ │ │   ├── sensor/SensorMapper.xml
│ │ │   ├── sensor_history/SensorHistoryMapper.xml
│ │ │   └── user/UserMapper.xml
│ │ │
│ │ │ ├── static/                            # 🌐 Frontend tĩnh (JS, CSS, Fonts, Assets)
│ │ │ │ ├── css/
│ │ │ │ │ ├── components/                    # CSS: sidebar.css, table.css, card.css
│ │ │ │ │ ├── layout/                        # layout.css (header/footer/main layout)
│ │ │ │ │ ├── login/                         # login.css
│ │ │ │ │ └── pages/                         # dashboard.css, domain.css, sensor.css, user.css
│ │ │ │ │
│ │ │ │ ├── js/
│ │ │ │ │ ├── components/                    # toast.js, modal.js, sidebar.js, table-handler.js
│ │ │ │ │ ├── config/
│ │ │ │ │ │ ├── app.config.js                # Cấu hình chung FE: API_BASE_URL, TOKEN_KEY
│ │ │ │ │ │ ├── api.service.js               # Wrapper fetch() chung
│ │ │ │ │ │ └── constant.js                  # Các hằng số FE
│ │ │ │ │ ├── layout/
│ │ │ │ │ │ ├── header.js                    # Quản lý header (profile, logout)
│ │ │ │ │ │ ├── sidebar.js                   # Xử lý toggle sidebar, active link
│ │ │ │ │ │ └── main-layout.js               # Setup layout chính (init sidebar/header)
│ │ │ │ │ └── pages/
│ │ │ │ │ ├── dashboard.page.js              # Render thống kê tổng quan
│ │ │ │ │ ├── domain.page.js                 # Quản trị Domain
│ │ │ │ │ ├── sensor.page.js                 # Quản trị Sensor
│ │ │ │ │ ├── sensor-history.page.js         # Hiển thị lịch sử cảm biến
│ │ │ │ │ └── user.page.js                   # Quản trị User
│ │ │ │ │
│ │ │ │ ├── fonts/                           # Font BeVietnamPro, Roboto
│ │ │ │ ├── icons/                           # SVG icon
│ │ │ │ └── images/                          # Logo, background, favicon
│ │ │
│ │ │ ├── templates/                         # 🧩 Giao diện (Thymeleaf)
│ │ │ │ ├── auth/                            # login.html, 403.html
│ │ │ │ ├── components/                      # header.html, sidebar.html, footer.html
│ │ │ │ ├── layout/
│ │ │ │ │ └── main-layout.html               # Layout khung chính (import header/sidebar/footer)
│ │ │ │ └── pages/
│ │ │ │ ├── dashboard.html
│ │ │ │ ├── domain.html
│ │ │ │ ├── sensor.html
│ │ │ │ ├── sensor-history.html
│ │ │ │ └── user.html                        # Trang quản lý người dùng (kèm modal CRUD)
│ │ │
│ │ │ └── favicon, manifest, etc.
│ │
│ └── test/java/com/iot/iotland/
│ └── IotLandApplicationTests.java # Kiểm thử khởi động ứng dụng
│
└── README.md
```
---

## ⚙️ Luồng hoạt động

### 1️⃣ Đăng nhập
- **API**: `/api/auth/login` (`AuthController`)
- **Xử lý**: `UserAuthServiceImpl` xác thực, sinh JWT
- **Frontend**: Lưu token, chuyển hướng `/dashboard`

### 2️⃣ Dashboard
- **API**: `/api/dashboard`
- **Xử lý**: `DashboardServiceImpl` tổng hợp dữ liệu (sensor, domain, user)
- **Frontend**: Render chart qua `dashboard.page.js`

### 3️⃣ Quản lý người dùng
| Tầng          | File/Component                  | Mô tả                                    |
|---------------|--------------------------------|------------------------------------------|
| **Giao diện** | `templates/pages/user.html`    | Danh sách user, modal CRUD              |
| **JS**        | `static/js/pages/user.page.js` | Gọi API `/api/user/**`, xử lý bảng/modal |
| **Controller**| `UserApiController.java`       | REST API CRUD                           |
| **Service**   | `UserServiceImpl.java`         | Logic nghiệp vụ, convert DTO            |
| **Mapper**    | `UserMapper.java/xml`          | Truy vấn SQL MyBatis                    |
| **DB**        | `user` table                   | Lưu thông tin người dùng                |
| **Converter** | `UserConverter.java`           | Entity ↔ DTO                            |
| **Response**  | `ApiResponse<UserResponseDto>` | Chuẩn JSON trả về frontend              |

---

## 🧩 Cấu trúc Frontend (`resources/static`)

### 🔧 `config/`
| File              | Vai trò                                           |
|-------------------|--------------------------------------------------|
| `app.config.js`   | Cấu hình FE: `API_BASE_URL`, `TOKEN_KEY`, timeout |
| `api.service.js`  | Wrapper `fetch()` với header Authorization        |
| `constant.js`     | Hằng số, màu sắc, role, status                   |

### 🧱 `layout/`
| File              | Vai trò                                           |
|-------------------|--------------------------------------------------|
| `header.js`       | Render header: avatar, tên user, logout          |
| `sidebar.js`      | Điều hướng menu, toggle collapse                 |
| `main-layout.js`  | Khởi tạo layout chính, load header/sidebar       |
| `layout.css`      | Style khung layout (header, sidebar, nội dung)   |

### 🧩 `components/`
| File              | Vai trò                                           |
|-------------------|--------------------------------------------------|
| `modal.js`        | Tạo modal động (thêm/sửa/xóa)                   |
| `toast.js`        | Hiển thị thông báo (thành công/lỗi)              |
| `sidebar.js`      | Highlight trang active                           |
| `table-handler.js`| Render bảng dữ liệu và phân trang                |

---

## 🗄️ Database & MyBatis
MyBatis sử dụng file XML cho truy vấn SQL, ví dụ `user/UserMapper.xml`:

```xml
<select id="findAll" resultType="User">
  SELECT id, username, email, role, created_at FROM user ORDER BY created_at DESC
</select>
<insert id="insert" parameterType="User">
  INSERT INTO user (username, email, role, password)
  VALUES (#{username}, #{email}, #{role}, #{password})
</insert>
