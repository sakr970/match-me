import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";
import "../../styles/ConnectionPage.css";
import { backendUrl } from "../../config";
import Swal from "sweetalert2";

function Connections({ onViewOtherProfile }) {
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
      fetchRecommendations();
      fetchOutstanding();
      window.dispatchEvent(new Event("updateConnections"));
      Swal.fire({
        title: "Response Sent",
        text: `You ${response.toLowerCase()}ed the recommendation.`,
        icon: "success",
      });
    } catch (error) {
      console.error("Error sending response", error);
    }
  };

  const disconnectUser = async (userId) => {
    const result = await Swal.fire({
      title: "Are you sure?",
      text: "Do you really want to disconnect from this user?",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Yes, disconnect",
      cancelButtonText: "No, cancel",
    });
    if (result.isConfirmed) {
      try {
        const response = await authFetch(
          `${backendUrl}/connections/disconnect?otherUserId=${userId}`,
          {
            method: "POST",
          }
        );
        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }
        fetchConnections();
        Swal.fire({
          title: "Disconnected",
          text: "User has been removed from your connections.",
          icon: "success",
        });
      } catch (error) {
        console.error("Error disconnecting user:", error);
        Swal.fire({
          title: "Error",
          text: "Could not disconnect. Please try again later.",
          icon: "error",
        });
      }
    }
  };

  const viewProfile = async (userId) => {
    try {
      // const response = await authFetch(`${backendUrl}/users/${userId}/profile`);
      // if (response.status === 403) {
      //   Swal.fire({
      //     title: "Access Denied",
      //     text: "You can only view profiles of users you're connected with or have pending connections.",
      //     icon: "error",
      //   });
      //   return;
      // }
      // if (!response.ok) {
      //   throw new Error(`HTTP error! Status: ${response.status}`);
      // }
      // const data = await response.json();
      //navigate(`/users/${userId}/profile`);
      onViewOtherProfile(userId);
    } catch (error) {
      console.error("Error fetching profile:", error);
      Swal.fire({
        title: "Error",
        text: "Could not load profile. Please try again later.",
        icon: "error",
      });
    }
  };

  return (
    <div className="container">
      {/* Recommendations Section */}
      <div className="section">
        <h2 onClick={() => setShowRecommendations(!showRecommendations)}>
          Recommendations ({recommendations.length})
        </h2>
        {showRecommendations && (
          <div className="list-container">
            <ul>
              {recommendations.length === 0 ? (
                <p>No recommendations available</p>
              ) : (
                recommendations.map(({ userId, username, profilePicture }) => (
                  <li key={userId}>
                    <img
                      src={
                        profilePicture
                          ? `data:image/png;base64, ${profilePicture}`
                          : "/default-avatar.png"
                      }
                      alt={`${username}'s profile`}
                      className="profile-picture"
                    />
                    <span className="username">{username}</span>
                    <div className="button-group">
                      <button onClick={() => viewProfile(userId)}>
                        Profile
                      </button>
                      <button
                        onClick={() => handleResponse(userId, "ACCEPTED")}
                      >
                        Connect
                      </button>
                      <button
                        onClick={() => handleResponse(userId, "DECLINED")}
                      >
                        Ignore
                      </button>
                    </div>
                  </li>
                ))
              )}
            </ul>
          </div>
        )}
      </div>

      {/* Outstanding Section */}
      <div className="section">
        <h2 onClick={() => setShowOutstanding(!showOutstanding)}>
          Outstanding ({outstanding.length})
        </h2>
        {showOutstanding && (
          <div className="list-container">
            <ul>
              {outstanding.length === 0 ? (
                <p>No outstanding recommendations available</p>
              ) : (
                outstanding.map(({ userId, username, profilePicture }) => (
                  <li key={userId}>
                    <img
                      src={
                        profilePicture
                          ? `data:image/png;base64, ${profilePicture}`
                          : "/default-avatar.png"
                      }
                      alt={`${username}'s profile`}
                      className="profile-picture"
                    />
                    <span className="username">{username}</span>
                    <div className="button-group">
                      <button onClick={() => viewProfile(userId)}>
                        Profile
                      </button>
                      <button
                        onClick={() => handleResponse(userId, "ACCEPTED")}
                      >
                        Connect
                      </button>
                      <button
                        onClick={() => handleResponse(userId, "DECLINED")}
                      >
                        Ignore
                      </button>
                    </div>
                  </li>
                ))
              )}
            </ul>
          </div>
        )}
      </div>

      {/* Connections Section */}
      <div className="section">
        <h2 onClick={() => setShowConnections(!showConnections)}>
          Connections ({connections.length})
        </h2>
        {showConnections && (
          <div className="list-container">
            <ul>
              {connections.length === 0 ? (
                <p>No connections found</p>
              ) : (
                connections.map(({ userId, username, profilePicture }) => (
                  <li key={userId}>
                    <img
                      src={
                        profilePicture
                          ? `data:image/png;base64, ${profilePicture}`
                          : "/default-avatar.png"
                      }
                      alt={`${username}'s profile`}
                      className="profile-picture"
                    />
                    <span className="username">{username}</span>
                    <div className="button-group">
                      <button onClick={() => viewProfile(userId)}>
                        Profile
                      </button>
                      <button onClick={() => navigate(`/chat/${userId}`)}>
                        Chat
                      </button>
                      <button onClick={() => disconnectUser(userId)}>
                        Disconnect
                      </button>
                    </div>
                  </li>
                ))
              )}
            </ul>
          </div>
        )}
      </div>
    </div>
  );
}

export default Connections;
