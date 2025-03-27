import React, { useState, useEffect } from "react";
import { authFetch } from "./auth/authFetch";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function Recommendations() {
  const [recommendations, setRecommendations] = useState([]);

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

  useEffect(() => {
    fetchRecommendations();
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
      window.dispatchEvent(new Event("updateConnections")); // Notify connections to update
    } catch (error) {
      console.error("Error sending response", error);
    }
  };

  return (
    <div>
      <h2>Recommendations</h2>
      {recommendations.length === 0 ? (
        <p>No recommendations available</p>
      ) : (
        <ul>
          {recommendations.map(({ userId, username }) => (
            <li key={userId}>
              <span>{username}</span>
              <div>
                <button onClick={() => handleResponse(userId, "ACCEPTED")}>
                  Connect
                </button>
                <button onClick={() => handleResponse(userId, "DECLINED")}>
                  Ignore
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

export default Recommendations;
