import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import "./Payments.css";

function Payments() {
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetchPayments();
  }, []);

  const fetchPayments = async () => {
    try {
      const response = await API.get("/admin/payments", {
        headers: {
          Authorization: `Bearer ${sessionStorage.getItem("token")}`
        }
      });

      setPayments(response.data);
    } catch (err) {
      setError("Unable to load payments. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const filteredPayments = payments.filter((payment) =>
    [
      payment.bookingReference,
      payment.userName,
      payment.userEmail,
      payment.paymentMethod,
      payment.paymentStatus,
      payment.transactionReference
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
            <h1>Payments Management</h1>
            <p>Manage all SmartPark payment transactions</p>
          </div>
        </div>

        <div className="payments-section-header">
          <div>
            <h2>All Payments</h2>
            <p>Total Payments: {payments.length}</p>
          </div>

          <div className="payments-search">
            <span>⌕</span>
            <input
              type="text"
              placeholder="Search payment, user or transaction..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading && (
          <div className="payments-message">
            Loading payments...
          </div>
        )}

        {error && (
          <div className="payments-error">{error}</div>
        )}

        {!loading && !error && (
          <div className="payments-table-card">

            <div className="payments-table-wrapper">
              <table className="payments-table">

                <thead>
                  <tr>
                    <th>PAYMENT ID</th>
                    <th>BOOKING ID</th>
                    <th>BOOKING REFERENCE</th>
                    <th>USER NAME</th>
                    <th>EMAIL</th>
                    <th>AMOUNT</th>
                    <th>PAYMENT METHOD</th>
                    <th>TRANSACTION REFERENCE</th>
                    <th>PAYMENT DATE</th>
                    <th>STATUS</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredPayments.length > 0 ? (
                    filteredPayments.map((payment) => (
                      <tr key={payment.paymentId}>
                        <td className="payment-id">
                          #{payment.paymentId}
                        </td>

                        <td>{payment.bookingId}</td>

                        <td className="payment-reference">
                          {payment.bookingReference}
                        </td>

                        <td className="payment-user">
                          {payment.userName}
                        </td>

                        <td>{payment.userEmail}</td>

                        <td className="payment-amount">
                          ₹{Number(payment.amount).toFixed(2)}
                        </td>

                        <td>
                          <span className="payment-method">
                            {payment.paymentMethod}
                          </span>
                        </td>

                        <td className="transaction-reference">
                          {payment.transactionReference}
                        </td>

                        <td>{formatDate(payment.paymentDate)}</td>

                        <td>
                          <span className={`payment-status ${
                            payment.paymentStatus === "SUCCESS"
                              ? "payment-success"
                              : payment.paymentStatus === "FAILED"
                              ? "payment-failed"
                              : "payment-other"
                          }`}>
                            {payment.paymentStatus}
                          </span>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan="10" className="no-payments">
                        No payments found
                      </td>
                    </tr>
                  )}
                </tbody>

              </table>
            </div>

            <div className="payments-table-footer">
              Showing {filteredPayments.length} of {payments.length} payments
            </div>

          </div>
        )}

      </main>
    </div>
  );
}

export default Payments;