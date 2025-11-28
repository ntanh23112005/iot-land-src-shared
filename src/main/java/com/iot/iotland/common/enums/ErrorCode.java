package com.iot.iotland.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ===== Hệ thống chung =====
    SYSTEM_ERROR("1000", "Lỗi hệ thống. Vui lòng thử lại sau."),
    SQL_ERROR("1001", "Lỗi SQL. Vui lòng kiểm tra câu truy vấn."),
    UNEXPECTED_EXCEPTION("1002", "Lỗi không xác định."),
    PAGINATION_INVALID("1003", "Tham số phân trang không hợp lệ"),

    // ===== AUTH =====
    INVALID_CREDENTIALS("AUTH_001", "Tài khoản hoặc mật khẩu không chính xác"),
    INVALID_REFRESH_TOKEN("AUTH_002", "Refresh token không hợp lệ"),
    MISSING_OR_INVALID_TOKEN("AUTH_003", "Thiếu token hoặc token sai định dạng"),
    INVALID_TOKEN("AUTH_004", "Token không hợp lệ"),
    MISSING_CREDENTIAL("AUTH_005", "Thiếu credential"),
    INVALID_ID_TOKEN("AUTH_006", "ID token không hợp lệ"),
    FAILED_TO_CREATE_ACCOUNT("AUTH_007", "Không thể tạo tài khoản mới"),
    SERVER_ERROR("AUTH_008", "Lỗi server"),
    USERNAME_ALREADY_EXISTS("AUTH_009", "Username đã tồn tại."),
    GET_ACCOUNT_SUCCESS("AUTH_010", "Lấy account username thành công"),
    ACCOUNT_BANNED("AUTH_011", "Tài khoản đã bị vô hiệu hóa, vui lòng liên hệ quản trị viên nếu có thắc mắc!"),
    
    // ===== USER =====
    NOT_FOUND_USER("USER_001", "Không tìm thấy user"),
    DUPLICATE_USERNAME("USER_002", "Username đã tồn tại"),
    DUPLICATE_EMAIL("USER_003", "Email đã tồn tại"),
    DUPLICATE_PHONE("USER_004", "Số điện thoại đã tồn tại"),
    INSERT_USER_FAILED("USER_010", "Thêm LandPlot thất bại"),
    UPDATE_USER_FAILED("USER_011", "Cập nhật LandPlot thất bại"),
    DELETE_USER_FAILED("USER_012", "Xoá LandPlot thất bại"),
    SEARCH_USER_FAILED("USER_013", "Tìm kiếm LandPlot thất bại"),

    // ===== LANDPLOT =====
    NOT_FOUND_LANDPLOT("LANDPLOT_001", "Không tìm thấy landplot"),
    DUPLICATE_LANDPLOT_NAME("LANDPLOT_002", "Tên LandPlot đã tồn tại"),
    DUPLICATE_COORDINATES_LANDPLOT("LANDPLOT_003", "Toạ độ LandPlot bị trùng"),
    INSERT_LANDPLOT_FAILED("LANDPLOT_010", "Thêm LandPlot thất bại"),
    UPDATE_LANDPLOT_FAILED("LANDPLOT_011", "Cập nhật LandPlot thất bại"),
    DELETE_LANDPLOT_FAILED("LANDPLOT_012", "Xoá LandPlot thất bại"),
    SEARCH_LANDPLOT_FAILED("LANDPLOT_013", "Tìm kiếm LandPlot thất bại"),


    // ===== DOMAIN =====
    DOMAIN_DUPLICATE_USER("DOMAIN_001", "Người dùng này đã có domain."),
    NOT_FOUND_DOMAIN("DOMAIN_002", "Không tìm thấy Domain"),
    DOMAIN_DUPLICATE_CODE_IOT_DOMAIN("DOMAIN_003", "Mã Domain đã tồn tại"),
    INVALID_CODE_FORMAT("DOMAIN_004", "Định dạng code không hợp lệ"),
    DOMAIN_CODE_DUPLICATE("DOMAIN_005", "Mã Domain đã tồn tại"),
    INVALID_DOMAIN("DOMAIN_006", "Domain không hợp lệ"),
    INTERNAL_SERVER_ERROR("DOMAIN_007", "Lỗi hệ thống"),
    INVALID_INPUT("DOMAIN_008", "Tham số đầu vào không hợp lệ"),
    DELETE_DOMAIN_FAILED("DOMAIN_009", "Xóa domain thất bại"),
    UPDATE_DOMAIN_FAILED("DOMAIN_010", "Cập nhật domain thất bại"),
    INSERT_DOMAIN_FAILED("DOMAIN_011", "Thêm domain thất bại"),

    // ===== SENSOR =====
    NOT_FOUND_SENSOR("SENSOR_401", "Không tìm thấy sensor"),
    DUPLICATE_SENSOR_CODE("SENSOR_402", "Mã sensor đã tồn tại"),
    INVALID_SENSOR_CODE("SENSOR_403", "Mã sensor ko được để trống"),
    INVALID_LANDPLOT_REFERENCE("SENSOR_404", "LandPlot không tồn tại"),
    INVALID_DOMAIN_REFERENCE("SENSOR_405", "Domain không tồn tại"),
    INVALID_USER_REFERENCE("SENSOR_406", "User không tồn tại"),
    CODE_LANDPLOT_NOT_FOUND("LANDPLOT_004", "Mã LandPlot không tồn tại"),
    CODE_DOMAIN_NOT_FOUND("DOMAIN_006", "Mã Domain không tồn tại"),
    USER_PHONE_NOT_FOUND("USER_005", "Số điện thoại không tồn tại"),

    // ===== SENSOR HISTORY =====
    NOT_FOUND_SENSOR_HISTORY("SENSOR_HISTORY_001", "Không tìm thấy lịch sử cảm biến"),
    INVALID_SENSOR_ID("SENSOR_HISTORY_002", "Mã sensor phải > 0"),
    INVALID_PLOT_ID("SENSOR_HISTORY_003", "Mã lô đất phải > 0"),
    INVALID_DOMAIN_ID("SENSOR_HISTORY_004", "Mã domain phải > 0"),
    INVALID_RECORD_AT("SENSOR_HISTORY_005", "Thời gian ghi nhận không hợp lệ"),
    INVALID_BATTERY_LEVEL("SENSOR_HISTORY_006", "Mức pin phải trong khoảng 0-100"),
    INVALID_SOIL_MOISTURE("SENSOR_HISTORY_007", "Độ ẩm của đất phải trong khoảng 0-100"),
    INVALID_SOIL_TEMPERATURE("SENSOR_HISTORY_008", "Nhiệt độ của đất phải trong khoảng -50 đến 100"),
    INVALID_SOIL_PH("SENSOR_HISTORY_009", "pH của đất phải trong khoảng 0-14"),
    INVALID_SOIL_EC("SENSOR_HISTORY_010", "Độ dẫn điện của đất phải >= 0"),
    INVALID_NITO("SENSOR_HISTORY_011", "Nitơ của đất phải >= 0"),
    INVALID_PHOTPHO("SENSOR_HISTORY_012", "Photpho của đất phải >= 0"),
    INVALID_KALI("SENSOR_HISTORY_013", "Kali của đất phải >= 0"),
    INSERT_SENSOR_HISTORY_FAILED("SENSOR_HISTORY_014", "Thêm lịch sử cảm biến thất bại"),
    UPDATE_SENSOR_HISTORY_FAILED("SENSOR_HISTORY_015", "Cập nhật lịch sử cảm biến thất bại"),
    DELETE_SENSOR_HISTORY_FAILED("SENSOR_HISTORY_016", "Xoá lịch sử cảm biến thất bại"),

    // ===== SUCCESS MESSAGE =====
    LOGIN_SUCCESS("AUTH_100", "Đăng nhập thành công"),
    LOGOUT_SUCCESS("AUTH_101", "Đăng xuất thành công"),
    
    // ===== USER INFO =====
    USER_NOT_FOUND("USER_404", "Không tìm thấy thông tin người dùng");

    private final String code;
    private final String message;
}
