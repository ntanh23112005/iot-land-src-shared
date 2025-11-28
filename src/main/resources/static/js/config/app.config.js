export const App = {
  API: {
    BASE: "/api/v1", // chỉ cần đổi version ở đây
    USERS: {
      ROOT: () => `/users`,
      BY_ID: (id) => `/users/${id}`,
      GET_USERS: () => App.API.USERS.ROOT(),
      FIND_BY_USERNAME: (username) => `/users/username/${username}`,
      GET_LANDPLOTS_BY_USER: (userId) => `/users/${userId}/landplots`,
      GET_DOMAINS_BY_USER: (userId) => `/users/${userId}/domains`,
    },
    DOMAINS: {
      ROOT: () => `/domains`,
      BY_ID: (id) => `/domains/${id}`,
      FIND_NEW_DOMAIN: (id) => `/domains/newDomain`,
      FIND_BY_PHONE: (phone) => `/domains/${phone}/users`,
      GET_SENSORS_BY_DOMAINS: (domainId) => `/domains/${domainId}/sensors`,
      // BY_USER: () => `/domains/user`
    },
    LANDPLOTS: {
      ROOT: () => `/landplots`,
      BY_ID: (id) => `/landplots/${id}`,

      GET_LANDPLOTS_PAGED: (page = 1, size = 10) =>
        `${App.API.LANDPLOTS.ROOT()}?page=${page}&size=${size}`,
      GET_DOMAIN_BY_ID: (id) => `/landplots/get-domain/${id}`,
    },

    SENSORS: {
      ROOT: () => `/sensors`,
      BY_ID: (id) => `/sensors/${id}`,
      BY_PHONE: (phone) => `/sensors/${phone}/users`,
      WITH_DETAILS: () => `/sensors/with-details`,
      WITH_DOMAIN: (id) => `/sensors/${id}/domain`,
      WITH_DOMAIN_AND_LANDPLOT: (id) => `/sensors/${id}/domain_and_landplot`,
    },

    SENSOR_HISTORIES: {
      ROOT: () => `/sensor-history`,
      BY_ID: (id) => `/sensor-history/${id}`,
      GET_SENSOR_HISTORIES_PAGED: (page = 1, size = 10) =>
        `${App.API.SENSOR_HISTORIES.ROOT()}?page=${page}&size=${size}`,
    },

    // Ví dụ thêm module mới:
    // PRODUCTS: {
    //     ROOT: () => `/products`,
    //     BY_ID: (id) => `/products/${id}`
    // }
  },

  getAuthHeader: function () {
    // Lấy token từ localStorage hoặc cookie
    const token =
      localStorage.getItem("accessToken") ||
      document.cookie.replace(
        /(?:(?:^|.*;\s*)accessToken\s*=\s*([^;]*).*$)|^.*$/,
        "$1"
      );
    return token ? { Authorization: `Bearer ${token}` } : {};
  },
};

// Tạo axios instance với baseURL = App.API.BASE
App.api = axios.create({
  baseURL: App.API.BASE,
});

// Thêm interceptor để tự động gắn Authorization header
App.api.interceptors.request.use(
  (config) => {
    config.headers = {
      ...config.headers,
      ...App.getAuthHeader(),
    };
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor (debug/log)
App.api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.error("API Error:", error.response?.data || error.message);
    return Promise.reject(error);
  }
);
