import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import "./Bookings.css";

function Bookings() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetchBookings();
  }, []);

  const fetchBookings = async () => {
    try {
      const response = await API.get("/admin/bookings", {
        headers: {
          Authorization: `Bearer ${sessionStorage.getItem("token")}`
        }
      });

      setBookings(response.data);
    } catch (err) {
      setError("Unable to load bookings. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const filteredBookings = bookings.filter((booking) =>
    [
      booking.bookingReference,
      booking.userName,
      booking.userEmail,
      booking.vehicleNumber,
      booking.slotNumber,
      booking.bookingStatus
    ].some((value) =>
      value?.toLowerCase().includes(search.toLowerCase())
    )
  );

  const formatDate = (date) => {
    return new Date(date).toLocaleString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit"
    });
  };

  return (
    <div className="dashboard-layout">
      <Sidebar />

      <main className="dashboard-main">

        <div className="dashboard-header">
          <div>
            <h1>Bookings Management</h1>
            <p>Manage all SmartPark parking bookings</p>
          </div>
        </div>

        <div className="bookings-section-header">
          <div>
            <h2>All Bookings</h2>
            <p>Total Bookings: {bookings.length}</p>
          </div>

          <div className="bookings-search">
            <span>⌕</span>
            <input
              type="text"
              placeholder="Search booking, user or vehicle..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading && (
          <div className="bookings-message">
            Loading bookings...
          </div>
        )}

        {error && (
          <div className="bookings-error">{error}</div>
        )}

        {!loading && !error && (
          <div className="bookings-table-card">

            <div className="bookings-table-wrapper">
              <table className="bookings-table">

                <thead>
                  <tr>
                    <th>BOOKING ID</th>
                    <th>BOOKING REFERENCE</th>
                    <th>USER NAME</th>
                    <th>EMAIL</th>
                    <th>VEHICLE</th>
                    <th>PARKING SLOT</th>
                    <th>START TIME</th>
                    <th>END TIME</th>
                    <th>AMOUNT</th>
                    <th>STATUS</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredBookings.length > 0 ? (
                    filteredBookings.map((booking) => (
                      <tr key={booking.id}>
                        <td className="booking-id">
                          #{booking.id}
                        </td>

                        <td className="booking-reference">
                          {booking.bookingReference}
                        </td>

                        <td className="booking-user">
                          {booking.userName}
                        </td>

                        <td>{booking.userEmail}</td>

                        <td>
                          <div className="booking-vehicle">
                            <strong>{booking.vehicleNumber}</strong>
                            <span>{booking.vehicleType}</span>
                          </div>
                        </td>

                        <td className="booking-slot">
                          {booking.slotNumber}
                        </td>

                        <td>{formatDate(booking.startTime)}</td>

                        <td>{formatDate(booking.endTime)}</td>

                        <td className="booking-amount">
                          ₹{Number(booking.totalAmount).toFixed(2)}
                        </td>

                        <td>
                          <span className={`booking-status ${
                            booking.bookingStatus === "COMPLETED"
                              ? "booking-completed"
                              : booking.bookingStatus === "CANCELLED"
                              ? "booking-cancelled"
                              : "booking-other"
                          }`}>
                            {booking.bookingStatus}
                          </span>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan="10" className="no-bookings">
                        No bookings found
                      </td>
                    </tr>
                  )}
                </tbody>

              </table>
            </div>

            <div className="bookings-table-footer">
              Showing {filteredBookings.length} of {bookings.length} bookings
            </div>

          </div>
        )}

      </main>
    </div>
  );
}

export default Bookings;