import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import "./Slots.css";

function Slots() {
  const [slots, setSlots] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetchSlots();
  }, []);

  const fetchSlots = async () => {
    try {
      const response = await API.get("/admin/slots", {
        headers: {
          Authorization: `Bearer ${sessionStorage.getItem("token")}`
        }
      });

      setSlots(response.data);
    } catch (err) {
      setError("Unable to load parking slots. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const filteredSlots = slots.filter((slot) =>
    [
      slot.slotNumber,
      slot.vehicleType,
      slot.slotStatus,
      slot.zoneName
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
            <h1>Parking Slots Management</h1>
            <p>Manage all SmartPark parking slots</p>
          </div>
        </div>

        <div className="slots-section-header">
          <div>
            <h2>All Parking Slots</h2>
            <p>Total Registered Slots: {slots.length}</p>
          </div>

          <div className="slots-search">
            <span>⌕</span>
            <input
              type="text"
              placeholder="Search slot number, type or zone..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading && (
          <div className="slots-message">
            Loading parking slots...
          </div>
        )}

        {error && (
          <div className="slots-error">{error}</div>
        )}

        {!loading && !error && (
          <div className="slots-table-card">

            <div className="slots-table-wrapper">
              <table className="slots-table">

                <thead>
                  <tr>
                    <th>SLOT ID</th>
                    <th>SLOT NUMBER</th>
                    <th>VEHICLE TYPE</th>
                    <th>ZONE ID</th>
                    <th>ZONE NAME</th>
                    <th>STATUS</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredSlots.length > 0 ? (
                    filteredSlots.map((slot) => (
                      <tr key={slot.id}>

                        <td className="slot-id">
                          #{slot.id}
                        </td>

                        <td className="slot-number">
                          {slot.slotNumber}
                        </td>

                        <td>
                          <span className="slot-vehicle-type">
                            {slot.vehicleType}
                          </span>
                        </td>

                        <td>{slot.parkingZoneId}</td>

                        <td className="slot-zone-name">
                          {slot.zoneName}
                        </td>

                        <td>
                          <span className={`slot-status ${
                            slot.slotStatus === "AVAILABLE"
                              ? "slot-available"
                              : "slot-occupied"
                          }`}>
                            <span className="slot-status-dot"></span>
                            {slot.slotStatus}
                          </span>
                        </td>

                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan="6" className="no-slots">
                        No parking slots found
                      </td>
                    </tr>
                  )}
                </tbody>

              </table>
            </div>

            <div className="slots-table-footer">
              Showing {filteredSlots.length} of {slots.length} slots
            </div>

          </div>
        )}

      </main>
    </div>
  );
}

export default Slots;