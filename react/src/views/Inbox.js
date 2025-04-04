import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../auth/authFetch";
import "../styles/Inbox.css";
import StatusIndicator from '../resusable-components/StatusIndicator';

function Inbox() {
    const [conversations, setConversations] = useState([]);
    const [userData, setUserData] = useState(null);
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const navigate = useNavigate();
    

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

    const handleLogout = () => {
        localStorage.removeItem("token");
        window.dispatchEvent(new Event('tokenRemoved'));
        navigate("/login");
    };

    

    return (
        <div className="inbox">
            <h1>Inbox</h1>
            {conversations.length > 0 ? (
                <ul>
                    {conversations.map((conversation) => (
                        <li key={conversation.id} onClick={() => navigate(`/chat/${conversation.id}`)}>
                            <img src="/profile.png" alt="Profile" className="profile-pic"/>
                            <div className="conversation-details">
                                <span className="username">
                                    {conversation.user1Username === userData?.username
                                        ? conversation.user2Username
                                        : conversation.user1Username}
                                </span>
                                <StatusIndicator
                                    userId={conversation.user1Username === userData.username
                                        ? conversation.user2Id
                                        : conversation.user2Id
                                    }
                                />
                                <span className="message-preview">
                                    <p>Latest message preview placeholder</p>
                                </span>
                            </div>
                        </li>
                    ))}
                </ul>
            ) : (
                <p>No conversations found.</p>
            )}

            <header className="buttons">
                <button>
                    <img src="/profile.png" alt="Profile" />
                </button>
                <button onClick={() => navigate("/inbox")}>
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

export default Inbox;