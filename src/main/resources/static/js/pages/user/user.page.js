/**
 * QUẢN LÝ NGƯỜI DÙNG
 * File này xử lý toàn bộ chức năng CRUD cho users
 * Components:
 * - DetailPanel: Panel chi tiết để edit
 * - CustomTable: Bảng dữ liệu với phân trang
 * - CustomModal: Modal để tạo mới
 * - Toast: Thông báo popup
 * - SearchInput: Tìm kiếm nâng cao
 */

import {DetailPanel} from "/js/components/detail.panel.js";
import {CustomTable} from "/js/components/table.js";
import {App} from "/js/config/app.config.js";
import {CustomModal} from "/js/components/modal.js";
import {Toast} from "/js/components/toast.js";
import {SearchInput} from "/js/components/search.input.js";

let currentFilters = {};

// Utility Functions
const Utils = {
    getRoleBadge(roleId) {
        return roleId === 1
            ? `<span style="color:#004085; background:#cce5ff;" 
               class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center text-truncate">
               Quản trị viên
           </span>`
            : `<span style="color:#383d41; background:#e2e3e5;" 
               class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center text-truncate">
               Người dùng
           </span>`;
    },

    getStatusBadge(isActive) {
        return isActive
            ? `<span style="color:#00a100; background: #e7ffb9;" 
               class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center text-truncate">
               Hoạt động
           </span>`
            : `<span style="color:#ff0000; background: #fdd7da;" 
               class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center text-truncate">
               Tạm khóa
           </span>`;
    },

    safeValue(v, defaultVal = "Chưa có") {
        return v || defaultVal;
    },
};

// Table Configuration
const tableConfig = {
    columns: [
        {key: "codeIotUser", label: "Mã người dùng"},
        {key: "username", label: "Tên đăng nhập"},
        {key: "hoVaTen", label: "Họ và Tên"},
        {key: "phoneNumber", label: "Số điện thoại"},
        {key: "email", label: "Email"},
        {
            key: "roleId",
            label: "Quyền hạn",
            render: (v) => Utils.getRoleBadge(v),
        },
        {
            key: "isActive",
            label: "Trạng thái",
            render: (v) => Utils.getStatusBadge(v),
        },
    ],

    async fetchData(page, size) {
        try {
            const params = new URLSearchParams({
                page,
                size,
                ...currentFilters,
            }).toString();
            const url = `${App.API.USERS.GET_USERS()}?${params}`;
            console.log("Fetching URL:", url);

            const res = await App.api.get(url);
            return res.data?.success && res.data.data
                ? {
                    content: res.data.data.content,
                    totalElements: res.data.data.totalElements,
                }
                : {content: [], totalElements: 0};
        } catch (error) {
            console.error("Error fetching users:", error);
            Toast.error("Không thể tải dữ liệu người dùng");
            return {content: [], totalElements: 0};
        }
    },
};

