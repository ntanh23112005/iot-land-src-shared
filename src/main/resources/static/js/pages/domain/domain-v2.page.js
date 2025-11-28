/**
 * QUẢN LÝ DOMAINS V2
 * Flow mới:
 * 1. Tạo domain qua Modal (chỉ cần name, description, userId)
 * 2. Sau khi tạo xong -> Mở Detail Panel để cập nhật thông tin
 * 3. Detail Panel cho phép sửa cả domain info và plot info
 */

import { CustomTable } from "/js/components/table.js";
import { DetailPanel } from "/js/components/detail.panel.js";
import { Toast } from "/js/components/toast.js";
import { SearchInput } from "/js/components/search.input.js";
import { CustomModal } from "/js/components/modal.js";
import { AppV2 } from "/js/config/app.config.v2.js";
import { App } from "/js/config/app.config.js";
import { SensorChartComponent } from "/js/components/sensor-chart.component.js";

let currentFilters = {};
let debounceTimer = null;
let customModal = null;
let chartModal = null;

// Utility Functions
const Utils = {
  d: (key) => (_, row) => row.domain?.[key] || "-",
  u: (key) => (_, row) => row.user?.[key] || "-",
  statusBadge: (status) => {
    return status
      ? `<span style="color:#087443;background:#d8f5e0" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Hoạt động</span>`
      : `<span style="color:#8a0033;background:#fde2e7" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Ngừng hoạt động</span>`;
  },

  metric(label, value) {
    return `
      <div class="col">
        <div class="p-3 rounded-3 border" style="background:#f9f5f1">
          <div class="text-uppercase small mb-1" style="color:#7a6a58">${label}</div>
          <div class="fw-semibold">${value}</div>
        </div>
      </div>`;
  },

  safeNum(v) {
    return v == null || v === "" ? "-" : v;
  },

  getQualityText(quality) {
    const qualityMap = { GOOD: "Tốt", WARNING: "Cảnh báo", BAD: "Kém" };
    return qualityMap[quality] || quality || "-";
  },
};

// Table Configuration
const tableConfig = {
  columns: [
    {
      key: "codeIotDomain",
      label: "Mã máy chủ",
      render: Utils.d("codeIotDomain"),
    },
    { key: "name", label: "Tên máy chủ", render: Utils.d("name") },
    { key: "description", label: "Mô tả", render: Utils.d("description") },
    {
      key: "phoneNumber",
      label: "Số điện thoại",
      render: Utils.u("phoneNumber"),
    },
    {
      key: "plotName",
      label: "Tên mảnh đất",
      render: Utils.d("plotName"),
    },
    {
      key: "plotArea",
      label: "Diện tích (m²)",
      render: (_, row) =>
        row.domain?.plotArea ? row.domain.plotArea.toLocaleString() : "-",
    },
    {
      key: "plotLocation",
      label: "Tọa độ",
      render: (_, row) => {
        const lat = row.domain?.plotLatitude;
        const lng = row.domain?.plotLongitude;
        return lat && lng ? `${lat}, ${lng}` : "-";
      },
    },
  ],

  async fetchData(page, size) {
    try {
      const params = new URLSearchParams({
        page,
        size,
        ...currentFilters,
      }).toString();
      const res = await AppV2.api.get(AppV2.API.DOMAINS.LIST(params));

      return res.data?.success && res.data.data
        ? {
            content: res.data.data.content,
            totalElements: res.data.data.totalElements,
          }
        : { content: [], totalElements: 0 };
    } catch (error) {
      console.error("Error fetching domains:", error);
      Toast.error("Không thể tải dữ liệu máy chủ");
      return { content: [], totalElements: 0 };
    }
  },
};

