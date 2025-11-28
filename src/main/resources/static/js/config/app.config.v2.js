/**
 * App Configuration for API V2
 * Separate config to avoid conflicts with V1
 */

export const AppV2 = {
  API: {
    BASE: "/api/v2",

    DOMAINS: {
      ROOT: () => `/domains`,
      BY_ID: (id) => `/domains/${id}`,
      LIST: (params) => `/domains?${params}`,
      CREATE: () => `/domains`,
      UPDATE: (id) => `/domains/${id}`,
      UPDATE_PLOT: (id) => `/domains/${id}/plot`,
      DELETE: (id) => `/domains/${id}`,
      SEARCH_USER: (phone) => `/domains/users/search?phone=${phone}`,
      GET_SENSORS: (id) => `/domains/${id}/sensors`,
    },

    SENSORS: {
      ROOT: () => `/sensors`,
      BY_ID: (id) => `/sensors/${id}`,
    },
  },

  getAuthHeader: function () {
    const token =
      localStorage.getItem("accessToken") ||
      document.cookie.replace(
        /(?:(?:^|.*;\s*)accessToken\s*=\s*([^;]*).*$)|^.*$/,
        "$1"
      );
    return token ? { Authorization: `Bearer ${token}` } : {};
  },
};

// Create axios instance for V2 with baseURL
AppV2.api = axios.create({
  baseURL: AppV2.API.BASE,
});

// Request interceptor - auto attach Authorization header
AppV2.api.interceptors.request.use(
  (config) => {
    config.headers = {
      ...config.headers,
      ...AppV2.getAuthHeader(),
    };
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor
AppV2.api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.error("API V2 Error:", error.response?.data || error.message);
    return Promise.reject(error);
  }
);
