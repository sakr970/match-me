import React, { useState, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../../../auth/authFetch";
import { backendUrl } from "../../../config";
import "../../../styles/Profile.css";
import Options, {bioOptions} from "./Options";
import Photo from "./Photo";
import AboutMe from "./AboutMe";
import User from "./User";
import Swal from "sweetalert2";

function Profile() {
  const navigate = useNavigate();
  const [selectedFood, setSelectedFood] = useState("");
  const [selectedSport, setSelectedSport] = useState("");
  const [selectedMovie, setSelectedMovie] = useState("");
  const [selectedMusic, setSelectedMusic] = useState("");
  const [selectedAnimal, setSelectedAnimal] = useState("");
  const [selectedVacation, setSelectedVacation] = useState("");
  const [selectedSeason, setSelectedSeason] = useState("");
  const [selectedCar, setSelectedCar] = useState("");
  const [selectedPet, setSelectedPet] = useState("");
  const [selectedBeverage, setSelectedBeverage] = useState("");
  const [bio, setBio] = useState("");
  const [user, setUser] = useState(null);
  const [file, setFile] = useState(null);
  const [deleteProfilePicture, setDeleteProfilePicture] = useState(false);
  const [preview, setPreview] = useState(null);
  const [location, setLocation] = useState(null);
  const [ipData, setIpData] = useState(null);
  const [latitude, setLatitude] = useState(null);
  const [longitude, setLongitude] = useState(null);
  const [radius, setRadius] = useState(250);
  const [selectedCategory, setSelectedCategory] = useState("");
  const [targetLike, setTargetLike] = useState("");

  const fetchUserData = useCallback(async () => {
    try {
      const mainData = await authFetch(`${backendUrl}/users/me`);
      const profileData = await authFetch(`${backendUrl}/users/me/profile`);
      const bioData = await authFetch(`${backendUrl}/users/me/bio`);
      const locationData = await authFetch(`${backendUrl}/users/me/location`);
      const main = await mainData.json();
      const profile = await profileData.json();
      const bio = await bioData.json();
      const location = await locationData.json();
      const userData = {
        ...main,
        ...profile,
        ...bio,
        ...location,
      };
      if (!mainData.ok) {
        localStorage.removeItem("token");
        navigate("/signin");
        return;
      }
      setUser(userData);
      if (userData.likes?.length > 0) {
        setSelectedFood(userData.likes[0] || "");
        setSelectedSport(userData.likes[1] || "");
        setSelectedMovie(userData.likes[2] || "");
        setSelectedMusic(userData.likes[3] || "");
        setSelectedAnimal(userData.likes[4] || "");
        setSelectedVacation(userData.likes[5] || "");
        setSelectedSeason(userData.likes[6] || "");
        setSelectedCar(userData.likes[7] || "");
        setSelectedPet(userData.likes[8] || "");
        setSelectedBeverage(userData.likes[9] || "");
        setTargetLike(userData.targetLike || "");
      }

      setBio(userData.bio || "");
      setPreview(userData.profilePicture ? `${backendUrl}/profile_pictures/${userData.profilePicture}` : null);
      setRadius(userData.radius || 250);

      if (userData.targetLike) { //check required since it is not mandatory to have a target like so we don't want to loop if there isn't a point
        for (const category of bioOptions) {
          if (category.options.includes(userData.targetLike)) {
            setSelectedCategory(category.name);
            break;
          }
        }
      }

      if(userData.city) {
        setLocation(userData.city);
        setLatitude(userData.latitude || null);
        setLongitude(userData.longitude || null);
      }

    } catch (error) {
      console.error("Error fetching user data:", error);
    }
  }, [navigate]);

  useEffect(() => {
    fetchUserData();
  }, [fetchUserData]);

  useEffect(() => {
    if (ipData && !location) {
      setLocation(ipData.city);
      setLatitude(ipData.latitude);
      setLongitude(ipData.longitude);
    }
  }, [ipData]);

  useEffect(() => {
    const fetchLocation = () => {
      fetch("https://get.geojs.io/v1/ip/geo.json")
        .then((response) => response.json())
        .then((data) => {
          setIpData(data);
        })
        .catch((error) => {
          console.error("Error fetching location data:", error);
        });
    };
    fetchLocation();
    const interval = setInterval(fetchLocation, 10000);
    return () => clearInterval(interval);
  }, []);
  const handleEditProfile = async () => {
    const likes = [
      selectedFood,
      selectedSport,
      selectedMovie,
      selectedMusic,
      selectedAnimal,
      selectedVacation,
      selectedSeason,
      selectedCar,
      selectedPet,
      selectedBeverage,
    ];
    const formData = new FormData();
    const allSelected = likes.every((item) => item && item.trim() !== "");
    if (!allSelected) {
      await Swal.fire({
        title: "Incomplete!",
        text: "Please select one option from each category.",
        confirmButtonColor: "#3085d6",
      });
      return;
    }
    
    likes.forEach(like => {
      formData.append("likes", like);
    })

    formData.append("bio", bio);
    formData.append("location", location);
    formData.append("latitude", latitude);
    formData.append("longitude", longitude);
    formData.append("file", file);
    formData.append("radius", radius.toString());
    formData.append("targetLike", targetLike);
    formData.append("deleteProfilePicture", deleteProfilePicture);
    try {
      const response = await fetch(`${backendUrl}/users/update`, {
        method: "PUT",
        headers: { Authorization: `Bearer ${localStorage.getItem("token")}` },
        body: formData,
      });

      const responseText = await response.text();

      if (response.ok) {
        await Swal.fire({
          title: "Success!",
          text: "Your profile has been updated.",
          icon: "success",
          confirmButtonColor: "#3085d6",
        });
        // fetchuserdata() with delay
        setTimeout(() => {
          fetchUserData();
        }, 500);
        document
          .getElementById("profile")
          .scrollIntoView({ behavior: "smooth" });
      } else {
        console.error("Server error:", response.status, responseText);
      }
    } catch (error) {
      console.error("Error updating profile:", error);
    }
  };
  const cityOptions = [
    { id: 1, name: "Tartu", latitude: 58.3789, longitude: 26.7183 },
    { id: 2, name: "Tallinn", latitude: 59.437, longitude: 24.7536 },
    { id: 3, name: "Narva", latitude: 59.3789, longitude: 28.2083 },
    { id: 4, name: "Pärnu", latitude: 58.3853, longitude: 24.5069 },
    { id: 5, name: "Kuressaare", latitude: 58.2539, longitude: 22.4933 },
    { id: 6, name: "Viljandi", latitude: 58.3639, longitude: 25.5969 },
    { id: 7, name: "Haapsalu", latitude: 58.9469, longitude: 23.5369 },
    { id: 8, name: "Võru", latitude: 57.8483, longitude: 26.9933 },
    { id: 9, name: "Rakvere", latitude: 59.3469, longitude: 26.3556 },
    { id: 10, name: "Paide", latitude: 58.8853, longitude: 25.5633 },
  ];

  return (
    <div>
      <div className="page">
        <section id="profile">
          <User user={user} location={ipData?.city}></User>
        </section>
        <section id="edit">
          <Photo
            user={user}
            preview={preview}
            setFile={setFile}
            setPreview={setPreview}
            deleteProfilePicture={deleteProfilePicture}
            setDeleteProfilePicture={setDeleteProfilePicture}
          ></Photo>
          <AboutMe bio={bio} setBio={setBio}></AboutMe>
          <Options
            selectedFood={selectedFood}
            setSelectedFood={setSelectedFood}
            selectedSport={selectedSport}
            setSelectedSport={setSelectedSport}
            selectedMovie={selectedMovie}
            setSelectedMovie={setSelectedMovie}
            selectedMusic={selectedMusic}
            setSelectedMusic={setSelectedMusic}
            selectedAnimal={selectedAnimal}
            setSelectedAnimal={setSelectedAnimal}
            selectedVacation={selectedVacation}
            setSelectedVacation={setSelectedVacation}
            selectedSeason={selectedSeason}
            setSelectedSeason={setSelectedSeason}
            selectedCar={selectedCar}
            setSelectedCar={setSelectedCar}
            selectedPet={selectedPet}
            setSelectedPet={setSelectedPet}
            selectedBeverage={selectedBeverage}
            setSelectedBeverage={setSelectedBeverage}
          />
          <fieldset>
            <legend>I'm looking for someone who's: </legend>
            <div style={{ display: "flex", flexDirection: "column", gap: "10px"}}>
              <select
                value={selectedCategory}
                onChange={(e) => {
                  setSelectedCategory(e.target.value);
                  setTargetLike("");
                }}
              >
                <option value="">{selectedCategory ? selectedCategory : "No preference"}</option>
                {bioOptions.map((option) => (
                  <option key={option.name} value={option.name}>
                    {option.name}
                  </option>
                ))}
              </select>

              {selectedCategory && (
                <div>
                  <label>is:</label>
                  <select
                    value={targetLike}
                    onChange={(e) => setTargetLike(e.target.value)}
                  >
                    <option value="">Select {selectedCategory}</option>
                    {bioOptions
                      .find(option => option.name === selectedCategory)
                      ?.options.map(opt => (
                        <option key={opt} value={opt}>{opt}</option>
                      ))
                    }
                  </select>
                </div>
              )}
            </div>
          </fieldset>
          <fieldset className="raius">
            <legend>Radius: {radius} km</legend>
            <input
              type="range"
              min="25"
              max="500"
              step="25"
              value={radius}
              onChange={(e) => setRadius(Number(e.target.value))}
              placeholder="Radius"
            />
          </fieldset>
          <fieldset>
            <legend>Location</legend>
            <select
              value={location || ""}
              onChange={(e) => {
                const selectedValue = e.target.value;

                if (selectedValue === "") {
                  setLocation(ipData.city);
                  setLatitude(ipData.latitude);
                  setLongitude(ipData.longitude);
                } else {
                  const selectedCity = cityOptions.find(
                    (city) => city.name === selectedValue
                  );
                  if (selectedCity) {
                    setLocation(selectedCity.name);
                    setLatitude(selectedCity.latitude);
                    setLongitude(selectedCity.longitude);
                  }
                }
              }}
            >
              <option value="">Current Location: {ipData?.city}</option>
              {cityOptions.map((city) => (
                <option key={city.id} value={city.name}>
                  {city.name}
                </option>
              ))}
            </select>
          </fieldset>
          <button onClick={handleEditProfile}>Save Changes</button>
        </section>
      </div>
    </div>
  );
}

export default Profile;
