
import { NavLink, useNavigate } from "react-router-dom";
import "./Sidebar.css";

function Sidebar() {
  const navigate = useNavigate();

  const handleLogout = () => {
    sessionStorage.clear();
    navigate("/");
  };

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <h2>SmartPark</h2>
        <span>ADMIN PANEL</span>
      </div>

      <nav className="sidebar-menu">
        <NavLink to="/dashboard" className="sidebar-link">
          <span>▦</span> Dashboard
        </NavLink>

        <NavLink to="/users" className="sidebar-link">
          <span>♙</span> Users
        </NavLink>

        <NavLink to="/vehicles" className="sidebar-link">
          <span>▣</span> Vehicles
        </NavLink>

        <NavLink to="/locations" className="sidebar-link">
          <span>⌖</span> Parking Locations
        </NavLink>

        <NavLink to="/slots" className="sidebar-link">
          <span>▤</span> Parking Slots
        </NavLink>

        <NavLink to="/bookings" className="sidebar-link">
          <span>▧</span> Bookings
        </NavLink>

        <NavLink to="/payments" className="sidebar-link">
          <span>₹</span> Payments
        </NavLink>

        <NavLink to="/reports" className="sidebar-link">
          <span>▥</span> Reports
        </NavLink>
      </nav>

      <button className="sidebar-logout" onClick={handleLogout}>
        ↪ Logout
      </button>
    </aside>
  );
}

export default Sidebar;