// Modal Manager
const ModalManager = {
  /**
   * Tìm kiếm user theo số điện thoại (helper method)
   */
  async searchUserByPhone(phoneInput, userNameLabel, userIdInput) {
    const phone = phoneInput.value.trim();
    if (!phone || phone.length < 9) {
      userNameLabel.textContent = "";
      userIdInput.value = "";
      return;
    }

    try {
      const res = await AppV2.api.get(AppV2.API.DOMAINS.SEARCH_USER(phone));
      if (res.data?.success && res.data.data) {
        const user = res.data.data;
        userNameLabel.textContent = `✓ Tìm thấy: ${user.hoVaTen} (${user.username})`;
        userNameLabel.style.color = "#087443";
        userIdInput.value = user.userId;
      } else {
        userNameLabel.textContent = "✗ Không tìm thấy người dùng";
        userNameLabel.style.color = "#dc3545";
        userIdInput.value = "";
      }
    } catch (error) {
      console.error("Error searching user:", error);
      userNameLabel.textContent = "✗ Lỗi khi tìm kiếm";
      userNameLabel.style.color = "#dc3545";
      userIdInput.value = "";
    }
  },

  /**
   * Tạo và hiển thị modal tạo domain (sử dụng CustomModal có sẵn)
   */
  showCreateModal(onSuccess) {
    const modalHtml = `
      <form id="createDomainForm">
        <div class="mb-3">
          <label class="form-label">Tên máy chủ <span class="text-danger">*</span></label>
          <input type="text" name="name" class="form-control" required>
        </div>

        <div class="mb-3">
          <label class="form-label">Mô tả</label>
          <textarea name="description" class="form-control" rows="3"></textarea>
        </div>

        <div class="mb-3">
          <label class="form-label">Số điện thoại người dùng <span class="text-danger">*</span></label>
          <input type="text" id="phoneInput" name="phone" class="form-control" 
                 placeholder="Nhập để tìm kiếm người dùng" required>
          <small class="text-muted">Nhấn Enter hoặc đợi 1 giây để tìm kiếm</small>
        </div>

        <div class="mb-3">
          <label id="userNameLabel" class="form-label text-muted"></label>
          <input type="hidden" id="userIdInput" name="userId" required>
        </div>

        <div class="d-flex justify-content-end gap-2">
          <button type="button" class="btn btn-secondary" id="cancelCreateBtn">Hủy</button>
          <button type="submit" class="btn btn-success" id="submitCreateBtn">Tạo</button>
        </div>
      </form>`;

    customModal.open({
      title: "Tạo mới máy chủ",
      body: modalHtml,
    });

    this.attachCreateModalEvents(onSuccess);
  },

  /**
   * Attach events cho modal tạo domain
   */
  attachCreateModalEvents(onSuccess) {
    const form = document.getElementById("createDomainForm");
    const phoneInput = document.getElementById("phoneInput");
    const userNameLabel = document.getElementById("userNameLabel");
    const userIdInput = document.getElementById("userIdInput");
    const submitBtn = document.getElementById("submitCreateBtn");
    const cancelBtn = document.getElementById("cancelCreateBtn");

    // Auto-fill phone và readonly nếu là ROLE_USER
    const loggedUserIotLand = JSON.parse(
      localStorage.getItem("loggedUserIotLand")
    );
    if (loggedUserIotLand && loggedUserIotLand.roleName === "ROLE_USER") {
      phoneInput.value = loggedUserIotLand.phoneNumber || "";
      phoneInput.readOnly = true;
      phoneInput.style.backgroundColor = "#f0f0f0";

      // Tự động search user để hiển thị thông tin
      if (phoneInput.value.trim()) {
        setTimeout(
          () => this.searchUserByPhone(phoneInput, userNameLabel, userIdInput),
          300
        );
      }
    }

    // Cancel button
    cancelBtn.onclick = () => customModal.close();

    // Phone search logic
    const searchUser = () =>
      this.searchUserByPhone(phoneInput, userNameLabel, userIdInput);

    // Debounce search (chỉ khi không readonly)
    phoneInput.addEventListener("input", () => {
      if (!phoneInput.readOnly) {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(searchUser, 1000);
      }
    });

    // Enter key to search
    phoneInput.addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        clearTimeout(debounceTimer);
        searchUser();
      }
    });

    // Submit form
    form.onsubmit = async (e) => {
      e.preventDefault();

      const formData = new FormData(form);
      const data = {
        name: formData.get("name"),
        description: formData.get("description"),
        userId: parseInt(formData.get("userId"), 10),
      };

      if (!data.userId) {
        Toast.error("Vui lòng chọn người dùng");
        return;
      }

      try {
        submitBtn.disabled = true;
        submitBtn.textContent = "Đang tạo...";

        const res = await AppV2.api.post(AppV2.API.DOMAINS.CREATE(), data);

        if (res.data?.success && res.data.data) {
          Toast.success("Tạo domain thành công");
          customModal.close();

          // Callback with created domain
          if (onSuccess) onSuccess(res.data.data);
        } else {
          Toast.error(res.data?.message || "Tạo domain thất bại");
        }
      } catch (error) {
        console.error("Error creating domain:", error);
        Toast.error("Lỗi khi tạo domain");
      } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = "Tạo";
      }
    };
  },
};

