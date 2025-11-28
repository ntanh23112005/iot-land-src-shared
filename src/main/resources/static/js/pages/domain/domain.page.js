/**
 * QUẢN LÝ DOMAINS
 * File này xử lý toàn bộ chức năng CRUD cho domains
 * Components:
 * - DetailPanel: Panel chi tiết để edit
 * - CustomTable: Bảng dữ liệu với phân trang
 * - Toast: Thông báo popup
 * - SearchInput: Tìm kiếm nâng cao
 */

import { DetailPanel } from "/js/components/detail.panel.js";
import { CustomTable } from "/js/components/table.js";
import { App } from "/js/config/app.config.js";
import { Toast } from "/js/components/toast.js";
import { SearchInput } from "/js/components/search.input.js";

let currentFilters = {};
let debounceTimer = null;

// Utility Functions
const Utils = {
  /**
   * Helper để lấy giá trị từ domain object
   */
  d: (key) => (_, row) => row.domain?.[key] || "-",

  /**
   * Helper để lấy giá trị từ user object
   */
  u: (key) => (_, row) => row.user?.[key] || "-",

  /**
   * Format status badge
   */
  statusBadge: (status) => {
    return status
      ? `<span style="color:#087443;background:#d8f5e0" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Hoạt động</span>`
      : `<span style="color:#8a0033;background:#fde2e7" class="px-3 py-1 fw-bold rounded-5 d-inline-block text-center">Ngừng hoạt động</span>`;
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
      key: "codeIotUser",
      label: "Mã người dùng",
      render: Utils.u("codeIotUser"),
    },
    { key: "hoVaTen", label: "Tên người dùng", render: Utils.u("hoVaTen") },
    { key: "username", label: "Tên tài khoản", render: Utils.u("username") },
    {
      key: "phoneNumber",
      label: "Số điện thoại",
      render: Utils.u("phoneNumber"),
    },
    { key: "email", label: "Email", render: Utils.u("email") },
  ],

  async fetchData(page, size) {
    try {
      const params = new URLSearchParams({
        page,
        size,
        ...currentFilters,
      }).toString();

      const url = `${App.API.DOMAINS.ROOT()}?${params}`;
      console.log("Fetching URL:", url);

      const res = await App.api.get(url);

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

// Domain Detail Handlers
const DomainDetail = {
  /**
   * Render sensors table
   */
  renderSensorsTable(sensors, domainCode) {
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
                  <button class="btn btn-info-circle btnViewDetail" data-id="${
                    s.sensorCode
                  }" title="Xem chi tiết">
                    <i class="bi bi-info-circle"></i>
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
   * Open edit domain panel
   */
  async openEditPanel(detailPanel, domainWithUser, table) {
    if (detailPanel.panels.length > 0) {
      detailPanel.closeLast();
    }

    const { domain = {}, user = {} } = domainWithUser;

    // Fetch sensors for this domain
    let sensors = [];
    try {
      const resp = await App.api.get(
        App.API.DOMAINS.GET_SENSORS_BY_DOMAINS(domain.domainId)
      );
      if (resp.data?.success && resp.data.data) {
        sensors = resp.data.data || [];
      }
    } catch (error) {
      console.error("Error fetching sensors:", error);
      Toast.error("Không thể tải danh sách cảm biến");
    }

    const html = `
      <form id="editDomainForm">
        <input type="hidden" name="userId" value="${domain.userId || ""}">

        <div class="row">
          <!-- Cột trái -->
          <div class="col-md-6">
            <div class="mb-3">
              <label class="form-label">Mã máy chủ</label>
              <input type="text" name="codeIotDomain" class="form-control" value="${
                domain.codeIotDomain || ""
              }" readonly>
            </div>

            <div class="mb-3">
              <label class="form-label">Tên máy chủ</label>
              <input type="text" name="name" class="form-control" value="${
                domain.name || ""
              }" required>
            </div>
          </div>

          <!-- Cột phải -->
          <div class="col-md-6">
            <div class="mb-3">
              <label class="form-label">Mô tả</label>
              <input type="text" name="description" class="form-control" value="${
                domain.description || ""
              }">
            </div>

            <div class="mb-3">
              <label class="form-label">Tên người dùng</label>
              <input type="text" class="form-control" value="${
                user.hoVaTen || ""
              }" readonly>
            </div>
          </div>
        </div>

        <!-- Nút hành động -->
        <div class="d-flex justify-content-end mt-3 mb-3">
          <button type="submit" class="btn btn-primary me-2">Lưu</button>
          <button type="button" class="btn btn-secondary" id="cancelBtn">Hủy</button>
        </div>
      </form>

      <div class="d-flex align-items-center justify-content-between mb-2">
        <h5 class="m-0">Danh sách cảm biến</h5>
        <button class="btn btn-link btnViewListSensor" data-id="${
          domain.codeIotDomain
        }">
          Xem Thêm <i class="bi bi-arrow-right"></i>
        </button>
      </div>
      ${this.renderSensorsTable(sensors, domain.codeIotDomain)}`;

    const panel = detailPanel.setContent({
      header: "Cập nhật máy chủ",
      body: html,
    });

    this.attachEditEvents(panel, detailPanel, domain, table);
  },

  /**
   * Attach events for edit panel
   */
  attachEditEvents(panel, detailPanel, domain, table) {
    // Form submit
    panel.querySelector("#editDomainForm").onsubmit = async (e) => {
      e.preventDefault();
      const formData = Object.fromEntries(new FormData(e.target).entries());

      try {
        const res = await App.api.put(
          App.API.DOMAINS.BY_ID(domain.domainId),
          formData
        );

        if (res?.data?.success) {
          Toast.success("Cập nhật máy chủ thành công!");
          detailPanel.close(panel);
          table.loadData();
        } else {
          Toast.error(res?.data?.message || "Cập nhật thất bại!");
        }
      } catch (err) {
        console.error("Error updating domain:", err);
        const message =
          err?.response?.data?.message || "Có lỗi khi cập nhật máy chủ!";
        Toast.error(message);
      }
    };

    // Cancel button
    panel.querySelector("#cancelBtn").onclick = () => detailPanel.close(panel);

    // View sensor detail buttons
    panel.querySelectorAll(".btnViewDetail").forEach((btn) => {
      btn.addEventListener("click", () => {
        const sensorId = btn.dataset.id;
        localStorage.setItem("selectedId", sensorId);
        window.location.href = "/sensors";
      });
    });

    // View all sensors button
    panel.querySelectorAll(".btnViewListSensor").forEach((btn) => {
      btn.addEventListener("click", () => {
        const domainId = btn.dataset.id;
        localStorage.setItem("domainId", domainId);
        window.location.href = "/sensors";
      });
    });
  },

  /**
   * Open create domain panel
   */
  openCreatePanel(detailPanel, table) {
    const html = `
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
          <label class="form-label">Số điện thoại người dùng</label>
          <input type="text" id="phone" name="phone" class="form-control" placeholder="Nhập để tìm kiếm người dùng">
          <small class="text-muted">Nhấn Enter hoặc đợi 1 giây để tìm kiếm</small>
        </div>

        <div class="mb-3">
          <label id="userName" class="form-label" style="color: #6c757d;"></label>
          <input type="hidden" id="userId" name="userId">
        </div>

        <div class="d-flex justify-content-end mt-3 mb-2">
          <button type="submit" class="btn btn-primary me-2">Tạo</button>
          <button type="button" class="btn btn-secondary" id="cancelCreateBtn">Hủy</button>
        </div>
      </form>`;

    const panel = detailPanel.setContent({
      header: "Tạo mới máy chủ",
      body: html,
    });

    this.attachCreateEvents(panel, detailPanel, table);
  },

  /**
   * Attach events for create panel
   */
  attachCreateEvents(panel, detailPanel, table) {
    // Attach phone search first
    this.attachPhoneSearch(panel);

    // Form submit
    panel.querySelector("#createDomainForm").onsubmit = async (e) => {
      e.preventDefault();
      const formData = Object.fromEntries(new FormData(e.target).entries());
      formData.userId = parseInt(formData.userId, 10) || null;

      try {
        const res = await App.api.post(App.API.DOMAINS.ROOT(), formData);

        if (res?.data?.success) {
          Toast.success("Tạo máy chủ thành công!");
          detailPanel.close(panel);
          table.loadData();
        } else {
          Toast.error(res?.data?.message || "Tạo thất bại!");
        }
      } catch (err) {
        console.error("Error creating domain:", err);
        const message =
          err?.response?.data?.message || "Có lỗi khi tạo máy chủ!";
        Toast.error(message);
      }
    };

    // Cancel button
    panel.querySelector("#cancelCreateBtn").onclick = () =>
      detailPanel.close(panel);
  },

  /**
   * Attach phone search functionality
   */
  attachPhoneSearch(panel) {
    const phoneInput = panel.querySelector("#phone");
    const userNameLabel = panel.querySelector("#userName");
    const userIdInput = panel.querySelector("#userId");

    const setUserDisplay = (text, userId) => {
      userNameLabel.textContent = text;
      userIdInput.value = userId;
    };

    const searchUser = async () => {
      const phone = phoneInput.value.trim();
      if (!phone) {
        setUserDisplay("", "");
        return;
      }

      try {
        const res = await App.api.get(App.API.DOMAINS.FIND_BY_PHONE(phone));
        const user = res?.data?.data;

        if (user) {
          setUserDisplay(
            `Người dùng: ${user.hoVaTen} (${user.phoneNumber})`,
            user.userId
          );
        } else {
          setUserDisplay("Không tìm thấy người dùng", "");
          Toast.warning("Không tìm thấy người dùng với số điện thoại này");
        }
      } catch (err) {
        console.error("Error searching user:", err);
        setUserDisplay("Lỗi khi tìm kiếm", "");
        Toast.error("Không thể tìm kiếm người dùng");
      }
    };

    // Enter key
    phoneInput.addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        searchUser();
      }
    });

    // Debounce input
    phoneInput.addEventListener("input", () => {
      clearTimeout(debounceTimer);
      const value = phoneInput.value.trim();

      if (value) {
        debounceTimer = setTimeout(() => {
          searchUser();
        }, 1000);
      } else {
        setUserDisplay("", "");
      }
    });
  },
};

