// src/utils/authFetch.js
export const authFetch = async (url, options = {}) => {
    const token = localStorage.getItem("token");
  
    const authHeaders = token
      ? {
          ...options.headers,
          Authorization: `Bearer ${token}`,
        }
      : options.headers;
  
    const response = await fetch(url, {
      ...options,
      headers: authHeaders,
    });
  
    if (response.status === 401) {
      // Token might be expired or invalid
      localStorage.removeItem("token");
      window.location.href = "/login";
    }
  
    return response;
  };
  