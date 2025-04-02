import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../auth/authFetch";
import "../styles/ConnectionPage.css";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function Connections() {
  const [recommendations, setRecommendations] = useState([]);
  const [outstanding, setOutstanding] = useState([]);
  const [connections, setConnections] = useState([]);
  const [showRecommendations, setShowRecommendations] = useState(true);
  const [showOutstanding, setShowOutstanding] = useState(true);
  const [showConnections, setShowConnections] = useState(true);
  const navigate = useNavigate();

  const fetchRecommendations = async () => {
    try {
      const response = await authFetch(`${backendUrl}/recommendations`);
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      const data = await response.json();
      console.log("Recommendations fetched", data);
      setRecommendations(data);
    } catch (error) {
      console.error("Error fetching recommendations:", error);
    }
  };

  const fetchOutstanding = async () => {
    try {
      const response = await authFetch(`${backendUrl}/outstanding`);
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      const data = await response.json();
      console.log("Outstandings fetched", data);
      setOutstanding(data);
    } catch (error) {
      console.error("Error fetching outstandings", error);
    }
  };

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
    fetchRecommendations();
    fetchOutstanding();
    fetchConnections();
    const updateHandler = () => fetchConnections();
    window.addEventListener("updateConnections", updateHandler);
    return () => window.removeEventListener("updateConnections", updateHandler);
  }, []);

  const handleResponse = async (userId, response) => {
    try {
      const responseApi = await authFetch(
        `${backendUrl}/connections/respond?otherUserId=${userId}&response=${response}`,
        {
          method: "POST",
        }
      );
      if (!responseApi.ok) {
        throw new Error(`HTTP error! Status: ${responseApi.status}`);
      }
      fetchRecommendations(); // Refresh recommendations after response.
      fetchOutstanding();
      window.dispatchEvent(new Event("updateConnections")); // Notify connections to update
    } catch (error) {
      console.error("Error sending response", error);
    }
  };

  return (
    <div className="connections-container">
      {/* Recommendations Section */}
      <h2
        className="section-header"
        onClick={() => setShowRecommendations(!showRecommendations)}
      >
        Recommendations ({recommendations.length})
      </h2>
      {showRecommendations && (
        <ul className="scrollable-list">
          {recommendations.length === 0 ? (
            <p>No recommendations available</p>
          ) : (
            recommendations.map(({ userId, username }) => (
              <li className="list-item" key={userId}>
                <span>{username}</span>
                <button onClick={() => handleResponse(userId, "ACCEPTED")}>
                  Connect
                </button>
                <button onClick={() => handleResponse(userId, "DECLINED")}>
                  Ignore
                </button>
              </li>
            ))
          )}
        </ul>
      )}

      {/* Outstanding Section */}
      <h2
        className="section-header"
        onClick={() => setShowOutstanding(!showOutstanding)}
      >
        Outstanding recommendations ({outstanding.length})
      </h2>
      {showOutstanding && (
        <ul className="scrollable-list">
          {outstanding.length === 0 ? (
            <p>No outstanding recommendations available</p>
          ) : (
            outstanding.map(({ userId, username }) => (
              <li className="list-item" key={userId}>
                <span>{username}</span>
                <button onClick={() => handleResponse(userId, "ACCEPTED")}>
                  Connect
                </button>
                <button onClick={() => handleResponse(userId, "DECLINED")}>
                  Ignore
                </button>
              </li>
            ))
          )}
        </ul>
      )}

      {/* Connections Section */}
      <h2
        className="section-header"
        onClick={() => setShowConnections(!showConnections)}
      >
        Connections ({connections.length})
      </h2>
      {showConnections && (
        <ul className="scrollable-list">
          {connections.length === 0 ? (
            <p>No connections found</p>
          ) : (
            connections.map(({ userId, username }) => (
              <li className="list-item" key={userId}>
                <span>{username}</span>
                <button onClick={() => navigate(`/profile/${userId}`)}>
                  View Profile
                </button>
                <button onClick={() => navigate(`/chat/${userId}`)}>
                  Chat
                </button>
              </li>
            ))
          )}
        </ul>
      )}
    </div>
  );
}

export default Connections;
