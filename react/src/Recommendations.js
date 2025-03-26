import React, { useState, useEffect } from "react";
import { authFetch } from "./auth/authFetch";
import "./styles/UserPage.css";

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
      setRecommendations((prev) =>
        prev.map((rec) =>
          rec.userId === userId ? { ...rec, status: "processing" } : rec
        )
      );
      const responseApi = await authFetch(
        `${backendUrl}/connections/respond?otherUserId=${userId}&response=${response}`,
        {
          method: "POST",
        }
      );
      if (!responseApi.ok) {
        throw new Error(`HTTP error! Status: ${responseApi.status}`);
      }
      const data = await responseApi.json();
      console.log("Response received:", data);

      setRecommendations((prev) => prev.filter((rec) => rec.userId !== userId)); // Refresh recommendations after response.
      window.dispatchEvent(new Event("updateConnections")); // Notify connections to update
    } catch (error) {
      console.error("Error sending response", error);
    }
  };

  return (
    <div className="max-w-3xl mx-auto p-6 bg-white shadow-lg rounded-lg">
      <h2 className="text-2xl font-semibold text-gray-800 mb-4">
        Recommendations
      </h2>
      {recommendations.length === 0 ? (
        <p className="text-gray-500">No recommendations available</p>
      ) : (
        <ul className="space-y-4">
          {recommendations.map(({ userId, username }) => (
            <li
              key={userId}
              className="flex justify-between items-center p-4 bg-gray-100 rounded-lg shadow"
            >
              <span className="text-lg font-medium text-gray-700">
                {username}
              </span>
              <div className="flex space-x-3">
                <button
                  onClick={() => handleResponse(userId, "ACCEPTED")}
                  className="bg-green-500 hover:bg-green-600 text-white px-3 py-1 rounded-lg transition"
                >
                  Accept
                </button>
                <button
                  onClick={() => handleResponse(userId, "DECLINED")}
                  className="bg-red-500 hover:bg-red-600 text-white px-3 py-1 rounded-lg transition"
                >
                  Decline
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