// User Detail Handlers
const UserDetail = {
    // Lưu reference của table instance
    tableInstance: null,
    modalInstance: null,

    setTableInstance(table) {
        this.tableInstance = table;
    },

    setModalInstance(modal) {
        this.modalInstance = modal;
    },

    async openEditPanel(detailPanel, user) {
        try {
            if (detailPanel.panels.length > 0) {
                detailPanel.closeLast();
            }

            const domains = await this.fetchUserDomains(user.userId);
            const editHtml = this.buildEditForm(user, domains);
            const panel = detailPanel.setContent({
                header: "Cập nhật người dùng",
                body: editHtml,
            });

            this.attachEditFormEvents(detailPanel, panel, user);
            this.attachDomainEvents(detailPanel, domains);
        } catch (error) {
            console.error("Error opening edit panel:", error);
            Toast.error("Không thể mở form cập nhật người dùng");
        }
    },

    async fetchUserDomains(userId) {
        try {
            const resp = await App.api.get(App.API.USERS.GET_DOMAINS_BY_USER(userId));
            return resp.data?.success && resp.data.data ? resp.data.data : [];
        } catch (error) {
            console.error("Error fetching domains:", error);
            return [];
        }
    },

    buildEditForm(user, domains) {
        const loggedUser = JSON.parse(localStorage.getItem("loggedUserIotLand"));
        const isUser = loggedUser?.roleName === "ROLE_USER";

        return `
      <form id="editUserForm">
        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">Tên đăng nhập</label>
            <input type="text" name="username" class="form-control" value="${
            user.username
        }" ${isUser ? "disabled" : ""} required>
            ${
            isUser
                ? `<input type="hidden" name="username" value="${user.username}">`
                : ""
        }
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label">Họ và tên</label>
            <input type="text" name="hoVaTen" class="form-control" value="${
            user.hoVaTen
        }" required>
          </div>
        </div>

        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">Số điện thoại</label>
            <input type="text" name="phoneNumber" class="form-control" value="${
            user.phoneNumber
        }" required>
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label">Email</label>
            <input type="email" name="email" class="form-control" value="${
            user.email || ""
        }">
          </div>
        </div>

        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">Mật khẩu</label>
            <input type="password" name="password" class="form-control" value="${
            user.password
        }">
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label">Trạng thái hoạt động</label>
            <select name="isActive" class="form-select" 
                    ${isUser ? "disabled" : ""}>
              <option value="true" ${
            user.isActive ? "selected" : ""
        }>Hoạt động</option>
              <option value="false" ${
            !user.isActive ? "selected" : ""
        }>Tạm dừng</option>
            </select>
            ${
            isUser
                ? `<input type="hidden" name="isActive" value="${user.isActive}">`
                : ""
        }
          </div>
        </div>

        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">Quyền hạn</label>
            <select name="roleId" class="form-select" ${
            isUser ? "disabled" : ""
        }>
              <option value="1" ${
            user.roleId === 1 ? "selected" : ""
        }>Quản trị viên</option>
              <option value="0" ${
            user.roleId === 0 ? "selected" : ""
        }>Người dùng</option>
            </select>
            ${
            isUser
                ? `<input type="hidden" name="roleId" value="${user.roleId}">`
                : ""
        }
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label">Mã người dùng</label>
            <input type="text" readonly class="form-control" value="${
            user.codeIotUser || ""
        }">
          </div>
        </div>

        <div class="d-flex justify-content-end mb-2">
          <button type="button" class="btn btn-secondary me-2" id="cancelBtn">Hủy</button>
          <button type="submit" class="btn btn-primary">Lưu</button>
        </div>
      </form>

      <h5>Danh sách Domains</h5>
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th>Mã Domain</th>
              <th>Tên</th>
              <th>Mô tả</th>
              <th>Tên mảnh đất</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            ${this.buildDomainRows(domains)}
          </tbody>
        </table>
      </div>`;
    },

    buildDomainRows(domains) {
        if (!domains || domains.length === 0) {
            return `
        <tr>
          <td colspan="5" class="text-center" style="font-style: italic; color: #a68a72;">
            Chưa có Domain nào
          </td>
        </tr>`;
        }

        return domains
            .map(
                (d) => `
        <tr>
          <td>${d.codeIotDomain || "-"}</td>
          <td>${d.name || "-"}</td>
          <td>${d.description || "-"}</td>
          <td>${d.plotName || "-"}</td>
          <td class="td-action">
            <button class="btn btn-info-circle btnViewDomainDetail" 
                    data-id="${d.domainId}" 
                    data-name="${d.name}"
                    title="Xem chi tiết">i</button>
          </td>
        </tr>`
            )
            .join("");
    },

    attachEditFormEvents(detailPanel, panel, user) {
        // Handle submit
        panel.querySelector("#editUserForm").onsubmit = async (e) => {
            e.preventDefault();
            const formData = Object.fromEntries(new FormData(e.target).entries());
            formData.isActive = formData.isActive === "true";
            formData.roleId = parseInt(formData.roleId, 10);

            try {
                const res = await App.api.put(
                    App.API.USERS.BY_ID(user.userId),
                    formData
                );
                if (!res) {
                    Toast.error("Cập nhật thất bại");
                    return;
                }

                Toast.success("Cập nhật thành công");
                detailPanel.close(panel);

                // Sử dụng tableInstance từ object
                if (this.tableInstance) {
                    this.tableInstance.loadData();
                }
            } catch (err) {
                const mess =
                    err?.response?.data?.message || "Có lỗi xảy ra khi cập nhật";
                console.error("Update error:", err);
                Toast.error(mess);
            }
        };

        // Handle cancel
        panel.querySelector("#cancelBtn").onclick = () => detailPanel.close(panel);
    },

    attachDomainEvents(detailPanel, domains) {
        document.querySelectorAll(".btnViewDomainDetail").forEach((btn) => {
            btn.addEventListener("click", async () => {
                const domainId = parseInt(btn.dataset.id, 10);
                const domainName = btn.dataset.name;
                const domain = domains.find((d) => d.domainId === domainId);
                if (domain) {
                    await this.showDomainDetailModal(domain);
                }
            });
        });
    },

    async showDomainDetailModal(domain) {
        try {
            // Fetch sensors for this domain
            const sensorsResp = await App.api.get(
                App.API.DOMAINS.GET_SENSORS_BY_DOMAINS(domain.domainId)
            );
            const sensors =
                sensorsResp.data?.success && sensorsResp.data.data
                    ? sensorsResp.data.data
                    : [];

            // Fetch sensor histories (recent 10 records)
            let histories = [];
            if (sensors.length > 0) {
                const historyResp = await App.api.get(
                    `${App.API.SENSOR_HISTORIES.ROOT()}?domainId=${
                        domain.domainId
                    }&size=10&sortOrder=DESC`
                );
                if (historyResp.data?.success && historyResp.data.data?.content) {
                    histories = historyResp.data.data.content;
                }
            }

            const modalHtml = this.buildDomainDetailHtml(domain, sensors, histories);

            // Use the stored modal instance
            if (!this.modalInstance) {
                Toast.error("Modal chưa được khởi tạo");
                return;
            }

            this.modalInstance.open({
                title: `Chi tiết Domain: ${domain.name}`,
                body: modalHtml,
            });
        } catch (error) {
            console.error("Error showing domain detail:", error);
            Toast.error("Không thể hiển thị chi tiết domain");
        }
    },

    buildDomainDetailHtml(domain, sensors, histories) {
        return `
      <div class="detail-container detail-fade-in">
        <div class="row">
          <div class="col-md-6">
            <div class="detail-card">
              <div class="detail-card-header">
                <i class="bi bi-hdd-network text-primary"></i>
                <span class="detail-card-title">Thông tin Domain</span>
              </div>
              <div class="detail-card-body">
                <div class="detail-info-item">
                  <span class="detail-info-label">Mã Domain:</span>
                  <span class="detail-info-value">${
            domain.codeIotDomain || "-"
        }</span>
                </div>
                <div class="detail-info-item">
                  <span class="detail-info-label">Tên:</span>
                  <span class="detail-info-value primary">${
            domain.name || "-"
        }</span>
                </div>
                <div class="detail-info-item">
                  <span class="detail-info-label">Mô tả:</span>
                  <span class="detail-info-value">${
            domain.description || "-"
        }</span>
                </div>
              </div>
            </div>
          </div>

          <div class="col-md-6">
            <div class="detail-card">
              <div class="detail-card-header">
                <i class="bi bi-geo-alt text-success"></i>
                <span class="detail-card-title">Thông tin Mảnh đất</span>
              </div>
              <div class="detail-card-body">
                <div class="detail-info-item">
                  <span class="detail-info-label">Tên mảnh đất:</span>
                  <span class="detail-info-value">${
            domain.plotName || "-"
        }</span>
                </div>
                <div class="detail-info-item">
                  <span class="detail-info-label">Diện tích:</span>
                  <span class="detail-info-value">${
            domain.plotArea ? domain.plotArea + " m²" : "-"
        }</span>
                </div>
                <div class="detail-info-item">
                  <span class="detail-info-label">Tọa độ:</span>
                  <span class="detail-info-value">${
            domain.plotLatitude && domain.plotLongitude
                ? `${domain.plotLatitude}, ${domain.plotLongitude}`
                : "-"
        }</span>
                </div>
                <div class="detail-info-item">
                  <span class="detail-info-label">Mô tả:</span>
                  <span class="detail-info-value">${
            domain.plotDescription || "-"
        }</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="row mt-3">
          <div class="col-12">
            <div class="detail-card">
              <div class="detail-card-header">
                <i class="bi bi-cpu text-info"></i>
                <span class="detail-card-title">Danh sách Cảm biến (${
            sensors.length
        })</span>
              </div>
              <div class="detail-card-body">
                ${this.buildSensorsTable(sensors)}
              </div>
            </div>
          </div>
        </div>

        <div class="row mt-3">
          <div class="col-12">
            <div class="detail-card">
              <div class="detail-card-header">
                <i class="bi bi-clock-history text-warning"></i>
                <span class="detail-card-title">Lịch sử gần đây (${
            histories.length
        })</span>
              </div>
              <div class="detail-card-body">
                ${this.buildHistoriesTable(histories)}
              </div>
            </div>
          </div>
        </div>
      </div>`;
    },

    buildSensorsTable(sensors) {
        if (!sensors || sensors.length === 0) {
            return `<p class="text-center" style="font-style: italic; color: #a68a72;">Chưa có cảm biến nào</p>`;
        }

        return `
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th>Mã Sensor</th>
              <th>Ngày lắp đặt</th>
              <th>Trạng thái</th>
            </tr>
          </thead>
          <tbody>
            ${sensors
            .map(
                (s) => `
              <tr>
                <td>${s.sensorCode || "-"}</td>
                <td>${
                    s.installDate
                        ? new Date(s.installDate).toLocaleDateString("vi-VN")
                        : "-"
                }</td>
                <td>${
                    s.status
                        ? `<span style="color:#087443;background:#d8f5e0" class="px-3 py-1 fw-bold rounded-5">Hoạt động</span>`
                        : `<span style="color:#8a0033;background:#fde2e7" class="px-3 py-1 fw-bold rounded-5">Ngừng</span>`
                }</td>
              </tr>
            `
            )
            .join("")}
          </tbody>
        </table>
      </div>`;
    },

    buildHistoriesTable(histories) {
        if (!histories || histories.length === 0) {
            return `<p class="text-center" style="font-style: italic; color: #a68a72;">Chưa có lịch sử nào</p>`;
        }

        return `
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th>Thời gian</th>
              <th>Độ ẩm đất (%)</th>
              <th>Nhiệt độ (°C)</th>
              <th>pH</th>
              <th>EC (mS/cm)</th>
              <th>Chất lượng</th>
            </tr>
          </thead>
          <tbody>
            ${histories
            .map(
                (h) => `
              <tr>
                <td>${
                    h.recordAt
                        ? new Date(h.recordAt).toLocaleString("vi-VN")
                        : "-"
                }</td>
                <td>${h.soilMoisture != null ? h.soilMoisture : "-"}</td>
                <td>${h.soilTemperature != null ? h.soilTemperature : "-"}</td>
                <td>${h.soilPh != null ? h.soilPh : "-"}</td>
                <td>${h.soilEc != null ? h.soilEc : "-"}</td>
                <td>${this.getQualityBadge(h.quality)}</td>
              </tr>
            `
            )
            .join("")}
          </tbody>
        </table>
      </div>`;
    },

    getQualityBadge(quality) {
        const upperCaseQuality = quality.toUpperCase();
        const qualityMap = {
            GOOD: {text: "Tốt", color: "#087443", bg: "#d8f5e0"},
            WARNING: {text: "Cảnh báo", color: "#8a6d00", bg: "#fff3cd"},
            BAD: {text: "Kém", color: "#8a0033", bg: "#fde2e7"},
        };
        const q = qualityMap[upperCaseQuality] || {
            text: quality || "-",
            color: "#666",
            bg: "#eee",
        };
        return `<span style="color:${q.color};background-color:${q.bg}" class="px-3 py-1 fw-bold rounded-5">${q.text}</span>`;
    },
};

