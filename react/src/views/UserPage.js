import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import "../styles/UserPage.css";
import Options from "./selections/Option.js";
import Chat from "./selections/Chat.js";
import Connections from "./selections/Connections.js";
import Profile from "./selections/Profile/Profile.js";
import ConnectedProfile from "./selections/ConnectedProfile.js";
import Swal from "sweetalert2";

function UserPage() {
  const navigate = useNavigate();
  const [screen, setScreen] = useState("profile");
  const [viewedUser, setViewedUser] = useState(null);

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
      navigate("/signin");
    }
  };

  const handleProfileClick = () => {
    setScreen("profile");
  };

  const handleChatClick = () => {
    setScreen("chat");
  };

  const handleConnectionsClick = () => {
    setScreen("connections");
  };

  const handleOptionsClick = () => {
    setScreen("options");
  };

  const handleViewProfile = (user) => {
    setViewedUser(user);
    setScreen("viewProfile");
  };

  const renderScreen = () => {
    switch (screen) {
      case "profile":
        return <Profile />;
      case "chat":
        return <Chat />;
      case "connections":
        return <Connections onViewProfile={handleViewProfile} />;
      case "options":
        return <Options />;
      case "viewProfile":
        return (
          <ConnectedProfile
            user={viewedUser}
            onBack={() => setScreen("connections")}
          />
        );
      default:
        return <Profile />;
    }
  };

  return (
    <div className="userPage">
      <div className="screen">{renderScreen()}</div>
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
