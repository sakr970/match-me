import React, { useState, useEffect } from "react";
import axios from "axios";

const Connection = () => {
  const [recommendations, setRecommendations] = useState([]);
  const token = localStorage.getItem("token");
  const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

  useEffect(() => {
    fetchRecommendations();
  }, []);

  const fetchRecommendations = () => {
    axios
      .get(`${backendUrl}/connections`, {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((response) => setRecommendations(response.data))
      .catch((error) =>
        console.error("Error fetching recommendations:", error)
      );
  };

  const handleAccept = (userId) => {
    axios
      .post(`${backendUrl}/connections/accept/${userId}`, null, {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then(() => {
        setRecommendations((prev) =>
          prev.filter((rec) => rec.userId !== userId)
        );
      })
      .catch((error) =>
        console.error("Error declining recommendation:", error)
      );
  };

  const handleDecline = (userId) => {
    axios
      .post(`${backendUrl}/connections/decline/${userId}`, null, {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then(() => {
        setRecommendations((prev) =>
          prev.filter((rec) => rec.userId !== userId)
        );
      })
      .catch((error) =>
        console.error("Error declining recommendation:", error)
      );
  };

  return (
    <div>
      <h2>Recommendations</h2>
      {recommendations.length === 0 ? (
        <p>No new recommendations available.</p>
      ) : (
        <ul>
          {recommendations.map((rec) => (
            <li key={rec.userId}>
              <p>{rec.username}</p>
              <button onClick={() => handleAccept(rec.userId)}>Accept</button>
              <button onClick={() => handleDecline(rec.userId)}>Decline</button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
};

export default Connection;
