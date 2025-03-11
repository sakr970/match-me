import React, { useState, useEffect } from "react";
import axios from "axios";

const RecommendationPage = () => {
  const [recommendations, setRecommendations] = useState([]);
  const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

  useEffect(() => {
    axios
      .get(`${backendUrl}/recommendations`)
      .then((response) => setRecommendations(response.data))
      .catch((error) =>
        console.error("Error fetching recommendations:", error)
      );
  }, [backendUrl]);

  const handleAccept = (userId) => {
    axios
      .post(`${backendUrl}/recommendations/${userId}/accept`)
      .then(() => {
        setRecommendations((prevRecommendations) =>
          prevRecommendations.filter((r) => r.userId !== userId)
        );
      })
      .catch((error) =>
        console.error("Error declining recommendation:", error)
      );
  };

  const handleDecline = (userId) => {
    axios
      .post(`${backendUrl}/recommendations/${userId}/decline`)
      .then(() => {
        setRecommendations((prevRecommendations) =>
          prevRecommendations.filter((r) => r.userId !== userId)
        );
      })
      .catch((error) =>
        console.error("Error declining recommendation:", error)
      );
  };

  return (
    <div>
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

export default RecommendationPage;
