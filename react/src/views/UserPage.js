import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import "../styles/NavButtons.css"
import Profile from "./selections/Profile/Profile.js";
import Connections from "./selections/Connections.js"
import Inbox from './messaging/Inbox.js';
import Chat from "./messaging/Chat.js";
import Swal from "sweetalert2";

function UserPage() {
  const [currentView, setCurrentView] = useState("profile");
  const [activeConversationId, setActiveConversationId] = useState(null);
  const navigate = useNavigate();

  const handleOpenChat = (conversationId) => {
    setActiveConversationId(conversationId);
    setCurrentView('chat');
  }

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

  const renderView = () => {
    switch(currentView) {
      case "profile":
        return <Profile />;
      case "connections":
        return <Connections />;
      case 'inbox':
        return <Inbox onOpenChat={handleOpenChat}/>;
      case "chat":
        return activeConversationId ? <Chat conversationId={activeConversationId} onBack={() => setCurrentView("inbox")} /> : <Inbox onOpenChat={handleOpenChat} />
      default:
        return <Profile />; 
    }
  }

  return (
    <div className="userPage">
      <div className="content-container">
        {renderView()}
      </div>
      <div className="nav-buttons">
        <button
          onClick={() => setCurrentView("profile")}
          className={currentView === "profile" ? "active" : ""}
        >
          <img src="./profile.png" alt="Profile" />
        </button>
        <button 
          onClick={() => setCurrentView("inbox")}
          className={currentView === "inbox" ? "active" : ""}
        >
          <img src="/chat.png" alt="Chat" />
        </button>
        <button
          onClick={() => setCurrentView("connections")}
          className={currentView === "connections" ? "active" : ""}
        >
          <img src="/connections.png" alt="Connections" />
        </button>
        <button>
          <img src="/options.png" alt="Options" />
        </button>
        <button onClick={handleLogout}>
          <img src="/logout.png" alt="Logout" />
        </button>
      </div>
    </div>
  );
}

export default UserPage;