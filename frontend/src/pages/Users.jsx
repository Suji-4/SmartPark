import { useEffect, useState } from "react";
import Sidebar from "../components/Sidebar";
import API from "../services/api";
import "./Users.css";

function Users() {

  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      const response = await API.get("/admin/users", {
        headers: {
          Authorization: `Bearer ${sessionStorage.getItem("token")}`
        }
      });

      setUsers(response.data);

    } catch (err) {
      setError("Unable to load users. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const filteredUsers = users.filter((user) =>
    user.name?.toLowerCase().includes(search.toLowerCase()) ||
    user.email?.toLowerCase().includes(search.toLowerCase()) ||
    user.role?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="dashboard-layout">

      <Sidebar />

      <main className="dashboard-main">

        <div className="dashboard-header">
          <div>
            <h1>Users Management</h1>
            <p>Manage all registered SmartPark users</p>
          </div>
        </div>

        <div className="users-section-header">

          <div>
            <h2>All Users</h2>
            <p>Total Registered Users: {users.length}</p>
          </div>

          <div className="users-search">
            <span>⌕</span>
            <input
              type="text"
              placeholder="Search name, email or role..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>

        </div>

        {loading && (
          <div className="users-message">
            Loading users...
          </div>
        )}

        {error && (
          <div className="users-error">
            {error}
          </div>
        )}

        {!loading && !error && (

          <div className="users-table-card">

            <div className="users-table-wrapper">

              <table className="users-table">

                <thead>
                  <tr>
                    <th>USER ID</th>
                    <th>NAME</th>
                    <th>EMAIL ADDRESS</th>
                    <th>PHONE NUMBER</th>
                    <th>ROLE</th>
                    <th>STATUS</th>
                    <th>JOINED DATE</th>
                  </tr>
                </thead>

                <tbody>

                  {filteredUsers.length > 0 ? (

                    filteredUsers.map((user) => (

                      <tr key={user.id}>

                        <td className="user-id">
                          #{user.id}
                        </td>

                        <td>
                          <div className="user-name-cell">
                            <div className="user-avatar">
                              {user.name?.charAt(0).toUpperCase()}
                            </div>

                            <span className="user-name">
                              {user.name}
                            </span>
                          </div>
                        </td>

                        <td className="user-email">
                          {user.email}
                        </td>

                        <td>
                          {user.phoneNumber || "N/A"}
                        </td>

                        <td>
                          <span className={`role-badge ${
                            user.role === "ADMIN" ? "role-admin" : "role-user"
                          }`}>
                            {user.role}
                          </span>
                        </td>

                        <td>
                          <span className={`status-badge ${
                            user.active ? "status-active" : "status-inactive"
                          }`}>
                            <span className="status-dot"></span>
                            {user.active ? "Active" : "Inactive"}
                          </span>
                        </td>

                        <td>
                          {user.createdAt
                            ? new Date(user.createdAt).toLocaleDateString("en-IN")
                            : "N/A"}
                        </td>

                      </tr>

                    ))

                  ) : (

                    <tr>
                      <td colSpan="7" className="no-users">
                        No users found
                      </td>
                    </tr>

                  )}

                </tbody>

              </table>

            </div>

            <div className="users-table-footer">
              Showing {filteredUsers.length} of {users.length} users
            </div>

          </div>

        )}

      </main>

    </div>
  );
}

export default Users;