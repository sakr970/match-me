import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import "../styles/UserPage.css";
import Options from "./selections/Option.js";
import Connections from "./selections/Connections.js";
import OtherProfile from "./selections/OtherProfile.js";
import Profile from "./selections/UserProfile/Profile.js";
import Inbox from "./selections/messaging/Inbox.js";
import Chat from "./selections/messaging/Chat.js";
import Swal from "sweetalert2";
import { useUnreadMessages } from "./selections/messaging/UnreadMessagesContext.js";

function UserPage() {
  const navigate = useNavigate();
  const [screen, setScreen] = useState("profile");
  const [activeConversationId, setActiveConversationId] = useState(null);
  const { totalUnread } = useUnreadMessages();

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
      window.dispatchEvent(new Event("tokenRemoved"));
      navigate("/signin");
    }
  };

  const handleProfileClick = () => {
    setScreen({ name: "profile" });
  };

  const handleOpenChat = (conversationId) => {
    setActiveConversationId(conversationId);
    setScreen({ name: "chat" });
  };
  const handleConnectionsClick = () => {
    setScreen({ name: "connections" });
  };

  const handleOptionsClick = () => {
    setScreen({ name: "options" });
  };

  const renderScreen = () => {
    switch (screen.name) {
      case "profile": return <Profile />;
      case "inbox": return <Inbox onOpenChat={handleOpenChat} />;
      case "chat": return activeConversationId ? (
        <Chat conversationId={activeConversationId} onViewOtherProfile={(id) => setScreen({ name: "otherProfile", userId: id }) }/>
      ) : (
        <Inbox onOpenChat={handleOpenChat} />
      );
      case "connections": return (
        <Connections
          onViewOtherProfile={(id) =>
            setScreen({ name: "otherProfile", userId: id })
          }
        />
      );
      case "otherProfile": return (
        <OtherProfile
          userId={screen.userId}
          onBack={() => setScreen({ name: "connections" })}
          onOpenChat={handleOpenChat}
        />
      );
      case "options": return <Options />;
      default: return <Profile />;
    }
  };

  return (
    <div className="userPage">
      <div className="screen">{renderScreen()}</div>
      <header className="buttons">
        <button onClick={handleProfileClick}>
          <img src="/profile.png" alt="Profile" />
        </button>
        <button
          onClick={() => setScreen({ name: "inbox" })}
          className={`inbox-button ${screen.name === "inbox" ? "active" : ""}`}
        >
          <img src="/chat.png" alt="Chat" />
          {totalUnread > 0 && <span className="unread-badge">{totalUnread}</span>}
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