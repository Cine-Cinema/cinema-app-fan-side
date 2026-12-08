import { useState } from "react";
import "./Chatbot.css";

function Chatbot() {

    const [isOpen, setIsOpen] = useState(false);
    const [messages, setMessages] = useState([
        {
            role: "assistant",
            content: "Hello! 👋 Welcome to Movio. I'm your Movio Assistant. How can I help you today?"
        }
    ]);

    const [input, setInput] = useState("");
    const [isLoading, setIsLoading] = useState(false);

    return (
        <div className="chatbot-container">
            {/* Chatbot floating button */}
            <button
                className="chatbot-toggle"
                onClick={() => setIsOpen(!isOpen)}
            >
                {isOpen ? "✕" : "💬"}
            </button>
            {/* Chat window */}
            {isOpen && (
                <div className="chatbot-window">
                    {/* Header */}
                    <div className="chatbot-header">
                        <div>
                            <h3>Movio Assistant</h3>
                            <span>Online • Here to help</span>
                        </div>
                        <button
                            onClick={() => setIsOpen(false)}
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
                                {message.content}
                            </div>
                        ))}
                        {isLoading && (
                            <div className="chatbot-message assistant">
                                Typing...
                            </div>
                        )}
                    </div>

                    {/* Input */}
                    <div className="chatbot-input-area">
                        <input
                            type="text"
                            placeholder="Ask me anything..."
                            value={input}
                            onChange={(e) => setInput(e.target.value)}
                        />
                        <button>
                            ➤
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}

export default Chatbot;