// Modal Handlers
const ModalHandlers = {
    openCreateUserModal(userModal, table) {
        const formHtml = this.buildCreateUserForm();
        userModal.open({
            title: "Tạo mới người dùng",
            body: formHtml,
        });

        this.attachCreateFormEvents(userModal, table);
    },

    buildCreateUserForm() {
        return `
      <form id="createUserForm">
        <div class="mb-3">
          <label for="username" class="form-label">Tên đăng nhập</label>
          <input type="text" class="form-control" id="username" name="username" required>
        </div>
        <div class="mb-3">
          <label for="password" class="form-label">Mật khẩu</label>
          <input type="password" class="form-control" id="password" name="password" required>
        </div>
        <div class="mb-3">
          <label for="fullName" class="form-label">Họ và tên</label>
          <input type="text" class="form-control" id="fullName" name="fullName" required>
        </div>
        <div class="mb-3">
          <label for="email" class="form-label">Email</label>
          <input type="email" class="form-control" id="email" name="email">
        </div>
        <div class="mb-3">
          <label for="phone" class="form-label">Số điện thoại</label>
          <input type="text" class="form-control" id="phone" name="phone" required>
        </div>
        <div class="mb-3">
          <label for="roleId" class="form-label">Quyền hạn</label>
          <select name="roleId" class="form-select" id="roleId">
            <option value="1">Quản trị viên</option>
            <option value="0">Người dùng</option>
          </select>
        </div>
        <div class="d-flex justify-content-end">
          <button type="button" class="btn btn-secondary me-2" data-bs-dismiss="modal">Hủy</button>
          <button type="submit" class="btn btn-primary">Lưu</button>
        </div>
      </form>`;
    },

    attachCreateFormEvents(userModal, table) {
        const form = document.getElementById("createUserForm");
        form.addEventListener("submit", async (e) => {
            e.preventDefault();

            const formData = new FormData(form);
            const data = Object.fromEntries(formData.entries());

            const userRequestDto = {
                ...data,
                roleId: Number(data.roleId),
                hoVaTen: data.fullName,
                phoneNumber: data.phone,
            };

            try {
                const resp = await App.api.post(App.API.USERS.ROOT(), userRequestDto);
                console.log(resp);
                if (!resp) {
                    Toast.error("Đã có lỗi khi tạo người dùng!");
                    return;
                }

                Toast.success("Tạo người dùng thành công!");
                table.loadData();
                userModal.close();
                userModal.clearContent();
            } catch (err) {
                const mess =
                    err?.response?.data?.message || "Có lỗi xảy ra khi tạo người dùng";
                console.error("Create user error:", err);
                Toast.error(mess);
            }
        });
    },
};

