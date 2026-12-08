import apiRequest from "./api";

export async function sendChatMessage(message) {

    const response = await apiRequest("/api/chatbot", {
        method: "POST",
        body: JSON.stringify({
            message: message
        })
    });

    return response.reply;
}