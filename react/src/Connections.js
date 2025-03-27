import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "./auth/authFetch";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function Connections() {
  const [connections, setConnections] = useState([]);
  const navigate = useNavigate();

  const fetchConnections = async () => {
    try {
      const response = await authFetch(`${backendUrl}/connections`);
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      const data = await response.json();
      console.log("Connections fetched", data);
      setConnections(data);
    } catch (error) {
      console.error("Error fetching connections", error);
    }
  };

  useEffect(() => {
    fetchConnections();
    const updateHandler = () => fetchConnections();
    window.addEventListener("updateConnections", updateHandler);

    return () => window.removeEventListener("updateConnections", updateHandler);
  }, []);

  return (
    <div>
      <h2 className="text-xl mb-2">Connections</h2>
      {connections.length === 0 ? (
        <p>No connections found</p>
      ) : (
        <ul>
          {connections.map(({ userId, username }) => (
            <li key={userId} className="p-2 border-b">
              <span>{username}</span>
              <button onClick={() => navigate(`/profile/${userId}`)}>
                View Profile
              </button>
              <button onClick={() => navigate(`/chat/${userId}`)}>Chat</button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default Connections;
