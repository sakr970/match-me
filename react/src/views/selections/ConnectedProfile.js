import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";
import { backendUrl } from "../../config";
import "../../styles/Profile.css";
import User from "./Profile/User";
import Options from "./Profile/Options";
import AboutMe from "./Profile/AboutMe";

function ConnectedProfile() {
  const { userId } = useParams(); // user ID from the URL
  const navigate = useNavigate();
  const [user, setUser] = useState(null);
  const [location, setLocation] = useState({ latitude: null, longitude: null });
  const [bio, setBio] = useState("");
  const [likes, setLikes] = useState([]);

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const response = await authFetch(
          `${backendUrl}/users/${userId}/profile`
        );
        if (response.status === 403 || response.status === 404) {
          navigate("/not-found"); // or show message
          return;
        }
        const data = await response.json();
        setUser(data);
        setBio(data.bio);
        setLikes(data.likes || []);
        setLocation({
          latitude: data.latitude,
          longitude: data.longitude,
          city: data.location,
        });
      } catch (err) {
        console.error("Failed to load connected profile", err);
      }
    };

    fetchProfile();
  }, [userId, navigate]);

  return (
    <div className="page">
      <section id="profile">
        <User user={user} location={location} />
      </section>
      <section id="edit" className="readonly-section">
        <div className="photo-preview">
          <img
            src={`data:image/jpeg;base64,${user?.profilePictureBase64}`}
            alt="Profile"
          />
        </div>
        <AboutMe bio={bio} readOnly={true} />
        <Options
          selectedFood={likes[0]}
          selectedSport={likes[1]}
          selectedMovie={likes[2]}
          selectedMusic={likes[3]}
          selectedAnimal={likes[4]}
          selectedVacation={likes[5]}
          selectedSeason={likes[6]}
          selectedCar={likes[7]}
          selectedPet={likes[8]}
          selectedBeverage={likes[9]}
          readOnly={true}
        />
      </section>
    </div>
  );
}

export default ConnectedProfile;