// Main Application Logic
document.addEventListener("DOMContentLoaded", () => {
    const detailPanel = new DetailPanel({
        wrapperId: "master-detail-wrapper",
        masterId: "masterPanel",
    });

    const userModal = new CustomModal({
        modalId: "customModal",
        contentId: "customModalContent",
        width: "70vw",
    });

    const table = new CustomTable({
        ...tableConfig,
        containerId: "userTableContainer",
        pageSize: 10,
        onEdit: async (user) => UserDetail.openEditPanel(detailPanel, user),
        onDelete: async (user) => {
            try {
                const res = await App.api.delete(App.API.USERS.BY_ID(user.userId));
                if (!res) {
                    Toast.error("Xóa thất bại!");
                    return;
                }
                Toast.success("Xóa người dùng thành công!");
                table.loadData();
            } catch (error) {
                console.error("Delete error:", error);
                Toast.error(
                    error.response.data.message || "Có lỗi xảy ra khi xóa người dùng!"
                );
            }
        },
    });

    // CRITICAL: Set table and modal instances
    UserDetail.setTableInstance(table);
    UserDetail.setModalInstance(userModal);

    // Button tạo mới
    document
        .getElementById("btnCreateUser")
        .addEventListener("click", () =>
            ModalHandlers.openCreateUserModal(userModal, table)
        );

    // Search & filters...
    const search = new SearchInput({
        containerId: "search-container",
        onChange: (values) => {
            currentFilters = {};
            if (values.codeIotUserSearch?.trim())
                currentFilters.codeIotUser = values.codeIotUserSearch.trim();
            if (values.usernameSearch?.trim())
                currentFilters.username = values.usernameSearch.trim();
            if (values.emailSearch?.trim())
                currentFilters.email = values.emailSearch.trim();
            if (values.phoneNumberSearch?.trim())
                currentFilters.phoneNumber = values.phoneNumberSearch.trim();
            if (values.roleFilter) currentFilters.roleId = values.roleFilter;
            if (values.statusFilter) currentFilters.isActive = values.statusFilter;

            table.loadData(1);
        },
        onEnter: () => table.loadData(1),
    });

    search.addTextInput({
        id: "codeIotUserSearch",
        placeholder: "Mã người dùng",
    });
    search.addTextInput({id: "usernameSearch", placeholder: "Tên đăng nhập"});
    search.addTextInput({id: "emailSearch", placeholder: "Email"});
    search.addTextInput({
        id: "phoneNumberSearch",
        placeholder: "Số điện thoại",
    });
    search.addSelect({
        id: "roleFilter",
        label: "Quyền hạn",
        options: [
            {value: "", label: "Tất cả"},
            {value: "1", label: "Quản trị viên"},
            {value: "0", label: "Người dùng"},
        ],
    });
    search.addSelect({
        id: "statusFilter",
        label: "Trạng thái",
        options: [
            {value: "", label: "Tất cả"},
            {value: "true", label: "Hoạt động"},
            {value: "false", label: "Tạm khóa"},
        ],
    });
    search.addResetButton({className: "ms-2"});

    // If role is USER, hide "createBtn" + "search"
    const loggedUserIotLand = JSON.parse(
        localStorage.getItem("loggedUserIotLand")
    );
    if (loggedUserIotLand.roleName === "ROLE_USER") {
        document.getElementById("btnCreateUser").style.display = "none";
        document.getElementById("search-container").style.display = "none";
    }

    // Load data
    table.loadData();
});
