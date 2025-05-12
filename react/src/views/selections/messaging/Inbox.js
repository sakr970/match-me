import React, { useEffect, useState, useCallback } from "react";
import { authFetch } from "../../../auth/authFetch";
import "../../../styles/Inbox.css"
import StatusIndicator from "./StatusIndicator";
import { useUnreadMessages } from '../messaging/UnreadMessagesContext';
import { useWebSocket } from "../../../WebSocketContext";

function Inbox({ onOpenChat }) {
    const [conversations, setConversations] = useState([]);
    const [userData, setUserData] = useState(null);
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const { unreadCounts } = useUnreadMessages();
    const [otherUserProfiles, setOtherUserProfiles] = useState({});
    const [latestMessages, setLatestMessages] = useState({});
    const { currentUser, subscribe, isConnected } = useWebSocket();

    const fetchConversations = useCallback(async () => {
        try {
            const conversationsResponse = await authFetch(`${backendUrl}/inbox/conversations`);
            if (conversationsResponse.ok) {
                const data = await conversationsResponse.json();
                const sortedConversations = data.sort((a, b) => {
                    const timestampA = a.lastMessageTimestamp ? new Date(a.lastMessageTimestamp) : new Date(0);
                    const timestampB = b.lastMessageTimestamp ? new Date(b.lastMessageTimestamp) : new Date(0);
                    return timestampB - timestampA; // sorting conversations by newest first)
                })
                setConversations(sortedConversations);
            }
        } catch (error) {
            console.error("Error fetching conversations: ", error);
        }
    }, [backendUrl]);

    // initial data fetch
    useEffect(() => {
        const fetchData = async () => {
            try {
                // fetching current user data (the one we are logged in as)
                const userResponse = await authFetch(`${backendUrl}/users/me`);
                if (userResponse.ok) {
                    const data = await userResponse.json();
                    setUserData(data);
                }
                
                // fetching initial on load
                await fetchConversations();
            } catch (error) {
                console.error("Error fetching data:", error);
            }
        };

        fetchData();
    }, [backendUrl, fetchConversations]);

    useEffect(() => {
        if (!currentUser || !isConnected) return;

        //subscribing to new messages to update conversations in real time
        const unsubscribe = subscribe(`/topic/user/${currentUser.id}/unread`, () => {
            console.log("Received message update, refetching conversations");
            fetchConversations(); // when a new message is received, conversations are ordered in real time
        });

        return () => {
            if (unsubscribe) unsubscribe();
        };
    }, [currentUser, isConnected, subscribe, fetchConversations]);

    useEffect(() => {
        const fetchOtherUserProfiles = async () => {
            if (!userData || conversations.length === 0) return;
            
            const profilePromises = conversations.map(async (conversation) => {
                const otherUserId = conversation.user1Username === userData.username
                    ? conversation.user2Id
                    : conversation.user1Id;
                
                try {
                    const response = await authFetch(`${backendUrl}/users/${otherUserId}`);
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

    useEffect(() => {
        const fetchLatestMessages = async () => {
            if (!conversations.length) return;

            const messagePromises = conversations.map(async (conversation) => {
                try { 
                    const countResponse = await authFetch(`${backendUrl}/inbox/conversation/${conversation.id}/messages/count`);

                    if (countResponse.ok) {
                        const count = await countResponse.json();

                        if (count > 0) {
                            const pageSize = 20;
                            const lastPage = Math.max(0, Math.floor((count - 1) / pageSize));

                            const response = await authFetch(`${backendUrl}/inbox/conversation/${conversation.id}/messages?page=${lastPage}&size=${pageSize}`);

                            if (response.ok) {
                                const messages = await response.json();
                                if (messages && messages.length > 0) {
                                    const latestMessage = messages[messages.length -1];
                                    return {
                                        conversationId: conversation.id,
                                        message: latestMessage
                                    };
                                }
                            }
                        }
                    }
                } catch (error) {
                    console.error(`Error fetching latest message for conversation ${conversation.id}:`, error);
                }

                return {
                    conversationId: conversation.id,
                    message: null
                };
            });

            const results = await Promise.all(messagePromises);
            const messageMap = {};

            results.forEach(item => {
                messageMap[item.conversationId] = item.message;
            });

            setLatestMessages(messageMap);
        }
        fetchLatestMessages();
        
    }, [conversations, backendUrl]);

    const getOtherUserId = (conversation) => 
        conversation.user1Username === userData?.username ? conversation.user2Id : conversation.user1Id;
        
    const getOtherUsername = (conversation) => 
        conversation.user1Username === userData?.username ? conversation.user2Username : conversation.user1Username;

    const getProfileImageUrl = (otherUserId) => {
        const profile = otherUserProfiles[otherUserId];
        return profile?.profilePicture ? 
            `${backendUrl}/profile_pictures/${profile.profilePicture}` : 
            `${backendUrl}/default.png`;
    };

    const getMessagePreview = (conversationId) => {
        const message = latestMessages[conversationId];
        if (!message) return "No messages yet";

        return message.content.lenth > 40
            ? message.content.substring(0, 40) + "..."
            : message.content;
    }

    return (
        <div className="inbox">
            <div className="conversation-list">
            {conversations.length > 0 ? (
                <ul>
                    {conversations.map((conversation) => {
                        const otherUserId = getOtherUserId(conversation);
                        const imageUrl = getProfileImageUrl(otherUserId);
                        
                        return (
                            <li key={conversation.id} onClick={() => onOpenChat?.(conversation.id)}>
                                <div className="inbox-profile-container">
                                    <img 
                                        src={imageUrl}
                                        alt="Profile" 
                                        className="inbox-profile-pic"
                                        onError={(e) => {
                                            e.target.src = `${backendUrl}/default.png`;
                                        }}
                                    />
                                    {unreadCounts[conversation.id] > 0 && (
                                        <div className="unread-badge">{unreadCounts[conversation.id]}</div>
                                    )}
                                </div>
                                <div className="conversation-details">
                                    <span className="username">
                                        {getOtherUsername(conversation)}
                                    </span>
                                    <StatusIndicator userId={otherUserId} />
                                    <span className="message-preview">
                                        <p>{getMessagePreview(conversation.id)}</p>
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