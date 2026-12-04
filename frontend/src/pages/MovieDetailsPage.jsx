import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { getMovieDetails } from "../services/movieService";
import { Link } from "react-router-dom";
import "./MovieDetailsPage.css";
import {
    getReservedSeats,
    makeReservation,
    getMyTickets
} from "../services/reservationService";

// Convert a JavaScript Date into YYYY-MM-DD
const formatDate = (date) => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
};

// Format the date for displaying in the date selector
const displayDate = (date) => {
    return new Intl.DateTimeFormat("en", {
        weekday: "short",
        day: "numeric",
        month: "short",
    }).format(date);
};

function MovieDetailsPage() {

    // Get logged-in user's details
    const user = JSON.parse(sessionStorage.getItem("user") || "null");

    // Get the movie ID from the URL
    const { movieId } = useParams();

    // Store movie information
    const [movie, setMovie] = useState(null);

    // Store the selected date
    const [selectedDate, setSelectedDate] = useState(
        formatDate(new Date())
    );

    // Store the selected showtime
    const [selectedShowtime, setSelectedShowtime] = useState(null);

    // Store the seat numbers selected by the user
    const [selectedSeats, setSelectedSeats] = useState([]);

    // Store reserved seats received from the backend
    const [reservedSeats, setReservedSeats] = useState([]);

    // Store reserved seat loading and error states
    const [reservedSeatsLoading, setReservedSeatsLoading] = useState(false);
    const [reservedSeatsError, setReservedSeatsError] = useState("");

    // Store movie loading and error states
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // Store the reservation response
    const [reservationResult, setReservationResult] = useState(null);
    const [reservationStatus, setReservationStatus] = useState("PENDING");

    // Track whether a reservation request is processing
    const [reservationLoading, setReservationLoading] = useState(false);

    // Store reservation request errors
    const [reservationError, setReservationError] = useState("");

    // Generate the next 7 dates, starting from today
    const dates = Array.from({ length: 7 }, (_, index) => {
        const date = new Date();
        date.setHours(0, 0, 0, 0);
        date.setDate(date.getDate() + index);

        return date;
    });

    // Handle date selection
    const handleDateSelect = (dateValue) => {
        setSelectedDate(dateValue);

        // Clear the previously selected showtime
        setSelectedShowtime(null);

        // Clear previously selected seats
        setSelectedSeats([]);

        // Clear previously loaded reserved seats
        setReservedSeats([]);

        // Clear reserved seat errors
        setReservedSeatsError("");
    };

    // Handle showtime selection
    const handleShowtimeSelect = (showtime) => {
        setSelectedShowtime(showtime);

        // Clear previously selected seats
        setSelectedSeats([]);

        // Clear reserved seats from the previous showtime
        setReservedSeats([]);

        // Clear previous errors
        setReservedSeatsError("");
    };

    const handleReservation = async () => {

        // Check whether the user selected any seats
        if (selectedSeats.length === 0) {
            return;
        }

        try {
            setReservationLoading(true);
            setReservationError("");

            // Send the reservation request to the backend
            const response = await makeReservation(
                selectedShowtime.showtimeId,
                selectedSeats
            );

            // Store the backend response
            setReservationStatus("PENDING");
            setReservationResult(response);

        } catch (error) {
            console.error("Reservation error:", error);

            setReservationError(
                error.message || "Unable to process your reservation. Please try again."
            );

        } finally {
            setReservationLoading(false);
        }
    };

    const navigate = useNavigate();

    // Fetch movie details from the backend
    useEffect(() => {

        const fetchMovieDetails = async () => {
            try {
                setLoading(true);
                setError("");

                const data = await getMovieDetails(movieId);

                setMovie(data);

            } catch (err) {
                console.error("Error fetching movie details:", err);
                setError("Unable to load movie details. Please try again.");
            } finally {
                setLoading(false);
            }
        };

        fetchMovieDetails();

    }, [movieId]);

    // Fetch reserved seats whenever the selected showtime changes
    useEffect(() => {

        if (!selectedShowtime) {
            return;
        }

        let isCancelled = false;

        const fetchReservedSeats = async () => {
            try {
                setReservedSeatsLoading(true);
                setReservedSeatsError("");
                setReservedSeats([]);

                // Get reserved seats for the selected showtime
                const data = await getReservedSeats(
                    selectedShowtime.showtimeId
                );

                // Update state only if this request is still relevant
                if (!isCancelled) {
                    setReservedSeats(data.reservedSeats || []);
                }

            } catch (err) {
                console.error("Error fetching reserved seats:", err);

                if (!isCancelled) {
                    setReservedSeatsError(
                        "Unable to load reserved seats. Please try again."
                    );
                }

            } finally {
                if (!isCancelled) {
                    setReservedSeatsLoading(false);
                }
            }
        };

        fetchReservedSeats();

        // Prevent an older request from updating the state
        // after the user selects another showtime
        return () => {
            isCancelled = true;
        };

    }, [selectedShowtime]);     // [selectedShowtime] s the dependency array.
                                     // It tells React: Run this effect whenever selectedShowtime changes.

    // Automatically refresh the reservation status
    useEffect(() => {

        if (!reservationResult?.bookingReference) {
            return;
        }

        const checkReservationStatus = async () => {
            try {
                const tickets = await getMyTickets();

                console.log("Latest tickets from backend:", tickets);

                const currentReservation = tickets.find(
                    (ticket) =>
                        String(ticket.bookingReference) ===
                        String(reservationResult.bookingReference)
                );

                console.log("Current reservation:", currentReservation);

                if (currentReservation) {
                    console.log(
                        "Latest reservation status:",
                        currentReservation.status
                    );

                    setReservationStatus(currentReservation.status);
                } else {
                    console.log("Reservation not found in returned tickets.");
                }

            } catch (error) {
                console.error("Unable to refresh reservation status:", error);
            }
        };

        checkReservationStatus();

        const intervalId = setInterval(checkReservationStatus, 3000);

        return () => clearInterval(intervalId);

    }, [reservationResult?.bookingReference]);

    // Filter showtimes according to the selected date
    const selectedShowtimes = movie?.showtimes?.filter(
        (showtime) => showtime.showDate === selectedDate
    ) || [];

    // Display loading message
    if (loading) {
        return (
            <div className="movie-details-message">
                Loading movie details...
            </div>
        );
    }

    // Display error message
    if (error) {
        return (
            <div className="movie-details-message">
                {error}
            </div>
        );
    }

    // Display message if movie is unavailable
    if (!movie) {
        return (
            <div className="movie-details-message">
                Movie not found.
            </div>
        );
    }

    // Display the reservation result
    // Display the reservation result
    if (reservationResult) {

        // Reservation accepted
        if (reservationStatus === "CONFIRMED") {
            return (
                <div className="booking-result">

                    <div className="booking-success">

                        <div className="booking-result-icon">✓</div>

                        <h2>Booking Confirmed!</h2>

                        <p className="result-message">
                            Your reservation has been confirmed by the cinema.
                        </p>

                        <p className="booking-status">
                            Status: {reservationStatus}
                        </p>

                        <div className="booking-details">

                            <div className="booking-detail">
                                <span>Booking Reference</span>
                                <strong>{reservationResult.bookingReference}</strong>
                            </div>

                            <div className="booking-detail">
                                <span>Movie</span>
                                <strong>{movie.title}</strong>
                            </div>

                            <div className="booking-detail">
                                <span>Date</span>
                                <strong>{formatBookingDate(reservationResult.showDate)}</strong>
                            </div>

                            <div className="booking-detail">
                                <span>Time</span>
                                <strong>{formatBookingTime(reservationResult.showTime)}</strong>
                            </div>

                            <div className="booking-detail">
                                <span>Seats</span>
                                <strong>{reservationResult.seatNumbers.join(", ")}</strong>
                            </div>

                            <div className="booking-detail total-detail">
                                <span>Total Amount</span>
                                <strong>
                                    Rs. {Number(reservationResult.totalAmount).toLocaleString()}
                                </strong>
                            </div>

                        </div>

                        <p className="booking-thank-you">
                            Thank you for booking with Movio!
                        </p>

                        <button
                            type="button"
                            className="booking-result-button"
                            onClick={() => navigate("/account", {
                                state: { activeTab: "myBookings" }
                            })}
                        >
                            Continue
                        </button>

                    </div>

                </div>
            );
        }

        // Reservation is still being processed
        if (reservationStatus === "PENDING") {
            return (
                <div className="booking-result">
                    <div className="booking-success">

                        <div className="booking-result-icon">...</div>

                        <h2>Booking Processing</h2>

                        <p className="result-message">
                            Your reservation request has been sent.
                            Waiting for cinema confirmation...
                        </p>

                        <p>
                            Booking Reference: {reservationResult.bookingReference}
                        </p>

                    </div>
                </div>
            );
        }

        // Reservation rejected
        return (
            <div className="booking-result">

                <div className="booking-rejected">

                    <div className="booking-result-icon">!</div>

                    <h2>Booking Rejected</h2>

                    <p className="result-message">
                        {reservationResult.message}
                    </p>

                    <p className="rejection-description">
                        Your reservation could not be confirmed.
                        Please try selecting different seats.
                    </p>

                    <button
                        type="button"
                        className="booking-result-button"
                        onClick={() => {
                            setReservationResult(null);
                            setSelectedSeats([]);
                            setSelectedShowtime(null);
                            setReservedSeats([]);
                        }}
                    >
                        Try Again
                    </button>

                </div>

            </div>
        );
    }

    // Select or unselect a seat
    const handleSeatSelect = (seatNumber) => {

        // Do not allow selection of reserved seats
        if (reservedSeats.includes(seatNumber)) {
            return;
        }

        // Update the selected seats
        setSelectedSeats((previousSeats) => {

            // If the seat is already selected, remove it
            if (previousSeats.includes(seatNumber)) {
                return previousSeats.filter(
                    (seat) => seat !== seatNumber
                );
            }

            // Otherwise, add the seat
            return [...previousSeats, seatNumber];
        });
    };

    // Calculate the total amount
    const totalAmount =
        selectedSeats.length * Number(selectedShowtime?.price || 0);

//  |  Backend value  | Display value |
//     | `2026-11-30` | 30 November 2026 |
//     |  `10:00:00`  | 10:00 AM |
//     |  `14:30:00`  | 2:30 PM |

    function formatBookingDate(date){
        return new Date(`${date}T00:00:00`).toLocaleDateString("en", {
            day: "numeric",
            month: "long",
            year: "numeric",
        })}

    function formatBookingTime(time) {
        const [hours, minutes] = time.split(":");

        return new Date(2000, 0, 1, Number(hours), Number(minutes))
            .toLocaleTimeString("en", {
                hour: "numeric",
                minute: "2-digit",
                hour12: true,
            });
    }

    return (
        <div className="movie-details-page">
            <header className="movie-page-header">
                <div className="movie-page-header-content">

                    <Link to="/movies" className="movie-page-brand">
                        <span className="movie-page-brand-icon">M</span>
                        <span>Movio</span>
                    </Link>

                    <Link to="/account" className="movie-page-account-button">
                        {user?.fullName || "My Account"}
                    </Link>

                </div>
            </header>

            {/* Movie Information */}
            <section className="movie-details-container">

                <img
                    src={
                        "http://10.20.11.179:8082"+movie.posterUrl ||
                        "https://placehold.co/400x550?text=No+Poster"
                    }
                    alt={movie.title}
                    className="movie-details-poster"
                    onError={(e) => {
                        e.currentTarget.src =
                            "https://placehold.co/400x550?text=No+Poster";
                    }}
                />

                <div className="movie-details-info">
                    <h1>{movie.title}</h1>
                    <p>{movie.description}</p>
                </div>

            </section>

            {/* Date Selector */}
            <section className="date-selection-section">
                <h2>Select a Date</h2>

                <div className="date-selector">

                    {dates.map((date) => {
                        const dateValue = formatDate(date);

                        return (
                            <button
                                key={dateValue}
                                type="button"
                                className={`date-button ${
                                    selectedDate === dateValue ? "selected" : ""
                                }`}
                                onClick={() => handleDateSelect(dateValue)}
                            >
                                <span>{displayDate(date)}</span>
                            </button>
                        );
                    })}

                </div>
            </section>

            {/* Showtime Selection */}
            <section className="showtime-section">

                <h2>Available Showtimes</h2>

                {selectedShowtimes.length > 0 ? (

                    <div className="showtimes-list">

                        {selectedShowtimes.map((showtime) => (

                            <button
                                key={showtime.showtimeId}
                                type="button"
                                className={`showtime-button ${
                                    selectedShowtime?.showtimeId === showtime.showtimeId
                                        ? "selected"
                                        : ""
                                }`}
                                onClick={() => handleShowtimeSelect(showtime)}
                            >
                                <span>
                                    {showtime.showTime.slice(0, 5)}
                                </span>

                                <span>
                                    Rs. {Number(showtime.price).toLocaleString()}
                                </span>

                            </button>

                        ))}

                    </div>

                ) : (

                    <p className="unavailable-message">
                        Oops! This movie is not available for that day.
                    </p>

                )}

            </section>

            {/* Seat Selection */}
            {selectedShowtime && (
                <section className="seat-selection-section">
                    <h2>Select Your Seats</h2>
                    <p className="seat-selection-description">
                        Select one or more available seats.
                    </p>

                    {/* Seat Legend */}
                    <div className="seat-legend">
                        <div>
                            <span className="legend-seat available"></span>
                            <span>Available</span>
                        </div>

                        <div>
                            <span className="legend-seat reserved"></span>
                            <span>Reserved</span>
                        </div>

                        <div>
                            <span className="legend-seat selected"></span>
                            <span>Selected</span>
                        </div>
                    </div>

                    {/* Cinema Screen */}
                    <div className="cinema-screen">
                        SCREEN
                    </div>

                    {/* Show loading message */}
                    {reservedSeatsLoading && (
                        <p>
                            Loading reserved seats...
                        </p>
                    )}

                    {/* Show error message */}
                    {reservedSeatsError && (
                        <p className="unavailable-message">
                            {reservedSeatsError}
                        </p>
                    )}

                    {/* Seat Map */}
                    <div
                        className="seat-map"
                        style={{
                            gridTemplateColumns: `repeat(${selectedShowtime.seatsPerRow}, minmax(28px, 1fr))`
                        }}
                    >

                        {Array.from(
                            { length: selectedShowtime.totalSeats },
                            (_, index) => index + 1
                        ).map((seatNumber) => {

                            const isReserved =
                                reservedSeats.includes(seatNumber);

                            const isSelected =
                                selectedSeats.includes(seatNumber);

                            return (
                                <button
                                    key={seatNumber}
                                    type="button"

                                    // Disable seats while loading,
                                    // if the request failed, or if already reserved
                                    disabled={
                                        reservedSeatsLoading ||
                                        Boolean(reservedSeatsError) ||
                                        isReserved
                                    }

                                    className={`seat ${
                                        isReserved
                                            ? "reserved"
                                            : isSelected
                                                ? "selected"
                                                : "available"
                                    }`}

                                    onClick={() => handleSeatSelect(seatNumber)}
                                    title={`Seat ${seatNumber}`}
                                    aria-label={`Seat ${seatNumber}, ${
                                        isReserved
                                            ? "Reserved"
                                            : isSelected
                                                ? "Selected"
                                                : "Available"
                                    }`}
                                >
                                    {seatNumber}
                                </button>

                            );
                        })}

                    </div>

                    {/* Booking Summary */}
                    <div className="booking-summary">
                        <div className="selected-seat-details">
                            <h3>Selected Seats</h3>
                            {selectedSeats.length > 0 ? (
                                <p>
                                    {[...selectedSeats]
                                        .sort((a, b) => a - b)
                                        .join(", ")}
                                </p>
                            ) : (
                                <p>No seats selected</p>
                            )}

                        </div>
                        <div className="total-amount">
                            <span>Total Amount</span>
                            <h2>
                                Rs. {totalAmount.toLocaleString()}
                            </h2>
                        </div>
                    </div>

                    <button
                        type="button"
                        className="proceed-button"
                        onClick={handleReservation}
                        disabled={
                            selectedSeats.length === 0 ||
                            reservationLoading ||
                            reservedSeatsLoading ||
                            Boolean(reservedSeatsError)
                        }
                    >
                        {reservationLoading
                            ? "Processing..."
                            : "Proceed to Booking"}
                    </button>

                    {reservationError && (
                        <p className="reservation-error">
                            {reservationError}
                        </p>
                    )}
                </section>
            )}
        </div>
    );
}

export default MovieDetailsPage;