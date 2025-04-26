import React, { useState, useEffect } from "react";
import { authFetch } from "../../auth/authFetch";
import { backendUrl } from "../../config";
import "../../styles/OtherProfile.css";

const OtherProfile = ({ userId, onBack, onOpenChat }) => {
  const [userData, setUserData] = useState(null);
  const [conversationId, setConversationId] = useState(null);

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const response = await authFetch(
          `${backendUrl}/users/${userId}/profile`
        );
        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }
        const data = await response.json();
        setUserData(data);
      } catch (error) {
        console.error("Error fetching profile:", error);
      }
    };

    const fetchConversation = async () => {
      try {
        const response = await authFetch(`${backendUrl}/inbox/conversations`);
        if (response.ok) {
          const conversations = await response.json();
          const conversation = conversations.find(c => c.user1Id === userId || c.user2Id === userId);
          if (conversation) {
            setConversationId(conversation.id);
          }
        }
      }catch (error) {
        console.error("Errpr fetching conversation: ", error);
      }
    };

    if (userId) {
      fetchProfile();
      fetchConversation();
    }
  }, [userId]);
  
  const handleChatClick = () => {
    if (conversationId && onOpenChat) {
      onOpenChat(conversationId);
    }
  }

  if (!userData) return <div className="page">Loading user data...</div>;

  return (
    <div className="page">
      <div id="data">
        <img
          src={
            userData.profilePicture
              ? `data:image/png;base64,${userData.profilePicture}`
              : "/default-avatar.png"
          }
          alt="Profile"
        />
        <div id="contact">
          <b>Username:</b>
          <br />
          {userData.username}
        </div>

        <div id="bio">
          <b>Bio:</b>
          <br />"{userData.bio}"
        </div>

        <div id="likes">
          <b>Likes:</b> {userData.likes?.join(", ")}
        </div>

        <div id="location">
          <b>City:</b> {userData.city}
        </div>

        <div style={{ gridColumn: "1 / -1" }}>
          <button id="change" onClick={onBack}>
            ← Back
          </button>
          {conversationId && (
            <button id="chatFromProfile" onClick={handleChatClick}>
              Chat
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default OtherProfile;
