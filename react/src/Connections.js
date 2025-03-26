import React, { useEffect, useState } from "react";
import { authFetch } from "./auth/authFetch";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function Connections() {
  const [connections, setConnections] = useState([]);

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

    // Listen for connection update events
    const updateHandler = () => fetchConnections();
    window.addEventListener("updateConnection", updateHandler);

    return () => window.addEventListener("updateConnection", updateHandler);
  }, []);

  return (
    <div>
      <h2 className="text-xl mb-2">Connections</h2>
      {connections.length === 0 && <p>No connections found</p>}
      <ul>
        {connections.map((username) => (
          <li key={username} className="p-2 border-b">
            {username}
          </li>
        ))}
      </ul>
    </div>
  );
}

export default Connections;