// Domain Detail Panel
const DomainDetail = {
  currentActiveTab: "tech", // Default tab

  /**
   * Render sensors table
   */
  renderSensorsTable(sensors) {
    if (!sensors || sensors.length === 0) {
      return `
        <div class="table-wrapper">
          <table class="custom-table">
            <thead>
              <tr>
                <th>Mã</th>
                <th>Ngày lắp đặt</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td colspan="4" class="text-center" style="font-style: italic; color: #a68a72;">
                  Chưa có cảm biến
                </td>
              </tr>
            </tbody>
          </table>
        </div>`;
    }

    return `
      <div class="table-wrapper">
        <table class="custom-table">
          <thead>
            <tr>
              <th>Mã</th>
              <th>Ngày lắp đặt</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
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
                <td>${Utils.statusBadge(s.status)}</td>
                <td class="td-action">
                  <button class="btn btn-info-circle btnViewSensorHistory" data-sensor-id="${
                    s.sensorId
                  }" data-sensor-code="${s.sensorCode}" title="Xem lịch sử">
                    <i class="bi bi-clock-history"></i>
                  </button>
                </td>
              </tr>`
              )
              .join("")}
          </tbody>
        </table>
      </div>`;
  },

  /**
   * Mở detail panel với form sửa domain + plot info
   */
  async openDetailPanel(detailPanel, domainId, table) {
    try {
      // Fetch domain details
      const res = await AppV2.api.get(AppV2.API.DOMAINS.BY_ID(domainId));
      if (!res.data?.success || !res.data.data) {
        Toast.error("Không thể tải thông tin domain");
        return;
      }

      const { domain = {}, user = {} } = res.data.data;

      // Fetch sensors
      let sensors = [];
      try {
        const sensorRes = await AppV2.api.get(
          AppV2.API.DOMAINS.GET_SENSORS(domainId)
        );
        if (sensorRes.data?.success && sensorRes.data.data) {
          sensors = sensorRes.data.data;
        }
      } catch (error) {
        console.error("Error fetching sensors:", error);
      }

      const html = `
        <form id="editDomainForm">
          <input type="hidden" name="userId" value="${domain.userId || ""}">
          <input type="hidden" name="codeIotDomain" value="${
            domain.codeIotDomain || ""
          }">

          <!-- Card: Thông tin máy chủ -->
          <div class="info-card mb-4">
            <div class="info-card-header">
              <i class="bi bi-database-fill"></i>
              <span>Thông tin máy chủ</span>
            </div>
            <div class="info-card-body">
              <div class="row g-3">
                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-upc-scan"></i> Mã máy chủ
                    </label>
                    <input type="text" class="form-control-custom" value="${
                      domain.codeIotDomain || ""
                    }" readonly>
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-tag-fill"></i> Tên máy chủ <span class="text-danger">*</span>
                    </label>
                    <input type="text" name="name" class="form-control-custom" value="${
                      domain.name || ""
                    }" required placeholder="Nhập tên máy chủ">
                  </div>
                </div>

                <div class="col-md-12">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-person-badge"></i> Người dùng
                    </label>
                    <input type="text" class="form-control-custom" value="${
                      user.hoVaTen || "-"
                    } (${user.username || "-"})" readonly>
                  </div>
                </div>

                <div class="col-md-12">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-text-left"></i> Mô tả
                    </label>
                    <textarea name="description" class="form-control-custom" rows="3" 
                              placeholder="Nhập mô tả cho máy chủ...">${
                                domain.description || ""
                              }</textarea>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Card: Thông tin mảnh đất -->
          <div class="info-card mb-4">
            <div class="info-card-header">
              <i class="bi bi-geo-alt-fill"></i>
              <span>Thông tin mảnh đất</span>
            </div>
            <div class="info-card-body">
              <div class="row g-3">
                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-map"></i> Tên mảnh đất
                    </label>
                    <input type="text" name="plotName" class="form-control-custom" 
                           value="${
                             domain.plotName || ""
                           }" placeholder="VD: Vườn A, Khu B...">
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-rulers"></i> Diện tích (m²)
                    </label>
                    <input type="number" name="plotArea" class="form-control-custom" 
                           value="${
                             domain.plotArea || ""
                           }" placeholder="VD: 1000" step="0.01">
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-compass"></i> Vĩ độ (Latitude)
                    </label>
                    <input type="number" name="plotLatitude" class="form-control-custom" 
                           value="${
                             domain.plotLatitude || ""
                           }" placeholder="VD: 10.762622" step="any">
                  </div>
                </div>

                <div class="col-md-6">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-compass-fill"></i> Kinh độ (Longitude)
                    </label>
                    <input type="number" name="plotLongitude" class="form-control-custom" 
                           value="${
                             domain.plotLongitude || ""
                           }" placeholder="VD: 106.660172" step="any">
                  </div>
                </div>

                <div class="col-md-12">
                  <div class="form-group-custom">
                    <label class="form-label-custom">
                      <i class="bi bi-pin-map-fill"></i> Mô tả vị trí
                    </label>
                    <textarea name="plotDescription" class="form-control-custom" rows="3" 
                              placeholder="Mô tả chi tiết về vị trí...">${
                                domain.plotDescription || ""
                              }</textarea>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="d-flex justify-content-end gap-2 mb-4">
            <button type="button" class="btn btn-secondary" id="closePanelBtn">
              <i class="bi bi-x-circle"></i> Đóng
            </button>
            <button type="submit" class="btn btn-success">
              <i class="bi bi-check-circle"></i> Lưu thay đổi
            </button>
          </div>
        </form>

        <!-- Card: Danh sách cảm biến -->
        <div class="info-card">
          <div class="info-card-header">
            <i class="bi bi-robot"></i>
            <span>Danh sách cảm biến (${sensors.length})</span>
          </div>
          <div class="info-card-body">
            ${this.renderSensorsTable(sensors)}
          </div>
        </div>`;

      const panel = detailPanel.setContent({
        header: `Chi tiết máy chủ: ${domain.name}`,
        body: html,
      });

      this.attachDetailEvents(panel, detailPanel, domain, table);
    } catch (error) {
      console.error("Error opening detail panel:", error);
      Toast.error("Lỗi khi tải thông tin domain");
    }
  },

  /**
   * Attach events cho detail panel
   */
  attachDetailEvents(panel, detailPanel, domain, table) {
    // Update domain form (full update với cả basic info và plot info)
    panel.querySelector("#editDomainForm").onsubmit = async (e) => {
      e.preventDefault();
      const formData = new FormData(e.target);

      const data = {
        name: formData.get("name"),
        description: formData.get("description"),
        userId: parseInt(formData.get("userId"), 10),
        codeIotDomain: formData.get("codeIotDomain"),
        plotName: formData.get("plotName") || null,
        plotArea: formData.get("plotArea")
          ? parseFloat(formData.get("plotArea"))
          : null,
        plotLatitude: formData.get("plotLatitude")
          ? parseFloat(formData.get("plotLatitude"))
          : null,
        plotLongitude: formData.get("plotLongitude")
          ? parseFloat(formData.get("plotLongitude"))
          : null,
        plotDescription: formData.get("plotDescription") || null,
      };

      try {
        const res = await AppV2.api.put(
          AppV2.API.DOMAINS.UPDATE(domain.domainId),
          data
        );

        if (res.data?.success) {
          Toast.success("Cập nhật domain thành công");
          table.loadData();

          // Reload panel with updated data
          detailPanel.close(panel);
          this.openDetailPanel(detailPanel, domain.domainId, table);
        } else {
          Toast.error(res.data?.message || "Cập nhật thất bại");
        }
      } catch (error) {
        console.error("Error updating domain:", error);
        Toast.error("Lỗi khi cập nhật domain");
      }
    };

    // Close button
    panel.querySelector("#closePanelBtn").onclick = () => {
      detailPanel.close(panel);
    };

    // View sensor history buttons - Mở modal thay vì panel
    panel.querySelectorAll(".btnViewSensorHistory").forEach((btn) => {
      btn.addEventListener("click", async () => {
        const sensorId = parseInt(btn.dataset.sensorId, 10);
        const sensorCode = btn.dataset.sensorCode;
        await DomainDetail.openSensorHistoryModal(sensorId, sensorCode);
      });
    });
  },

  /**
   * Mở modal lịch sử sensor với tabs
   */
  async openSensorHistoryModal(sensorId, sensorCode) {
    try {
      // Fetch sensor histories
      const res = await App.api.get(`/sensor-history`, {
        params: {
          sensorId,
          page: 1,
          size: 100,
          sortOrder: "DESC",
        },
      });

      if (!res.data?.success || !res.data.data) {
        Toast.error("Không thể tải lịch sử cảm biến");
        return;
      }

      const histories = res.data.data.content || [];

      if (histories.length === 0) {
        Toast.info("Chưa có dữ liệu lịch sử cho cảm biến này");
        return;
      }

      const currentActiveTab = this.currentActiveTab;

      const html = `
        <ul class="nav nav-tabs modal-tabs-custom mb-3" role="tablist">
          <li class="nav-item" role="presentation">
            <button class="nav-link ${
              currentActiveTab === "tech" ? "active" : ""
            }" 
                    id="modal-tech-tab" data-bs-toggle="tab" data-bs-target="#modal-tech-content" 
                    type="button" role="tab">
              <i class="bi bi-cpu"></i> Thông số kỹ thuật
            </button>
          </li>
          <li class="nav-item" role="presentation">
            <button class="nav-link ${
              currentActiveTab === "env" ? "active" : ""
            }" 
                    id="modal-env-tab" data-bs-toggle="tab" data-bs-target="#modal-env-content" 
                    type="button" role="tab">
              <i class="bi bi-cloud-sun"></i> Môi trường
            </button>
          </li>
          <li class="nav-item" role="presentation">
            <button class="nav-link ${
              currentActiveTab === "chart" ? "active" : ""
            }" 
                    id="modal-chart-tab" data-bs-toggle="tab" data-bs-target="#modal-chart-content" 
                    type="button" role="tab">
              <i class="bi bi-graph-up"></i> Biểu đồ
            </button>
          </li>
        </ul>

        <div class="tab-content tab-content-custom">
          <!-- Tab: Thông số kỹ thuật - Card Grid -->
          <div class="tab-pane fade ${
            currentActiveTab === "tech" ? "show active" : ""
          }" 
               id="modal-tech-content" role="tabpanel">
            <div class="history-cards-grid">
              ${histories
                .map((h) => {
                  const qualityClass =
                    h.quality === "GOOD"
                      ? "quality-good"
                      : h.quality === "WARNING"
                      ? "quality-warning"
                      : "quality-bad";

                  return `
                    <div class="history-card">
                      <div class="history-card-header">
                        <div class="history-card-time">
                          <i class="bi bi-clock"></i> ${
                            h.recordAt
                              ? new Date(h.recordAt).toLocaleString("vi-VN")
                              : "-"
                          }
                        </div>
                        <span class="history-card-quality ${qualityClass}">
                          ${Utils.getQualityText(h.quality)}
                        </span>
                      </div>
                      <div class="history-card-metrics">
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-droplet-half"></i> Độ ẩm
                          </div>
                          <div class="metric-value">${Utils.safeNum(
                            h.soilMoisture
                          )}%</div>
                        </div>
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-thermometer-half"></i> Nhiệt độ
                          </div>
                          <div class="metric-value">${Utils.safeNum(
                            h.soilTemperature
                          )}°C</div>
                        </div>
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-water"></i> pH
                          </div>
                          <div class="metric-value highlight">${Utils.safeNum(
                            h.soilPh
                          )}</div>
                        </div>
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-lightning-charge"></i> EC
                          </div>
                          <div class="metric-value">${Utils.safeNum(
                            h.soilEc
                          )}</div>
                        </div>
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-flower1"></i> N
                          </div>
                          <div class="metric-value">${Utils.safeNum(
                            h.nito
                          )}</div>
                        </div>
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-flower2"></i> P
                          </div>
                          <div class="metric-value">${Utils.safeNum(
                            h.photpho
                          )}</div>
                        </div>
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-flower3"></i> K
                          </div>
                          <div class="metric-value">${Utils.safeNum(
                            h.kali
                          )}</div>
                        </div>
                        <div class="metric-item">
                          <div class="metric-label">
                            <i class="bi bi-battery-charging"></i> Pin
                          </div>
                          <div class="metric-value">${Utils.safeNum(
                            h.batteryLevel
                          )}%</div>
                        </div>
                      </div>
                    </div>`;
                })
                .join("")}
            </div>
          </div>

          <!-- Tab: Môi trường - Card Grid -->
          <div class="tab-pane fade ${
            currentActiveTab === "env" ? "show active" : ""
          }" 
               id="modal-env-content" role="tabpanel">
            <div class="history-cards-grid">
              ${histories
                .map(
                  (h) => `
                  <div class="history-card">
                    <div class="history-card-header">
                      <div class="history-card-time">
                        <i class="bi bi-clock"></i> ${
                          h.recordAt
                            ? new Date(h.recordAt).toLocaleString("vi-VN")
                            : "-"
                        }
                      </div>
                    </div>
                    <div class="history-card-metrics">
                      <div class="metric-item">
                        <div class="metric-label">
                          <i class="bi bi-thermometer-sun"></i> Nhiệt độ KK
                        </div>
                        <div class="metric-value highlight">${Utils.safeNum(
                          h.airTemperature
                        )}°C</div>
                      </div>
                      <div class="metric-item">
                        <div class="metric-label">
                          <i class="bi bi-moisture"></i> Độ ẩm KK
                        </div>
                        <div class="metric-value highlight">${Utils.safeNum(
                          h.airHumidity
                        )}%</div>
                      </div>
                    </div>
                  </div>`
                )
                .join("")}
            </div>
          </div>

          <!-- Tab: Biểu đồ -->
          <div class="tab-pane fade ${
            currentActiveTab === "chart" ? "show active" : ""
          }" 
               id="modal-chart-content" role="tabpanel">
            <div id="sensorChartContainerSmall"></div>
          </div>
        </div>`;

      customModal.open({
        title: `Lịch sử cảm biến: ${sensorCode}`,
        body: html,
      });

      // Attach events
      this.attachModalEvents(sensorId, histories);

      // Render chart nếu tab chart đang active
      if (currentActiveTab === "chart") {
        setTimeout(() => this.renderSmallChart(sensorId), 100);
      }
    } catch (error) {
      console.error("Error loading sensor history:", error);
      Toast.error("Lỗi khi tải lịch sử cảm biến");
    }
  },

  /**
   * Attach events cho modal
   */
  attachModalEvents(sensorId, histories) {
    // Tab switching - Save state và render chart khi cần
    document.querySelectorAll('[data-bs-toggle="tab"]').forEach((tab) => {
      tab.addEventListener("shown.bs.tab", (e) => {
        if (e.target.id === "modal-tech-tab") {
          this.currentActiveTab = "tech";
        } else if (e.target.id === "modal-env-tab") {
          this.currentActiveTab = "env";
        } else if (e.target.id === "modal-chart-tab") {
          this.currentActiveTab = "chart";
          // Render chart với SensorChartComponent
          setTimeout(() => this.renderSmallChart(sensorId), 100);
        }
      });
    });
  },

  /**
   * Render biểu đồ nhỏ trong modal
   */
  renderSmallChart(sensorId) {
    const container = document.getElementById("sensorChartContainerSmall");
    if (!container) {
      console.error("Chart container not found");
      return;
    }

    // Khởi tạo SensorChartComponent với sensorId và chartModal (global variable)
    // chartModal được khởi tạo trong DOMContentLoaded
    if (typeof chartModal === "undefined" || !chartModal) {
      console.error("chartModal is not initialized");
      return;
    }

    const chartComponent = new SensorChartComponent(
      "sensorChartContainerSmall",
      sensorId,
      chartModal
    );
    chartComponent.render();
  },
};

// Main Application Logic
document.addEventListener("DOMContentLoaded", () => {
  // Initialize Modals
  customModal = new CustomModal({
    modalId: "customModal",
    contentId: "customModalContent",
    width: "70vw",
  });

  chartModal = new CustomModal({
    modalId: "chartModal",
    contentId: "chartModalContent",
    width: "90vw",
  });

  // Initialize Components
  const detailPanel = new DetailPanel({
    wrapperId: "master-detail-wrapper",
    masterId: "masterPanel",
  });

  const table = new CustomTable({
    ...tableConfig,
    containerId: "domainTableContainer",
    pageSize: 10,

    onEdit: async (domainWithUser) => {
      await DomainDetail.openDetailPanel(
        detailPanel,
        domainWithUser.domain.domainId,
        table
      );
    },

    onDelete: async ({ domain }) => {
      if (!confirm(`Xác nhận xóa domain "${domain.name}"?`)) return;

      try {
        const res = await AppV2.api.delete(
          AppV2.API.DOMAINS.DELETE(domain.domainId)
        );
        if (res.data?.success) {
          Toast.success("Xóa domain thành công");
          table.loadData();
        } else {
          Toast.error(res.data?.message || "Xóa domain thất bại");
        }
      } catch (error) {
        console.error("Error deleting domain:", error);
        Toast.error("Lỗi khi xóa domain");
      }
    },
  });

  // Create Domain Button - Show Modal
  const btnCreate = document.getElementById("btnCreateDomain");
  if (btnCreate) {
    btnCreate.addEventListener("click", () => {
      ModalManager.showCreateModal((createdDomain) => {
        table.loadData();
        DomainDetail.openDetailPanel(
          detailPanel,
          createdDomain.domainId,
          table
        );
      });
    });
  }

  // Search Configuration
  const search = new SearchInput({
    containerId: "search-container",
    onChange: (values) => {
      currentFilters = {};
      if (values.searchDomain?.trim())
        currentFilters.searchDomain = values.searchDomain.trim();
      if (values.searchUserName?.trim())
        currentFilters.searchUserName = values.searchUserName.trim();
      if (values.searchUserPhone?.trim())
        currentFilters.searchUserPhone = values.searchUserPhone.trim();
      if (values.searchUserEmail?.trim())
        currentFilters.searchUserEmail = values.searchUserEmail.trim();
      table.loadData(1);
    },
    onEnter: () => table.loadData(1),
  });

  search.addTextInput({
    id: "searchDomain",
    placeholder: "Mã hoặc tên máy chủ",
  });
  search.addTextInput({
    id: "searchUserName",
    placeholder: "Mã hoặc tên người dùng",
  });
  search.addTextInput({ id: "searchUserPhone", placeholder: "Số điện thoại" });
  search.addTextInput({ id: "searchUserEmail", placeholder: "Email" });
  search.addResetButton({ className: "ms-2" });

  // Initial Load
  table.loadData();
});
