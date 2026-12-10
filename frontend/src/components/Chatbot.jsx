import { useEffect, useState } from "react";
import ReactMarkdown from "react-markdown";
import {
    sendChatMessage,
    clearBookingSession
} from "../services/chatbotService";
import "./Chatbot.css";

function Chatbot() {

    const [isOpen, setIsOpen] = useState(false);
    const [selectedOptions, setSelectedOptions] = useState({});
    const [messages, setMessages] = useState([
        {
            role: "assistant",
            content: "Hello! 👋 Welcome to Movio. I'm your Movio Assistant. How can I help you today?",
            type: "TEXT",
            data: {}
        }
    ]);

    const [input, setInput] = useState("");
    const [isLoading, setIsLoading] = useState(false);

    // Reset conversation when the user logs out.
    useEffect(() => {
        const resetChatbot = async () => {

            try {
                await clearBookingSession();
            } catch (error) {
                console.error(
                    "Could not clear booking session:",
                    error
                );
            }

            setMessages([
                {
                    role: "assistant",
                    content: "Hello! 👋 Welcome to Movio. I'm your Movio Assistant. How can I help you today?",
                    type: "TEXT",
                    data: {}
                }
            ]);
            setInput("");
            setSelectedOptions({});
        };

        window.addEventListener("chatbot-reset", resetChatbot);

        return () => {
            window.removeEventListener("chatbot-reset", resetChatbot);
        };

    }, []);

    // Clear the backend booking session when the page loads or refreshes.
    useEffect(() => {
        clearBookingSession().catch(error => {
            console.error(
                "Could not clear booking session:",
                error
            );
        });

    }, []);

    // Send user message or button selection to the backend.
    const handleSendMessage = async (
        selectedMessage = null,
        displayMessage = null
    ) => {

        const userMessage = (selectedMessage ?? input).trim();
        if (!userMessage || isLoading) {
            return;
        }

        // Display user's message.
        setMessages(previousMessages => [
            ...previousMessages,
            {
                role: "user",
                content: displayMessage || userMessage
            }
        ]);

        setInput("");
        setIsLoading(true);

        try {
            const history = messages.map(message => ({
                role: message.role,
                content: message.content
            }));

            const response = await sendChatMessage(
                userMessage,
                history
            );

            setMessages(previousMessages => [
                ...previousMessages,
                {
                    role: "assistant",
                    content: response.message,
                    type: response.type,
                    data: response.data || {}
                }
            ]);

        } catch (error) {
            setMessages(previousMessages => [
                ...previousMessages,
                {
                    role: "assistant",
                    content: error.message ||
                        "Sorry, something went wrong. Please try again."
                }
            ]);

        } finally {
            setIsLoading(false);
        }
    };

    // Send message when Enter is pressed.
    const handleKeyDown = (event) => {
        if (event.key === "Enter" && !event.shiftKey) {
            event.preventDefault();
            handleSendMessage();
        }
    };

    return (
        <div className="chatbot-container">
            {/* Floating assistant button */}
            <button
                className="chatbot-toggle"
                onClick={() => setIsOpen(!isOpen)}
                aria-label="Open Movio Assistant"
            >
                {isOpen ? "✕" : "💬"}
            </button>

            {/* Chat panel */}
            {isOpen && (
                <div className="chatbot-window">
                    {/* Header */}
                    <div className="chatbot-header">
                        <div>
                            <h3>Movio Assistant</h3>
                            <span>Online • Here to help</span>
                        </div>

                        <button
                            type="button"
                            onClick={() => setIsOpen(false)}
                            aria-label="Close chatbot"
                        >
                            ✕
                        </button>
                    </div>

                    {/* Messages */}
                    <div className="chatbot-messages">
                        {messages.map((message, index) => (
                            <div
                                key={index}
                                className={`chatbot-message ${message.role}`}
                            >

                                {message.role === "assistant" ? (
                                    <>
                                        <ReactMarkdown>
                                            {message.content}
                                        </ReactMarkdown>

                                        {/* Movie selection buttons */}
                                        {message.type === "MOVIES" && (

                                            <div className="chatbot-options">

                                                {(message.data?.options || []).map((option) => (

                                                    <button
                                                        type="button"
                                                        key={option.id}
                                                        className={
                                                            selectedOptions.movie === option.id
                                                                ? "selected"
                                                                : ""
                                                        }
                                                        onClick={() => {

                                                            setSelectedOptions({
                                                                movie: option.id
                                                            });

                                                            handleSendMessage(
                                                                `select_movie:${option.id}`,
                                                                option.label
                                                            );

                                                        }}
                                                        disabled={isLoading}
                                                    >
                                                        {option.label}
                                                    </button>

                                                ))}

                                            </div>
                                        )}

                                        {/* Showtime selection buttons */}
                                        {message.type === "SHOWTIMES" && (

                                            <div className="chatbot-options">

                                                {(message.data?.options || []).map((option) => (

                                                    <button
                                                        type="button"
                                                        key={option.id}
                                                        className={
                                                            selectedOptions.showtime === option.id
                                                                ? "selected"
                                                                : ""
                                                        }
                                                        onClick={() => {

                                                            setSelectedOptions(previous => ({
                                                                ...previous,
                                                                showtime: option.id
                                                            }));

                                                            handleSendMessage(
                                                                `select_showtime:${option.id}`,
                                                                option.label
                                                            );

                                                        }}
                                                        disabled={isLoading}
                                                    >
                                                        {option.label} — Rs. {option.price}
                                                    </button>

                                                ))}

                                            </div>
                                        )}

                                    </>

                                ) : (

                                    message.content

                                )}

                            </div>

                        ))}

                        {/* Animated typing indicator */}
                        {isLoading && (

                            <div className="chatbot-message assistant typing-indicator">
                                <span></span>
                                <span></span>
                                <span></span>
                            </div>

                        )}

                    </div>

                    {/* Message input */}
                    <div className="chatbot-input-area">

                        <input
                            type="text"
                            placeholder="Ask Movio Assistant..."
                            value={input}
                            onChange={(event) => setInput(event.target.value)}
                            onKeyDown={handleKeyDown}
                            disabled={isLoading}
                        />

                        <button
                            type="button"
                            onClick={() => handleSendMessage()}
                            disabled={isLoading || !input.trim()}
                            aria-label="Send message"
                        >
                            ➤
                        </button>

                    </div>

                </div>

            )}

        </div>

    );
}

export default Chatbot;