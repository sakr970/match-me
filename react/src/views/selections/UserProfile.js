import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";
import { backendUrl } from "../../config";
//import "../../styles/UserProfile.css";
import Swal from "sweetalert2";

function UserProfile() {
  const { userId } = useParams();
  const [user, setUser] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const response = await authFetch(`${backendUrl}/user/${userId}`);

        if (response.status === 403) {
          Swal.fire({
            title: "Access Denied",
            text: "You can only view profiles of users you're connected with.",
            icon: "error",
          }).then(() => {
            navigate("/connections");
          });
          return;
        }

        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }

        const data = await response.json();
        setUser(data);
      } catch (error) {
        console.error("Error fetching profile:", error);
        Swal.fire({
          title: "Error",
          text: "Could not load profile. Please try again later.",
          icon: "error",
        }).then(() => {
          navigate("/connections");
        });
      }
    };

    fetchProfile();
  }, [userId, navigate]);

  if (!user) {
    return <div>Loading...</div>;
  }

  return (
    <div className="user-profile">
      <div className="profile-header">
        <h1>{user.username}</h1>
        <p>{user.city}</p>
      </div>

      <div className="profile-picture">
        {user.profilePicture && (
          <img
            src={`data:image/jpeg;base64,${user.profilePicture}`}
            alt="Profile"
          />
        )}
      </div>

      <div className="profile-bio">
        <h2>About Me</h2>
        <p>{user.bio || "No bio provided"}</p>
      </div>

      <div className="profile-likes">
        <h2>Interests</h2>
        <ul>
          {user.likes &&
            user.likes.map((like, index) => <li key={index}>{like}</li>)}
        </ul>
      </div>
    </div>
  );
}

export default UserProfile;
