import "./SeatMap.css";

function SeatMap({
                     totalSeats,
                     seatsPerRow,
                     reservedSeats = [],
                     selectedSeats = [],
                     onSeatClick,
                     disabled = false
                 }) {

    return (
        <div className="seat-map-container">

            {/* Seat Legend */}
            <div className="seat-legend">

                <div>
                    <span className="legend-seat available"></span>
                    Available
                </div>

                <div>
                    <span className="legend-seat reserved"></span>
                    Reserved
                </div>

                <div>
                    <span className="legend-seat selected"></span>
                    Selected
                </div>

            </div>

            {/* Cinema Screen */}
            <div className="cinema-screen">
                SCREEN
            </div>

            {/* Seats */}
            <div
                className="seat-map"
                style={{
                    gridTemplateColumns:
                        `repeat(${seatsPerRow}, minmax(24px, 1fr))`
                }}
            >

                {Array.from(
                    { length: totalSeats },
                    (_, index) => index + 1
                ).map(seatNumber => {

                    const isReserved =
                        reservedSeats.includes(seatNumber);

                    const isSelected =
                        selectedSeats.includes(seatNumber);

                    return (

                        <button
                            key={seatNumber}
                            type="button"
                            disabled={disabled || isReserved}
                            className={`seat ${
                                isReserved
                                    ? "reserved"
                                    : isSelected
                                        ? "selected"
                                        : "available"
                            }`}
                            onClick={() => onSeatClick(seatNumber)}
                        >
                            {seatNumber}
                        </button>

                    );

                })}

            </div>

        </div>
    );
}

export default SeatMap;