# IoT Code Generator - Hướng dẫn sử dụng

> Utility class tạo mã code cho các entity trong hệ thống IoT Land

## 📋 Format Code Mới

### Định dạng: `<PREFIX>$<MILLISECONDS>$<ID>`

| Entity        | Format                           | Ví dụ                    |
| ------------- | -------------------------------- | ------------------------ |
| User          | `US$<timestamp>$<userId>`        | `US$1698123456789$1`     |
| LandPlot      | `LP$<timestamp>$<landPlotId>`    | `LP$1698123456789$2`     |
| Domain        | `DM$<timestamp>$<userId>`        | `DM$1698123456789$5`     |
| Sensor        | `DM$<timestamp>$<userId>$<code>` | `DM$1698123456789$5$001` |
| SensorHistory | `SSH$<timestamp>$<sensorId>`     | `SSH$1698123456789$10`   |

**Lưu ý quan trọng:**

- ✅ Dùng `$` thay vì `_C` và `_`
- ✅ Domain dùng `userId` (không phải domainId)
- ✅ Sensor dùng `userId` + 3 chữ số (001-999)

## 🔄 Regenerate Codes (Tạo lại toàn bộ codes)

### Lệnh chạy:

```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--regenerate-codes"
```

Lệnh này sẽ:

- ✅ Regenerate tất cả Domain codes với format mới
- ✅ Regenerate tất cả Sensor codes với format mới
- ✅ Tự động cập nhật vào database

---

## 🚀 Sử dụng trong Code

### Inject vào Service:

```java
@Service
public class YourService {
    @Autowired
    private IoTCodeGenerator codeGenerator;
}
```

## 📝 API Methods

### Tạo code từ Entity (Khuyến nghị)

```java
// Tự động lấy timestamp từ entity.getCreatedAt()
String code = codeGenerator.generateCodeForDomain(domain);
String code = codeGenerator.generateCodeForSensor(sensor);
String code = codeGenerator.generateCodeForUser(user);
String code = codeGenerator.generateCodeForLandPlot(landPlot);
```

### Tạo code với timestamp hiện tại

```java
String code = codeGenerator.generateSensorCodeWithCurrentTime(userId);
String code = codeGenerator.generateCodeWithCurrentTime("US", userId);
```

### Validation

```java
// Kiểm tra format
boolean valid = codeGenerator.isValidCodeFormat(code, "DM");

// Parse timestamp
LocalDateTime time = codeGenerator.parseTimestampFromCode(code);

// Extract ID
int id = codeGenerator.extractEntityIdFromCode(code);
```

## 💡 Ví dụ sử dụng

### Tạo code khi insert entity

```java
@Service
public class DomainService {
    @Autowired
    private IoTCodeGenerator codeGenerator;
    @Autowired
    private DomainMapper domainMapper;

    public void createDomain(Domain domain) {
        domainMapper.insert(domain);
        String code = codeGenerator.generateCodeForDomain(domain);
        domainMapper.updateCode(domain.getDomainId(), code);
    }
}
```

### Tạo Sensor code

```java
// Sensor code: DM$timestamp$userId$001
String code = codeGenerator.generateSensorCodeWithCurrentTime(sensor.getUserId());
sensor.setSensorCode(code);
```

### Validate code

```java
if (codeGenerator.isValidCodeFormat(code, "DM")) {
    // Code format hợp lệ
    LocalDateTime created = codeGenerator.parseTimestampFromCode(code);
}
```

## ⚠️ Lưu ý

**Sensor Code Logic:**

- Format: `DM$timestamp$userId$XXX` (XXX: 001-999)
- Số thứ tự tự động tăng theo `countByUserId()`
- Đảm bảo `SensorMapper.countByUserId()` được implement

**Thread Safety:**

- Môi trường high-concurrency cần cẩn thận với sensor sequence
- Cân nhắc sử dụng database lock nếu cần

---

**Tác giả**: Thế Anh - LEAD IOT LAND PROJECT  
**Cập nhật lần cuối**: 28/09/2025
