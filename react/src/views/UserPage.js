import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import "../styles/UserPage.css";
import { authFetch } from "../auth/authFetch.js";
import Options from "./selections/options.js";
import Chat from "./selections/chat.js";
import Connections from "./selections/connections.js";
import Profile from "./selections/profile.js";
import Swal from "sweetalert2";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function UserPage() {
  const navigate = useNavigate();
  const [screen, setScreen] = useState('profile');

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await authFetch(`${backendUrl}/users/me`);
        if (!response.ok) {
          console.log("Unauthorized or expired token. Redirecting to login.");
          localStorage.removeItem("token");
          navigate("/login");
          return;
        }
      } catch (error) {
        console.error("Error fetching user data:", error);
      }
    };

    fetchData();
  }, [navigate]);

  const handleLogout = async () => {
    const result = await Swal.fire({
      title: "Do you want Log Out?",
      showCancelButton: true,
      confirmButtonText: "Yes!",
      cancelButtonText: "No!",
      confirmButtonColor: "#d33",
      cancelButtonColor: "#3085d6",
    });
    if (result.isConfirmed) {
    localStorage.removeItem("token");
    navigate("/login");
    }
  };

  const handleProfileClick = () => {
    setScreen('profile');
  };

  const handleChatClick = () => {
    setScreen('chat');
  };

  const handleConnectionsClick = () => {
    setScreen('connections');
  };

  const handleOptionsClick = () => {
    setScreen('options');
  };

  const renderScreen = () => {
    switch (screen) {
      case 'profile':
        return <Profile />;
      case 'chat':
        return <Chat />;
      case 'connections':
        return <Connections />;
      case 'options':
        return <Options />;
      default:
        return <Profile />;
    }
  };

  return (
    <div className="userPage">
      <div className="screen">
        {renderScreen()}
      </div>
      <header className="buttons">
        <button onClick={handleProfileClick}>
          <img src="/profile.png" alt="Profile" />
        </button>
        <button onClick={handleChatClick}>
          <img src="/chat.png" alt="Chat" />
        </button>
        <button onClick={handleConnectionsClick}>
          <img src="/connections.png" alt="Connections" />
        </button>
        <button onClick={handleOptionsClick}>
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
