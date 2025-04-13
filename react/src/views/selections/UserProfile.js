import React, { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import { backendUrl } from "../../config";

const UserProfile = () => {
  const { id } = useParams();
  const [userData, setUserData] = useState(null);

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const response = await fetch(`${backendUrl}/users/${id}/profile`);
        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }
        const data = await response.json();
        setUserData(data);
      } catch (error) {
        console.error("Error fetching profile:", error);
      }
    };

    fetchProfile();
  }, [id]);

  if (!userData) return <div>Loading...</div>;

  return (
    <div>
      <h1>{userData.username}'s Profile</h1>
      <p>Email: {userData.email}</p>
    </div>
  );
};

export default UserProfile;