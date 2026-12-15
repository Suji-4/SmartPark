import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import "./Vehicles.css";

function Vehicles() {
  const [vehicles, setVehicles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetchVehicles();
  }, []);

  const fetchVehicles = async () => {
    try {
      const response = await API.get("/admin/vehicles", {
        headers: {
          Authorization: `Bearer ${sessionStorage.getItem("token")}`
        }
      });

      setVehicles(response.data);
    } catch (err) {
      setError("Unable to load vehicles. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const filteredVehicles = vehicles.filter((vehicle) =>
    [
      vehicle.vehicleNumber,
      vehicle.vehicleType,
      vehicle.brand,
      vehicle.model,
      vehicle.userName,
      vehicle.userEmail
    ].some((value) =>
      value?.toLowerCase().includes(search.toLowerCase())
    )
  );

  return (
    <div className="dashboard-layout">
      <Sidebar />

      <main className="dashboard-main">

        <div className="dashboard-header">
          <div>
            <h1>Vehicles Management</h1>
            <p>Manage all registered SmartPark vehicles</p>
          </div>
        </div>

        <div className="vehicles-section-header">
          <div>
            <h2>All Vehicles</h2>
            <p>Total Registered Vehicles: {vehicles.length}</p>
          </div>

          <div className="vehicles-search">
            <span>⌕</span>
            <input
              type="text"
              placeholder="Search vehicle number, brand, owner..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading && (
          <div className="vehicles-message">
            Loading vehicles...
          </div>
        )}

        {error && (
          <div className="vehicles-error">{error}</div>
        )}

        {!loading && !error && (
          <div className="vehicles-table-card">

            <div className="vehicles-table-wrapper">
              <table className="vehicles-table">

                <thead>
                  <tr>
                    <th>VEHICLE ID</th>
                    <th>VEHICLE NUMBER</th>
                    <th>TYPE</th>
                    <th>BRAND</th>
                    <th>MODEL</th>
                    <th>OWNER NAME</th>
                    <th>OWNER EMAIL</th>
                    <th>REGISTERED DATE</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredVehicles.length > 0 ? (
                    filteredVehicles.map((vehicle) => (
                      <tr key={vehicle.id}>
                        <td className="vehicle-id">
                          #{vehicle.id}
                        </td>

                        <td className="vehicle-number">
                          {vehicle.vehicleNumber}
                        </td>

                        <td>
                          <span className="vehicle-type">
                            {vehicle.vehicleType}
                          </span>
                        </td>

                        <td>{vehicle.brand}</td>

                        <td>{vehicle.model}</td>

                        <td className="vehicle-owner">
                          {vehicle.userName}
                        </td>

                        <td>{vehicle.userEmail}</td>

                        <td>
                          {vehicle.createdAt
                            ? new Date(vehicle.createdAt).toLocaleDateString("en-IN")
                            : "N/A"}
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan="8" className="no-vehicles">
                        No vehicles found
                      </td>
                    </tr>
                  )}
                </tbody>

              </table>
            </div>

            <div className="vehicles-table-footer">
              Showing {filteredVehicles.length} of {vehicles.length} vehicles
            </div>

          </div>
        )}

      </main>
    </div>
  );
}

export default Vehicles;