// Main Application Logic
document.addEventListener("DOMContentLoaded", () => {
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
      await DomainDetail.openEditPanel(detailPanel, domainWithUser, table);
    },

    onDelete: async ({ domain }) => {

      try {
        await App.api.delete(App.API.DOMAINS.BY_ID(domain?.domainId));
        Toast.success("Xóa máy chủ thành công!");
        table.loadData();
      } catch (error) {
        console.error("Error deleting domain:", error);
        const message =
          error?.response?.data?.message || "Không thể xóa máy chủ!";
        Toast.error(message);
      }
    },
  });

  // Create Domain Button
  const btnCreate = document.getElementById("btnCreateDomain");
  if (btnCreate) {
    btnCreate.addEventListener("click", () => {
      DomainDetail.openCreatePanel(detailPanel, table);
    });
  }

  // Search Configuration
  const search = new SearchInput({
    containerId: "search-container",
    onChange: (values) => {
      currentFilters = {};

      if (values.searchDomain?.trim()) {
        currentFilters.searchDomain = values.searchDomain.trim();
      }
      if (values.searchUserName?.trim()) {
        currentFilters.searchUserName = values.searchUserName.trim();
      }
      if (values.searchUserPhone?.trim()) {
        currentFilters.searchUserPhone = values.searchUserPhone.trim();
      }
      if (values.searchUserEmail?.trim()) {
        currentFilters.searchUserEmail = values.searchUserEmail.trim();
      }

      console.log("Current filters:", currentFilters);
      table.loadData(1);
    },
    onEnter: () => {
      console.log("Enter pressed, reloading table");
      table.loadData(1);
    },
  });

  // Add search inputs
  search.addTextInput({
    id: "searchDomain",
    placeholder: "Mã hoặc tên máy chủ",
  });
  search.addTextInput({
    id: "searchUserName",
    placeholder: "Mã hoặc tên người dùng",
  });
  search.addTextInput({
    id: "searchUserPhone",
    placeholder: "Số điện thoại",
  });
  search.addTextInput({
    id: "searchUserEmail",
    placeholder: "Email",
  });

  // Reset button
  search.addResetButton({
    className: "ms-2",
  });

  // Initial Load
  table.loadData();
});
