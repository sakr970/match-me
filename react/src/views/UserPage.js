import React, { useEffect, useState } from "react";
import { authFetch } from "../auth/authFetch";
import { useNavigate } from "react-router-dom";
const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function UserPage() {
  const [userData, setUserData] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchUserData = async () => {
      const response = await authFetch("http://localhost:8080/users/me");
      if (response.ok) {
        const data = await response.json();
        setUserData(data);
      }
    };

    fetchUserData();
  }, []);
  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/login");
  };
  return (
    <div>
      <h1>User Page</h1>
      {userData ? (
        <div>
          <p>Welcome, {userData.username}!</p>
          <p>Email: {userData.email}</p>
        </div>
      ) : (
        <p>Loading user data...</p>
      )}
      <button onClick={handleLogout}>Log out</button>
    </div>
  );
}

export default UserPage;