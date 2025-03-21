import React, { useEffect, useState } from "react";
import { authFetch } from "../auth/authFetch";

function Inbox() {
    const [conversations, setConversations] = useState([]);
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

    useEffect(() => {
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
    }, []);

    return (
        <div className="inbox">
            <h1>Inbox</h1>
            {conversations.length > 0 ? (
                <ul>
                    {conversations.map((conversation) => (
                        <li key={conversation.id}>{conversation.title}</li>
                    ))}
                </ul>
            ) : (
                <p>No conversations found.</p>
            )}
        </div>
    );
}

export default Inbox;