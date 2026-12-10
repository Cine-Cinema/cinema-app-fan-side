import { useEffect, useState } from "react";
import ReactMarkdown from "react-markdown";
import {
    sendChatMessage,
    clearBookingSession
} from "../services/chatbotService";
import { getMyTickets } from "../services/reservationService";
import SeatMap from "./SeatMap";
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
                console.error("Could not clear booking session:", error);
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

    // Clear backend booking session when the page loads or refreshes.
    useEffect(() => {

        clearBookingSession().catch(error => {
            console.error("Could not clear booking session:", error);
        });

    }, []);

    // Refresh pending booking status using My Tickets.
    useEffect(() => {

        const pendingBooking = [...messages].reverse().find(message =>
            message.role === "assistant" &&
            message.type === "BOOKING_RESULT" &&
            message.data?.bookingReference &&
            message.data?.status === "PENDING"
        );

        if (!pendingBooking) {
            return;
        }

        const bookingReference = pendingBooking.data.bookingReference;

        const checkBookingStatus = async () => {

            try {

                const tickets = await getMyTickets();

                const ticketList = Array.isArray(tickets)
                    ? tickets
                    : tickets?.content || tickets?.data || [];

                const updatedTicket = ticketList.find(ticket =>
                    String(ticket.bookingReference || ticket.id) ===
                    String(bookingReference)
                );

                if (!updatedTicket || !updatedTicket.status) {
                    return;
                }

                const newStatus = updatedTicket.status;

                if (newStatus === "PENDING") {
                    return;
                }

                setMessages(previousMessages =>
                    previousMessages.map(message => {

                        if (
                            message.type === "BOOKING_RESULT" &&
                            String(message.data?.bookingReference) ===
                            String(bookingReference)
                        ) {

                            return {
                                ...message,
                                data: {
                                    ...message.data,
                                    status: newStatus
                                }
                            };
                        }
                        return message;
                    })
                );
            } catch (error) {
                console.error("Could not refresh booking status:", error);
            }
        };
        checkBookingStatus();

        const interval = setInterval(checkBookingStatus, 3000);
        return () => clearInterval(interval);

    }, [messages]);

    // Send user message or button selection to the backend.
    const handleSendMessage = async (
        selectedMessage = null,
        displayMessage = null,
        updateSeatMessage = false
    ) => {

        const userMessage = (selectedMessage ?? input).trim();

        if (!userMessage || isLoading) {
            return;
        }

        // Do not add another message when selecting a seat.
        if (!updateSeatMessage) {

            setMessages(previousMessages => [
                ...previousMessages,
                {
                    role: "user",
                    content: displayMessage || userMessage
                }
            ]);

        }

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

            const assistantMessage = {
                role: "assistant",
                content: response.message,
                type: response.type,
                data: response.data || {}
            };

            if (updateSeatMessage) {

                // Update the existing seat map message.
                setMessages(previousMessages => {

                    const updatedMessages = [...previousMessages];

                    let seatMessageIndex = -1;

                    for (let i = updatedMessages.length - 1; i >= 0; i--) {

                        if (updatedMessages[i].type === "SEATS") {
                            seatMessageIndex = i;
                            break;
                        }

                    }

                    if (seatMessageIndex !== -1) {
                        updatedMessages[seatMessageIndex] = assistantMessage;
                    } else {
                        updatedMessages.push(assistantMessage);
                    }

                    return updatedMessages;

                });

            } else {

                setMessages(previousMessages => [
                    ...previousMessages,
                    assistantMessage
                ]);

            }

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

                                        {/* Movie selection */}
                                        {message.type === "MOVIES" && (

                                            <div className="chatbot-options">

                                                {(message.data?.options || []).map(option => (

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

                                        {/* Showtime selection */}
                                        {message.type === "SHOWTIMES" && (

                                            <div className="chatbot-options">

                                                {(message.data?.options || []).map(option => (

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

                                        {/* Seat selection */}
                                        {message.type === "SEATS" && (

                                            <div className="chatbot-seat-container">

                                                <SeatMap
                                                    totalSeats={message.data?.totalSeats || 0}
                                                    seatsPerRow={message.data?.seatsPerRow || 1}
                                                    reservedSeats={message.data?.reservedSeats || []}
                                                    selectedSeats={message.data?.selectedSeats || []}
                                                    onSeatClick={(seatNumber) => {

                                                        handleSendMessage(
                                                            `select_seat:${seatNumber}`,
                                                            null,
                                                            true
                                                        );

                                                    }}
                                                    disabled={isLoading}
                                                />

                                                <div className="chatbot-booking-summary">

                                                    <p>
                                                        Selected seats: {
                                                            message.data?.selectedSeats?.length
                                                                ? message.data.selectedSeats.join(", ")
                                                                : "None"
                                                        }
                                                    </p>

                                                    <p>
                                                        Price per seat: Rs. {
                                                            message.data?.price || 0
                                                        }
                                                    </p>

                                                    <p className="chatbot-total-amount">
                                                        Total: Rs. {
                                                            message.data?.totalAmount || 0
                                                        }
                                                    </p>

                                                </div>

                                                <button
                                                    type="button"
                                                    className="chatbot-done-button"
                                                    onClick={() => handleSendMessage(
                                                        "done",
                                                        null,
                                                        true
                                                    )}
                                                    disabled={
                                                        isLoading ||
                                                        !message.data?.selectedSeats?.length
                                                    }
                                                >
                                                    Done
                                                </button>

                                            </div>
                                        )}

                                        {/* Booking confirmation */}
                                        {message.type === "CONFIRMATION" && (

                                            <div className="chatbot-confirmation">

                                                <div className="chatbot-confirmation-details">

                                                    <p>
                                                        Selected seats: {
                                                            message.data?.seatNumbers?.join(", ") || "None"
                                                        }
                                                    </p>

                                                    <p>
                                                        Price per seat: Rs. {
                                                            message.data?.price || 0
                                                        }
                                                    </p>

                                                    <p className="chatbot-total-amount">
                                                        Total: Rs. {
                                                            message.data?.totalAmount || 0
                                                        }
                                                    </p>

                                                </div>

                                                <div className="chatbot-options">

                                                    <button
                                                        type="button"
                                                        onClick={() => handleSendMessage(
                                                            "confirm_booking",
                                                            "Confirm booking"
                                                        )}
                                                        disabled={isLoading}
                                                    >
                                                        Confirm Booking
                                                    </button>

                                                    <button
                                                        type="button"
                                                        onClick={() => handleSendMessage(
                                                            "change_seats",
                                                            "Change seats"
                                                        )}
                                                        disabled={isLoading}
                                                    >
                                                        Change Seats
                                                    </button>

                                                    <button
                                                        type="button"
                                                        onClick={() => handleSendMessage(
                                                            "cancel_booking",
                                                            "Cancel booking"
                                                        )}
                                                        disabled={isLoading}
                                                    >
                                                        Cancel
                                                    </button>

                                                </div>

                                            </div>
                                        )}

                                        {/* Booking result */}
                                        {message.type === "BOOKING_RESULT" && (

                                            <div className="chatbot-booking-result">

                                                <p>
                                                    Booking status:
                                                    <strong> {message.data?.status || "PENDING"}</strong>
                                                </p>

                                            </div>
                                        )}

                                    </>

                                ) : (

                                    message.content

                                )}

                            </div>

                        ))}

                        {/* Typing indicator */}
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