import { useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import "./Reports.css";

function Reports() {
  const [startDate, setStartDate] = useState("2026-12-01");
  const [endDate, setEndDate] = useState("2026-12-15");

  const [bookings, setBookings] = useState([]);
  const [payments, setPayments] = useState([]);

  const [activeTab, setActiveTab] = useState("bookings");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [generated, setGenerated] = useState(false);

  // Generate Reports
  const generateReports = async () => {
    if (!startDate || !endDate) {
      setError("Please select both dates.");
      return;
    }

    if (startDate > endDate) {
      setError("Start date cannot be after end date.");
      return;
    }

    setLoading(true);
    setError("");
    setGenerated(false);

    try {
      const token = sessionStorage.getItem("token");

      const headers = {
        Authorization: `Bearer ${token}`
      };

      const bookingResponse = await API.get(
        `/reports/bookings?startDate=${startDate}&endDate=${endDate}`,
        { headers }
      );

      const paymentResponse = await API.get(
        `/reports/payments?startDate=${startDate}&endDate=${endDate}`,
        { headers }
      );

      setBookings(bookingResponse.data);
      setPayments(paymentResponse.data);
      setGenerated(true);

    } catch (err) {
      setError("Unable to generate reports. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  // Booking Calculations
  const totalBookingAmount = bookings.reduce(
    (sum, booking) =>
      sum + Number(booking.totalAmount || 0),
    0
  );

  const completedBookings = bookings.filter(
    booking => booking.bookingStatus === "COMPLETED"
  ).length;

  const cancelledBookings = bookings.filter(
    booking => booking.bookingStatus === "CANCELLED"
  ).length;

  // Payment Calculations
  const totalRevenue = payments
    .filter(payment => payment.paymentStatus === "SUCCESS")
    .reduce(
      (sum, payment) => sum + Number(payment.amount || 0),
      0
    );

  const successfulPayments = payments.filter(
    payment => payment.paymentStatus === "SUCCESS"
  ).length;

  const failedPayments = payments.filter(
    payment => payment.paymentStatus === "FAILED"
  ).length;

  // Date Format
  const formatDate = (date) => {
    return new Date(date).toLocaleString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit"
    });
  };

  // CSV Download
  const downloadCSV = (data, filename, columns) => {
    const headers = columns.map(col => col.label);

    const rows = data.map(item =>
      columns.map(col => {
        const value = item[col.key] ?? "";
        return `"${String(value).replace(/"/g, '""')}"`;
      })
    );

    const csvContent = [
      headers.join(","),
      ...rows.map(row => row.join(","))
    ].join("\n");

    const blob = new Blob(["\uFEFF" + csvContent], {
      type: "text/csv;charset=utf-8;"
    });

    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");

    link.href = url;
    link.download = filename;

    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    URL.revokeObjectURL(url);
  };

  // Booking PDF Download
  const downloadBookingPDF = () => {
    const doc = new jsPDF("landscape");

    doc.setFontSize(18);
    doc.text("SmartPark - Booking Reports", 14, 15);

    doc.setFontSize(10);
    doc.text(`Period: ${startDate} to ${endDate}`, 14, 23);

    autoTable(doc, {
      startY: 30,
      head: [[
        "Booking ID",
        "Reference",
        "User",
        "Vehicle ID",
        "Parking Slot",
        "Status",
        "Amount",
        "Created Date"
      ]],
      body: bookings.map(b => [
        b.bookingId,
        b.bookingReference,
        b.userName,
        b.vehicleId,
        b.slotNumber,
        b.bookingStatus,
        `Rs. ${Number(b.totalAmount).toFixed(2)}`,
        formatDate(b.createdAt)
      ]),
      styles: {
        fontSize: 8
      },
      headStyles: {
        fillColor: [8, 126, 139]
      }
    });

    doc.save("SmartPark_Booking_Reports.pdf");
  };

  // Payment PDF Download
  const downloadPaymentPDF = () => {
    const doc = new jsPDF("landscape");

    doc.setFontSize(18);
    doc.text("SmartPark - Payment Reports", 14, 15);

    doc.setFontSize(10);
    doc.text(`Period: ${startDate} to ${endDate}`, 14, 23);

    autoTable(doc, {
      startY: 30,
      head: [[
        "Payment ID",
        "Booking ID",
        "Amount",
        "Payment Method",
        "Transaction Reference",
        "Payment Date",
        "Status"
      ]],
      body: payments.map(p => [
        p.paymentId,
        p.bookingId,
        `Rs. ${Number(p.amount).toFixed(2)}`,
        p.paymentMethod,
        p.transactionReference,
        formatDate(p.paymentDate),
        p.paymentStatus
      ]),
      styles: {
        fontSize: 8
      },
      headStyles: {
        fillColor: [8, 126, 139]
      }
    });

    doc.save("SmartPark_Payment_Reports.pdf");
  };

  return (
    <div className="dashboard-layout">

      <Sidebar />

      <main className="dashboard-main">

        {/* Page Header */}

        <div className="dashboard-header">
          <div>
            <h1>Reports Management</h1>
            <p>View and analyze SmartPark performance reports</p>
          </div>
        </div>

        {/* Date Filter */}

        <div className="reports-filter-card">

          <div>
            <label>Start Date</label>
            <input
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
            />
          </div>

          <div>
            <label>End Date</label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
            />
          </div>

          <button
            onClick={generateReports}
            disabled={loading}
          >
            {loading ? "Generating..." : "Generate Reports"}
          </button>

        </div>

        {error && (
          <div className="reports-error">
            {error}
          </div>
        )}

        {/* Report Tabs */}

        {generated && (
          <>

            <div className="reports-tabs">

              <button
                className={`reports-tab ${
                  activeTab === "bookings" ? "active" : ""
                }`}
                onClick={() => setActiveTab("bookings")}
              >
                ▦ Booking Reports
              </button>

              <button
                className={`reports-tab ${
                  activeTab === "payments" ? "active" : ""
                }`}
                onClick={() => setActiveTab("payments")}
              >
                ₹ Payment Reports
              </button>

            </div>

            {/* BOOKING REPORTS */}

            {activeTab === "bookings" && (

              <section className="reports-content">

                <div className="reports-section-header">

                  <h2 className="reports-heading">
                    Booking Reports
                  </h2>

                  <div className="reports-download-buttons">

                    <button
                      className="reports-csv-btn"
                      onClick={() => downloadCSV(
                        bookings,
                        "SmartPark_Booking_Reports.csv",
                        [
                          { key: "bookingId", label: "Booking ID" },
                          { key: "bookingReference", label: "Reference" },
                          { key: "userName", label: "User Name" },
                          { key: "vehicleId", label: "Vehicle ID" },
                          { key: "slotNumber", label: "Parking Slot" },
                          { key: "bookingStatus", label: "Status" },
                          { key: "totalAmount", label: "Amount" },
                          { key: "createdAt", label: "Created Date" }
                        ]
                      )}
                      disabled={bookings.length === 0}
                    >
                      ↓ Download CSV
                    </button>

                    <button
                      className="reports-pdf-btn"
                      onClick={downloadBookingPDF}
                      disabled={bookings.length === 0}
                    >
                      ↓ Download PDF
                    </button>

                  </div>

                </div>

                <div className="reports-summary">

                  <div className="report-card">
                    <span>Total Bookings</span>
                    <h2>{bookings.length}</h2>
                  </div>

                  <div className="report-card">
                    <span>Completed Bookings</span>
                    <h2>{completedBookings}</h2>
                  </div>

                  <div className="report-card">
                    <span>Cancelled Bookings</span>
                    <h2>{cancelledBookings}</h2>
                  </div>

                  <div className="report-card">
                    <span>Total Booking Amount</span>
                    <h2>₹{totalBookingAmount.toFixed(2)}</h2>
                  </div>

                </div>

                <div className="reports-table-card">

                  <div className="reports-table-wrapper">

                    <table className="reports-table">

                      <thead>
                        <tr>
                          <th>BOOKING ID</th>
                          <th>REFERENCE</th>
                          <th>USER NAME</th>
                          <th>VEHICLE ID</th>
                          <th>PARKING SLOT</th>
                          <th>STATUS</th>
                          <th>AMOUNT</th>
                          <th>CREATED DATE</th>
                        </tr>
                      </thead>

                      <tbody>

                        {bookings.length > 0 ? (
                          bookings.map((booking) => (
                            <tr key={booking.bookingId}>
                              <td>#{booking.bookingId}</td>
                              <td>{booking.bookingReference}</td>
                              <td>{booking.userName}</td>
                              <td>{booking.vehicleId}</td>
                              <td>{booking.slotNumber}</td>
                              <td>{booking.bookingStatus}</td>
                              <td>
                                ₹{Number(booking.totalAmount).toFixed(2)}
                              </td>
                              <td>{formatDate(booking.createdAt)}</td>
                            </tr>
                          ))
                        ) : (
                          <tr>
                            <td colSpan="8">
                              No booking reports found
                            </td>
                          </tr>
                        )}

                      </tbody>

                    </table>

                  </div>

                </div>

              </section>

            )}

            {/* PAYMENT REPORTS */}

            {activeTab === "payments" && (

              <section className="reports-content">

                <div className="reports-section-header">

                  <h2 className="reports-heading">
                    Payment Reports
                  </h2>

                  <div className="reports-download-buttons">

                    <button
                      className="reports-csv-btn"
                      onClick={() => downloadCSV(
                        payments,
                        "SmartPark_Payment_Reports.csv",
                        [
                          { key: "paymentId", label: "Payment ID" },
                          { key: "bookingId", label: "Booking ID" },
                          { key: "amount", label: "Amount" },
                          { key: "paymentMethod", label: "Payment Method" },
                          { key: "transactionReference", label: "Transaction Reference" },
                          { key: "paymentDate", label: "Payment Date" },
                          { key: "paymentStatus", label: "Status" }
                        ]
                      )}
                      disabled={payments.length === 0}
                    >
                      ↓ Download CSV
                    </button>

                    <button
                      className="reports-pdf-btn"
                      onClick={downloadPaymentPDF}
                      disabled={payments.length === 0}
                    >
                      ↓ Download PDF
                    </button>

                  </div>

                </div>

                <div className="reports-summary">

                  <div className="report-card">
                    <span>Total Payments</span>
                    <h2>{payments.length}</h2>
                  </div>

                  <div className="report-card">
                    <span>Successful Payments</span>
                    <h2>{successfulPayments}</h2>
                  </div>

                  <div className="report-card">
                    <span>Failed Payments</span>
                    <h2>{failedPayments}</h2>
                  </div>

                  <div className="report-card">
                    <span>Total Revenue</span>
                    <h2>₹{totalRevenue.toFixed(2)}</h2>
                  </div>

                </div>

                <div className="reports-table-card">

                  <div className="reports-table-wrapper">

                    <table className="reports-table">

                      <thead>
                        <tr>
                          <th>PAYMENT ID</th>
                          <th>BOOKING ID</th>
                          <th>AMOUNT</th>
                          <th>PAYMENT METHOD</th>
                          <th>TRANSACTION REFERENCE</th>
                          <th>PAYMENT DATE</th>
                          <th>STATUS</th>
                        </tr>
                      </thead>

                      <tbody>

                        {payments.length > 0 ? (
                          payments.map((payment) => (
                            <tr key={payment.paymentId}>
                              <td>#{payment.paymentId}</td>
                              <td>{payment.bookingId}</td>
                              <td>
                                ₹{Number(payment.amount).toFixed(2)}
                              </td>
                              <td>{payment.paymentMethod}</td>
                              <td>{payment.transactionReference}</td>
                              <td>{formatDate(payment.paymentDate)}</td>
                              <td>{payment.paymentStatus}</td>
                            </tr>
                          ))
                        ) : (
                          <tr>
                            <td colSpan="7">
                              No payment reports found
                            </td>
                          </tr>
                        )}

                      </tbody>

                    </table>

                  </div>

                </div>

              </section>

            )}

          </>
        )}

      </main>

    </div>
  );
}

export default Reports;