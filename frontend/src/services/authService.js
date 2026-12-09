import apiRequest from "./api";

// Login an existing fan
export async function login(email, password) {

    const response = await apiRequest("/api/auth/login", {
        method: "POST",

        body: JSON.stringify({
            email,
            password,
        }),
    });

    // Save JWT token after successful login
    sessionStorage.setItem("token", response.token);

    // Save refresh token
    sessionStorage.setItem("refreshToken", response.refreshToken);

    // Save logged-in user's details
    sessionStorage.setItem("user", JSON.stringify({
        fullName: response.fullName,
        email: response.email,
    }));

    return response;
}

// Send registration OTP
export async function registerFan(fullName, email, password, phone) {
    return await apiRequest("/api/auth/send-otp", {
        method: "POST",
        body: JSON.stringify({ fullName, email, password, phone }),
    });
}

// Verify registration OTP
export async function verifyRegistrationOtp(email, otp) {
    return await apiRequest("/api/auth/verify-otp", {
        method: "POST",
        body: JSON.stringify({ email, otp }),
    });
}

// Resend registration OTP
export async function resendRegistrationOtp(email) {
    return await apiRequest("/api/auth/resend-otp", {
        method: "POST",
        body: JSON.stringify({ email }),
    });
}

// Send password reset link
export async function forgotPassword(email) {

    return await apiRequest("/api/auth/forgot-password", {
        method: "POST",
        body: JSON.stringify({ email }),
    });
}

// Reset password using email link token
export async function resetPassword(token, newPassword) {

    return await apiRequest("/api/auth/reset-password", {
        method: "POST",
        body: JSON.stringify({
            token,
            newPassword,
        }),
    });
}

// Logout fan
export async function logout() {

    const refreshToken = sessionStorage.getItem("refreshToken");

    try {
        if (refreshToken) {
            await apiRequest("/api/auth/logout", {
                method: "POST",
                body: JSON.stringify({ refreshToken }),
            });
        }
    } finally {
        // Clear locally stored authentication data
        sessionStorage.removeItem("token");
        sessionStorage.removeItem("refreshToken");
        sessionStorage.removeItem("user");

        // Clear chatbot conversation
        window.dispatchEvent(new Event("chatbot-reset"));
    }
}

// Check whether user is logged in
export function isLoggedIn() {
    return Boolean(sessionStorage.getItem("token"));
}