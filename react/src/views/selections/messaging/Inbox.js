import React, { useEffect, useState } from "react";
import { authFetch } from "../../../auth/authFetch";
import "../../../styles/Inbox.css"
import StatusIndicator from "./StatusIndicator";
import { useUnreadMessages } from '../messaging/UnreadMessagesContext';

function Inbox({ onOpenChat }) {
    const [conversations, setConversations] = useState([]);
    const [userData, setUserData] = useState(null);
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const { unreadCounts } = useUnreadMessages();
    const [otherUserProfiles, setOtherUserProfiles] = useState({});
    const DEFAULT_AVATAR = `${backendUrl}/default.png`;

    useEffect(() => {
        const fetchUserData = async () => {
            try {
                const response = await authFetch(`${backendUrl}/users/me`);
                if (response.ok) {
                    const data = await response.json();
                    setUserData(data);
                }
            } catch (error) {
                console.error("Error fetching user data: ", error);
            }
        };

        fetchUserData();

        const fetchConversations = async () => {
            try {
                const response = await authFetch(`${backendUrl}/inbox/conversations`);
                if (!response.ok) {
                    console.error("Failed to fetch conversations");
                    return;
                }
                const data = await response.json();
                setConversations(data);
            } catch (error) {
                console.error("Error fetching conversations:", error);
            }
        };

        fetchConversations();
    }, [backendUrl]);

    useEffect(() => {
        const fetchOtherUserProfiles = async () => {
            if (!userData || conversations.length === 0) return;
            
            const profilePromises = conversations.map(async (conversation) => {
                const otherUserId = conversation.user1Username === userData.username
                    ? conversation.user2Id
                    : conversation.user1Id;
                
                try {
                    const response = await authFetch(`${backendUrl}/users/${otherUserId}/profile`);
                    if (response.ok) {
                        const data = await response.json();
                        return { userId: otherUserId, profile: data };
                    }
                } catch (error) {
                    console.error(`Error fetching profile for user ${otherUserId}:`, error);
                }
                return null;
            });
            
            const profiles = await Promise.all(profilePromises);
            const profileMap = {};
            
            profiles.forEach(item => {
                if (item) {
                    profileMap[item.userId] = item.profile;
                }
            });
            
            setOtherUserProfiles(profileMap);
        };
        
        fetchOtherUserProfiles();
    }, [conversations, userData, backendUrl]);

    const handleConversationClick = (conversationId) => {
        if (onOpenChat) {
            onOpenChat(conversationId);
        }
    };

    console.log("otherUserProfiles: ", otherUserProfiles);

    return (
        <div className="inbox">
            <div className="conversation-list">
            {conversations.length > 0 ? (
                <ul>
                    {conversations.map((conversation) => {
                        const otherUserId = conversation.user1Username === userData?.username
                            ? conversation.user2Id
                            : conversation.user1Id;
                        const otherUserProfile = otherUserProfiles[otherUserId];

                        let imageUrl = DEFAULT_AVATAR;
                        if (otherUserProfile?.profilePicture) {
                            imageUrl = `${backendUrl}/profile_pictures/${otherUserProfile.profilePicture}`
                        }
                        
                        return (
                            <li key={conversation.id} onClick={() => handleConversationClick(conversation.id)}>
                                <div className="inbox-profile-container">
                                    <img 
                                        src={imageUrl}
                                        alt="Profile" 
                                        className="inbox-profile-pic"
                                        onError={(e) => {
                                            console.log("Image failed to load: ", imageUrl);
                                            e.target.src = {DEFAULT_AVATAR};
                                        }}
                                    />
                                    {unreadCounts[conversation.id] > 0 && (
                                        <div className="unread-badge">{unreadCounts[conversation.id]}</div>
                                    )}
                                </div>
                                <div className="conversation-details">
                                    <span className="username">
                                        {conversation.user1Username === userData?.username
                                            ? conversation.user2Username
                                            : conversation.user1Username}
                                    </span>
                                    <StatusIndicator
                                        userId={otherUserId}
                                    />
                                    <span className="message-preview">
                                        <p>Latest message preview placeholder</p>
                                    </span>
                                </div>
                            </li>
                        );
                    })}
                </ul>
            ) : (
                <p>You currently don't have any ongoing conversations. Go to the connections tab and connect with new people!</p>
            )}
            </div>
        </div>
    );
}

export default Inbox;