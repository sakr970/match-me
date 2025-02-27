import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import "../styles/UserPage.css";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function UserPage() {
  const [userData, setUserData] = useState(null);
  const navigate = useNavigate();
  const token = localStorage.getItem("token");

  useEffect(() => {
 
    const fetchData = async () => {
      try {
        const response = await fetch(`${backendUrl}/users/me`, {
          method: "GET",
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        });
        if (!response.ok) { 
          // Token has expired or is invalid
          console.log("Unauthorized or expired token. Removing token and redirecting to login.");
          localStorage.removeItem("token");
          navigate("/login");
          return;
        }
        const data = await response.json();
        setUserData(data);
      } catch (error) {
        console.error("Error fetching user data:", error);
      }
    };
    

    fetchData();
  }, [token]);
  

  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/login");
  };

  return (
    <div className="userPage">
      <h1>User Page</h1>
      {userData ? (
        <div>
          <p>Welcome, {userData.username}!</p>
          <p>Email: {userData.email}</p>
        </div>
      ) : (
        <p>Loading user data...</p>
      )}
      <header className="buttons">
        <button>
          <img src="/profile.png" alt="Profile" />
        </button>
        <button>
          <img src="/chat.png" alt="Chat" />
        </button>
        <button>
          <img src="/connections.png" alt="Connections" />
        </button>
        <button>
          <img src="/options.png" alt="Options" />
        </button>
        <button onClick={handleLogout}>
          <img src="/logout.png" alt="Logout" />
        </button>
      </header>
    </div>
  );
}

export default UserPage;
