
import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import {
  Users,
  CarFront,
  MapPin,
  CalendarCheck,
  IndianRupee,
  ParkingSquare,
  CheckCircle,
  XCircle
} from "lucide-react";

import {
  PieChart,
  Pie,
  Cell,
  Tooltip,
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid
} from "recharts";

import "./AdminDashboard.css";

function AdminDashboard() {
  const [stats, setStats] = useState({
    totalUsers: 0,
    totalVehicles: 0,
    totalLocations: 0,
    totalSlots: 0,
    availableSlots: 0,
    occupiedSlots: 0,
    totalBookings: 0,
    confirmedBookings: 0,
    cancelledBookings: 0,
    totalRevenue: 0
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const token = sessionStorage.getItem("token");

      const response = await API.get("/admin/dashboard", {
        headers: {
          Authorization: `Bearer ${token}`
        }
      });

      setStats(response.data);
    } catch (err) {
      console.error("Dashboard API Error:", err);
      setError("Unable to load dashboard statistics.");
    } finally {
      setLoading(false);
    }
  };

  const summaryCards = [
    {
      title: "Total Users",
      value: stats.totalUsers,
      icon: Users,
      color: "blue"
    },
    {
      title: "Total Vehicles",
      value: stats.totalVehicles,
      icon: CarFront,
      color: "purple"
    },
    {
      title: "Total Bookings",
      value: stats.totalBookings,
      icon: CalendarCheck,
      color: "orange"
    },
    {
      title: "Total Revenue",
      value: `₹${stats.totalRevenue}`,
      icon: IndianRupee,
      color: "green"
    }
  ];

  const parkingData = [
    { name: "Available", value: stats.availableSlots },
    { name: "Occupied", value: stats.occupiedSlots }
  ];

  const bookingData = [
    { name: "Confirmed", bookings: stats.confirmedBookings },
    { name: "Cancelled", bookings: stats.cancelledBookings }
  ];

  const parkingColors = ["#16a34a", "#f97316"];

  return (
    <div className="dashboard-layout">
      <Sidebar />

      <main className="dashboard-main">

        <header className="dashboard-header">
          <div>
            <h1>Dashboard Overview</h1>
            <p>Welcome to SmartPark Administration Panel</p>
          </div>

          <div className="admin-profile">
            <span>Administrator</span>
            <div className="admin-avatar">A</div>
          </div>
        </header>

        <section className="dashboard-welcome">
          <div>
            <h2>Welcome Back, Admin!</h2>
            <p>Here's your parking management overview.</p>
          </div>
          <div className="welcome-icon">
            <ParkingSquare size={42} />
          </div>
        </section>

        {loading ? (
          <p>Loading dashboard statistics...</p>
        ) : error ? (
          <p className="dashboard-error">{error}</p>
        ) : (
          <>
            <section className="dashboard-section">
              <div className="section-heading">
                <h2>Overview</h2>
                <span>Live Statistics</span>
              </div>

              <div className="summary-grid">
                {summaryCards.map((card) => {
                  const Icon = card.icon;

                  return (
                    <div className="summary-card" key={card.title}>
                      <div className={`summary-icon ${card.color}`}>
                        <Icon size={24} />
                      </div>
                      <div>
                        <p>{card.title}</p>
                        <h3>{card.value}</h3>
                      </div>
                    </div>
                  );
                })}
              </div>
            </section>

            <section className="dashboard-section">
              <div className="section-heading">
                <h2>Parking Management</h2>
                <span>Slot Overview</span>
              </div>

              <div className="parking-info-grid">
                <div className="info-card">
                  <div className="info-icon blue">
                    <MapPin size={23} />
                  </div>
                  <p>Parking Locations</p>
                  <h3>{stats.totalLocations}</h3>
                </div>

                <div className="info-card">
                  <div className="info-icon purple">
                    <ParkingSquare size={23} />
                  </div>
                  <p>Total Parking Slots</p>
                  <h3>{stats.totalSlots}</h3>
                </div>

                <div className="info-card">
                  <div className="info-icon green">
                    <CheckCircle size={23} />
                  </div>
                  <p>Available Slots</p>
                  <h3>{stats.availableSlots}</h3>
                </div>

                <div className="info-card">
                  <div className="info-icon orange">
                    <XCircle size={23} />
                  </div>
                  <p>Occupied Slots</p>
                  <h3>{stats.occupiedSlots}</h3>
                </div>
              </div>
            </section>

            <section className="dashboard-section">
              <div className="section-heading">
                <h2>Analytics</h2>
                <span>Booking and Parking Statistics</span>
              </div>

              <div className="analytics-grid">

                <div className="chart-card">
                  <h3>Parking Slot Status</h3>
                  <p>Available vs Occupied slots</p>

                  <div className="chart-container">
                    {stats.totalSlots === 0 ? (
                      <p>No parking slot data available.</p>
                    ) : (
                      <ResponsiveContainer width="100%" height="100%">
                        <PieChart>
                          <Pie
                            data={parkingData}
                            dataKey="value"
                            nameKey="name"
                            cx="50%"
                            cy="50%"
                            innerRadius={65}
                            outerRadius={100}
                            paddingAngle={4}
                          >
                            {parkingData.map((entry, index) => (
                              <Cell
                                key={entry.name}
                                fill={parkingColors[index]}
                              />
                            ))}
                          </Pie>
                          <Tooltip />
                        </PieChart>
                      </ResponsiveContainer>
                    )}
                  </div>

                  <div className="chart-legend">
                    <span>🟢 Available: {stats.availableSlots}</span>
                    <span>🟠 Occupied: {stats.occupiedSlots}</span>
                  </div>
                </div>

                <div className="chart-card">
                  <h3>Booking Statistics</h3>
                  <p>Confirmed vs Cancelled bookings</p>

                  <div className="chart-container">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={bookingData}>
                        <CartesianGrid strokeDasharray="3 3" />
                        <XAxis dataKey="name" />
                        <YAxis allowDecimals={false} />
                        <Tooltip />
                        <Bar
                          dataKey="bookings"
                          fill="#3b82f6"
                          radius={[6, 6, 0, 0]}
                        />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>

              </div>
            </section>
          </>
        )}

      </main>
    </div>
  );
}

export default AdminDashboard;