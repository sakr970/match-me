import React, { useState, useEffect } from "react";

const Recommendations = () => {
  const [recommendations, setRecommendations] = useState([]);
  const [connections, setConnections] = useState([]);
  const userId = 1; // TODO: Get the user ID from the session
  const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

  useEffect(() => {
    fetch(`${backendUrl}/recommendations`)
      .then((response) => response.json())
      .then((data) => setRecommendations(data))
      .catch((error) =>
        console.error("Error fetching recommendations:", error)
      );

    fetch(`${backendUrl}/connections`)
      .then((response) => response.json())
      .then((data) => setConnections(data))
      .catch((error) => console.error("Error fetching connections:", error));
  }, []);

  const handleConnect = (receiverId) => {
    fetch(`${backendUrl}/connections/${receiverId}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ requesterId: userId }),
    }).then(() => {
      setRecommendations(recommendations.filter((r) => r.id !== receiverId));
    });
  };

  const handleAccept = (connectionId) => {
    fetch(`${backendUrl}/connection/${connectionId}/accept`, {
      method: "POST",
    }).then(() => {
      setConnections(
        connectionId.map((c) =>
          c.id === connectionId ? { ...c, status: "CONNECTED" } : c
        )
      );
    });
  };

  const handleDecline = (connectionId) => {
    fetch(`${backendUrl}/connection/${connectionId}/decline`, {
      method: "POST",
    }).then(() => {
      setConnections(connectionId.filter((c) => c.id === connectionId));
    });
  };

  return (
    <div>
      <h2>Recommended Connections</h2>
      {recommendations.map((user) => (
        <div key={user.id} className="recommendation-card">
          <p>{user.username}</p>
          <button onClick={() => handleConnect(user.id)}>Connect</button>
        </div>
      ))}

      <h2>Pending Connections</h2>
      {connections.map((conn) =>
        conn.status === "PENDING" ? (
          <div key={conn.id} className="connection-card">
            <p>{conn.requester.username}</p>
            <button onClick={() => handleAccept(conn.id)}>Accept</button>
            <button onClick={() => handleDecline(conn.id)}>Decline</button>
          </div>
        ) : null
      )}

      <h2>Connected Users</h2>
      {connections.map((conn) =>
        conn.status === "CONNECTED" ? (
          <div key={conn.id} className="connection-card">
            <p>{conn.requester.username}</p>
            <span>✅ Connected</span>
          </div>
        ) : null
      )}
    </div>
  );
};

export default Recommendations;
