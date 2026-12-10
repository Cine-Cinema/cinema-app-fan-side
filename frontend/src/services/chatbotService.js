import apiRequest from "./api";

export async function sendChatMessage(message, history) {

    const response = await apiRequest("/api/chatbot", {
        method: "POST",
        body: JSON.stringify({
            message: message,
            history: history
        })
    });

    return response;
}

export async function clearBookingSession() {
    return await apiRequest("/api/chatbot/booking-session", {
        method: "DELETE"
    });
}