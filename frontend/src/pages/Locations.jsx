import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import "./Locations.css";

function Locations() {
  const [locations, setLocations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetchLocations();
  }, []);

  const fetchLocations = async () => {
    try {
      const response = await API.get("/admin/locations", {
        headers: {
          Authorization: `Bearer ${sessionStorage.getItem("token")}`
        }
      });

      setLocations(response.data);
    } catch (err) {
      setError("Unable to load parking locations. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const filteredLocations = locations.filter((location) =>
    [
      location.locationName,
      location.locationType,
      location.address,
      location.description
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
            <h1>Parking Locations Management</h1>
            <p>Manage all SmartPark parking locations</p>
          </div>
        </div>

        <div className="locations-section-header">
          <div>
            <h2>All Parking Locations</h2>
            <p>Total Registered Locations: {locations.length}</p>
          </div>

          <div className="locations-search">
            <span>⌕</span>
            <input
              type="text"
              placeholder="Search location name, type or address..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading && (
          <div className="locations-message">
            Loading parking locations...
          </div>
        )}

        {error && (
          <div className="locations-error">{error}</div>
        )}

        {!loading && !error && (
          <div className="locations-table-card">

            <div className="locations-table-wrapper">
              <table className="locations-table">

                <thead>
                  <tr>
                    <th>LOCATION ID</th>
                    <th>LOCATION NAME</th>
                    <th>TYPE</th>
                    <th>ADDRESS</th>
                    <th>LATITUDE</th>
                    <th>LONGITUDE</th>
                    <th>STATUS</th>
                  </tr>
                </thead>

                <tbody>
                  {filteredLocations.length > 0 ? (
                    filteredLocations.map((location) => (
                      <tr key={location.id}>

                        <td className="location-id">
                          #{location.id}
                        </td>

                        <td className="location-name">
                          {location.locationName}
                        </td>

                        <td>
                          <span className="location-type">
                            {location.locationType}
                          </span>
                        </td>

                        <td className="location-address">
                          {location.address}
                        </td>

                        <td>{location.latitude}</td>

                        <td>{location.longitude}</td>

                        <td>
                          <span className={`location-status ${
                            location.active
                              ? "location-active"
                              : "location-inactive"
                          }`}>
                            <span className="location-status-dot"></span>
                            {location.active ? "Active" : "Inactive"}
                          </span>
                        </td>

                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan="7" className="no-locations">
                        No parking locations found
                      </td>
                    </tr>
                  )}
                </tbody>

              </table>
            </div>

            <div className="locations-table-footer">
              Showing {filteredLocations.length} of {locations.length} locations
            </div>

          </div>
        )}

      </main>
    </div>
  );
}

export default Locations;