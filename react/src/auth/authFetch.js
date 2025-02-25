export const authFetch = async (url, options = {}) => {
  const token = localStorage.getItem("token");

  if (!token) {
    return new Response(JSON.stringify({ message: "No token found" }), {
      status: 401,
    });
  }

  const headers = {
    ...options.headers,
    "Authorization": `Bearer ${token}`,
    "Content-Type": "application/json",
  };

  return fetch(url, { ...options, headers });
};
