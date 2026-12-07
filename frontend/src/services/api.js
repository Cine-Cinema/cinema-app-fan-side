const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

async function apiRequest(endpoint, options = {}) {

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

    // Handle responses without a body
    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get("content-type");

    if (contentType && contentType.includes("application/json")) {
        return response.json();
    }

    return response.text();
}

export default apiRequest;