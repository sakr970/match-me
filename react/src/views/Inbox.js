import React, { useEffect, useState } from "react";
import { authFetch } from "../auth/authFetch";
import "../styles/Inbox.css";

function Inbox() {
    const [conversations, setConversations] = useState([]);
    const [userData, setUserData] = useState(null);
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    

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

    return (
        <div className="inbox">
            <h1>Inbox</h1>
            {conversations.length > 0 ? (
                <ul>
                    {conversations.map((conversation) => (
                        <li key={conversation.id}>
                            {conversation.user1Username === userData?.username
                                ? conversation.user2Username
                                : conversation.user1Username}
                        </li>
                    ))}
                </ul>
            ) : (
                <p>No conversations found.</p>
            )}
        </div>
    );
}

export default Inbox;