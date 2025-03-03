import React, { useState, useEffect } from "react";
import axios from "axios";

const RecommendationPage = () => {
  const [recommendations, setRecommendations] = useState([]);
  const token = localStorage.getItem("token");

  useEffect(() => {
    axios
      .get("/recommendations", {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((response) => setRecommendations(response.data))
      .catch((error) =>
        console.error("Error fetching recommendations:", error)
      );
  }, [token]);

  const handleAccept = (userId) => {
    axios
      .post(`/recommendations/${userId}/accept`, null, {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((response) =>
        setRecommendations(recommendations.filter((r) => r.userId !== userId))
      )
      .catch((error) =>
        console.error("Error accepting recommendation:", error)
      );
  };

  const handleDecline = (userId) => {
    axios
      .post(`/recommendations/${userId}/decline`, null, {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((response) =>
        setRecommendations(recommendations.filter((r) => r.userId !== userId))
      )
      .catch((error) =>
        console.error("Error declining recommendation:", error)
      );
  };

  return (
    <div>
      <h1>Recommended Matches</h1>
      {recommendations.length === 0 && <p>No new recommendations available.</p>}
      <ul>
        {recommendations.map((rec) => (
          <li key={rec.userId}>
            <p>{rec.username}</p>
            <button onClick={() => handleAccept(rec.userId)}>Accept</button>
            <button onClick={() => handleDecline(rec.userId)}>Decline</button>
          </li>
        ))}
      </ul>
    </div>
  );
};

export default RecommendationPage;
