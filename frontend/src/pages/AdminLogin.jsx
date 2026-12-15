import { useState } from "react";
import { useNavigate } from "react-router-dom";
import API from "../services/api";
import "./AdminLogin.css";

function AdminLogin() {
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await API.post("/auth/login", {
        email,
        password
      });

      const data = response.data;

      console.log("Login Response:", data);

      if (data.role !== "ADMIN") {
        setError("Access denied! Admin login only.");
        return;
      }

      if (!data.token) {
        setError("Login successful, but token is missing.");
        return;
      }

      sessionStorage.setItem("token", data.token);
      sessionStorage.setItem("role", data.role);
      sessionStorage.setItem("email", data.email);

      navigate("/dashboard");

    } catch (err) {
      console.error("Login Error:", err);

      setError(
        err.response?.data?.message ||
        err.response?.data?.detail ||
        "Invalid email or password!"
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">

      <div className="login-wrapper">

        {/* LEFT BRANDING SECTION */}

        <div className="login-brand-section">

          <div className="brand-logo">
            <div className="brand-icon">
              <svg
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
              >
                <path d="M5 20V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v15" />
                <path d="M9 20v-5h6v5" />
                <path d="M9 8h6" />
                <path d="M9 11h6" />
              </svg>
            </div>

            <h1>SmartPark</h1>
          </div>

          <div className="brand-content">
            <span className="brand-tagline">
              SMART PARKING MANAGEMENT
            </span>

            <h2>
              Manage Parking
              <br />
              <span>Smarter & Easier.</span>
            </h2>

            <p>
              A smarter way to manage parking locations,
              vehicles, bookings and payments — all in one place.
            </p>
          </div>

          <div className="brand-footer">
            <span>SmartPark Admin Portal</span>
            <span>•</span>
            <span>Secure Management System</span>
          </div>

        </div>


        {/* RIGHT LOGIN SECTION */}

        <div className="login-form-section">

          <div className="login-card">

            <div className="login-mobile-logo">
              <div className="brand-icon">
                <span>P</span>
              </div>
              <h2>SmartPark</h2>
            </div>

            <div className="login-heading">
              <span className="login-label">ADMINISTRATOR</span>

              <h2>Welcome Back!</h2>

              <p>
                Please enter your details to access your dashboard.
              </p>
            </div>

            <form onSubmit={handleLogin}>

              {error && (
                <div className="login-error">
                  {error}
                </div>
              )}

              <div className="login-input-group">

                <label htmlFor="email">Email Address</label>

                <div className="login-input-wrapper">

                  <span className="input-icon">
                    <svg
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="1.8"
                    >
                      <rect x="3" y="5" width="18" height="14" rx="2" />
                      <path d="m3 7 9 6 9-6" />
                    </svg>
                  </span>

                  <input
                    id="email"
                    type="email"
                    placeholder="Enter your email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    autoComplete="username"
                    required
                  />

                </div>

              </div>


              <div className="login-input-group">

                <label htmlFor="password">Password</label>

                <div className="login-input-wrapper">

                  <span className="input-icon">
                    <svg
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      strokeWidth="1.8"
                    >
                      <rect x="4" y="10" width="16" height="11" rx="2" />
                      <path d="M8 10V7a4 4 0 0 1 8 0v3" />
                    </svg>
                  </span>

                  <input
                    id="password"
                    type={showPassword ? "text" : "password"}
                    placeholder="Enter your password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="current-password"
                    required
                  />

                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowPassword(!showPassword)}
                  >
                    {showPassword ? "Hide" : "Show"}
                  </button>

                </div>

              </div>


              <button
                type="submit"
                className="login-button"
                disabled={loading}
              >
                {loading ? "Signing In..." : "Sign In"}

                {!loading && (
                  <span className="login-arrow">→</span>
                )}
              </button>

            </form>

            <div className="login-security">
              <span className="security-icon">✓</span>
              Secure Admin Access
            </div>

          </div>

        </div>

      </div>

    </div>
  );
}

export default AdminLogin;