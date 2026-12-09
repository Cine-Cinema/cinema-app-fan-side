const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

// Get the response data
async function getResponseData(response) {
    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get("content-type");

    if (contentType && contentType.includes("application/json")) {
        return response.json();
    }

    return response.text();
}

// Shared refresh request to prevent multiple simultaneous refreshes
let refreshPromise = null;

// Refresh the access token
async function refreshAccessToken() {

    if (!refreshPromise) {
        refreshPromise = performTokenRefresh().finally(() => {
            refreshPromise = null;
        });
    }

    return refreshPromise;
}

async function performTokenRefresh() {

    const refreshToken = sessionStorage.getItem("refreshToken");

    if (!refreshToken) {
        return false;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/api/auth/refresh`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify({
                refreshToken: refreshToken,
            }),
        });

        if (!response.ok) {
            sessionStorage.removeItem("token");
            sessionStorage.removeItem("refreshToken");
            return false;
        }

        const data = await response.json();

        sessionStorage.setItem("token", data.token);
        sessionStorage.setItem("refreshToken", data.refreshToken);

        return true;

    } catch{
        return false;
    }
}

async function apiRequest(endpoint, options = {}, retry = true) {

    const token = sessionStorage.getItem("token");

    const headers = {
        "Content-Type": "application/json",
        ...options.headers,
    };

    // Attach JWT token if available
    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers,
    });

    // If access token expired, try refreshing it
    if (
        response.status === 401 &&
        retry &&
        !endpoint.startsWith("/api/auth/")
    ) {
        const refreshed = await refreshAccessToken();

        if (refreshed) {
            // Retry the original request with the new access token
            return apiRequest(endpoint, options, false);
        }
    }

    // Handle unsuccessful responses
    if (!response.ok) {

        const errorData = await response.json().catch(() => null);

        const errorMessage =
            errorData?.message ||
            errorData?.detail ||
            (
                endpoint === "/api/auth/verify-otp" && response.status === 400
                    ? "Incorrect OTP. Please try again."
                    : `Request failed: ${response.status}`
            );

        throw new Error(errorMessage);
    }

    return getResponseData(response);
}

export default apiRequest;