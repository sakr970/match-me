import React, { useState, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";
import { backendUrl } from "../../config";
import "../../styles/Profile.css"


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
    const [preview, setPreview] = useState(null);
    const [location, setLocation] = useState({ latitude: null, longitude: null });


    
    const handleFileChange = (event) => {
        const uploadedFile = event.target.files[0];
        setFile(uploadedFile);

        if (uploadedFile) {
            const objectUrl = URL.createObjectURL(uploadedFile);
            setPreview(objectUrl);
        }
    };
    const handleBio = (event) => {
        setBio(event.target.value)
    }
    const handleEditProfile = async () => {
        const likes = [selectedFood, selectedSport, selectedMovie, selectedMusic, selectedAnimal, selectedVacation, selectedSeason, selectedCar, selectedPet, selectedBeverage];
        const formData = new FormData();
        const city = location.city;

        formData.append("likes", likes);
        formData.append("bio", bio);
        formData.append("location", city);

        if (file) {
            formData.append("file", file);
        }

        try {
            const response = await fetch(`${backendUrl}/users/update`, {
                method: "PUT",
                headers: { Authorization: `Bearer ${localStorage.getItem("token")}` },
                body: formData,
            });

            if (response.ok) {
                fetchUserData();
                document.getElementById('profile').scrollIntoView({ behavior: 'smooth' })
            }
        } catch (error) {
            console.error("Error updating profile:", error);
        }
    };
    const fetchUserData = useCallback(async () => {
        try {
            const response = await authFetch(`${backendUrl}/users/me`);
            if (!response.ok) {
                console.log("Unauthorized or expired token. Redirecting to login.");
                localStorage.removeItem("token");
                navigate("/login");
                return;
            }
            const data = await response.json();
            setUser(data);
            if (data.likes?.length > 0) {
                setSelectedFood(data.likes[0] || "");
                setSelectedSport(data.likes[1] || "");
                setSelectedMovie(data.likes[2] || "");
                setSelectedMusic(data.likes[3] || "");
                setSelectedAnimal(data.likes[4] || "");
                setSelectedVacation(data.likes[5] || "");
                setSelectedSeason(data.likes[6] || "");
                setSelectedCar(data.likes[7] || "");
                setSelectedPet(data.likes[8] || "");
                setSelectedBeverage(data.likes[9] || "");
            }
        } catch (error) {
            console.error("Error fetching user data:", error);
        }
    }, [navigate]);

    useEffect(() => {
        fetchUserData();
    }, [fetchUserData]);
    useEffect(() => {
        const fetchLocation = () => {
            fetch('https://get.geojs.io/v1/ip/geo.json')
                .then((response) => response.json())
                .then((data) => {
                    setLocation(data);
                })
                .catch((error) => {
                    console.error('Error fetching location data:', error);
                });
        };

        fetchLocation();
        const interval = setInterval(fetchLocation, 10000);

        return () => clearInterval(interval);
    }, []);
    const bioOptions = [
        { name: "Favourite food type", options: ["Pizza", "Sushi", "Burger", "Pasta"] },
        { name: "Favourite sport", options: ["Football", "Basketball", "Tennis", "Volleyball"] },
        { name: "Favourite movie genre", options: ["Action", "Comedy", "Drama", "Horror"] },
        { name: "Favourite music genre", options: ["Pop", "Rock", "Jazz", "Electronic"] },
        { name: "Favourite animal", options: ["Dog", "Cat", "Horse", "Bird"] },
        { name: "Favourite vacation destination", options: ["Beach", "Mountain", "City", "Desert"] },
        { name: "Favourite season", options: ["Spring", "Summer", "Fall", "Winter"] },
        { name: "Favourite car brand", options: ["Toyota", "Honda", "Ford", "Chevrolet"] },
        { name: "Favourite pet", options: ["Dog", "Cat", "Hamster", "Rabbit"] },
        { name: "Favourite beverage", options: ["Coffee", "Tea", "Milk", "Water"] },
    ];
    const Options = () => {
        const handleChange = (event) => {
            const { name, value } = event.target;
    
            switch (name) {
                case "Favourite food type":
                    setSelectedFood(value);
                    break;
                case "Favourite sport":
                    setSelectedSport(value);
                    break;
                case "Favourite movie genre":
                    setSelectedMovie(value);
                    break;
                case "Favourite music genre":
                    setSelectedMusic(value);
                    break;
                case "Favourite animal":
                    setSelectedAnimal(value);
                    break;
                case "Favourite vacation destination":
                    setSelectedVacation(value);
                    break;
                case "Favourite season":
                    setSelectedSeason(value);
                    break;
                case "Favourite car brand":
                    setSelectedCar(value);
                    break;
                case "Favourite pet":
                    setSelectedPet(value);
                    break;
                case "Favourite beverage":
                    setSelectedBeverage(value);
                    break;
                default:
                    break;
            }
        };
    
        return (
            bioOptions.map((option) => (
                <fieldset key={option.name}>
                    <legend>{option.name}</legend>
                    {option.options.map((opt, index) => (
                        <label key={index}>
                            <input
                                type="radio"
                                name={option.name} 
                                value={opt}
                                onChange={handleChange}
                                checked={
                                    (option.name === "Favourite food type" && selectedFood === opt) ||
                                    (option.name === "Favourite sport" && selectedSport === opt) ||
                                    (option.name === "Favourite movie genre" && selectedMovie === opt) ||
                                    (option.name === "Favourite music genre" && selectedMusic === opt) ||
                                    (option.name === "Favourite animal" && selectedAnimal === opt) ||
                                    (option.name === "Favourite vacation destination" && selectedVacation === opt) ||
                                    (option.name === "Favourite season" && selectedSeason === opt) ||
                                    (option.name === "Favourite car brand" && selectedCar === opt) ||
                                    (option.name === "Favourite pet" && selectedPet === opt) ||
                                    (option.name === "Favourite beverage" && selectedBeverage === opt)
                                }
                            />
                            {opt}
                        </label>
                    ))}
                </fieldset>
            ))
        );
    };
    
    return (
        <div>
            <div className="page">
                <section id="profile">
                    {user ? (
                        <div id="data">
                            {user.profilePicture && (
                                <img src={`data:image/png;base64, ${user.profilePicture}`} alt="Profile" />
                            )}
                            <div id="contact">
                                <b>Username:</b> <br />{user.username} <br />
                                <b>Email:</b> <br />{user.email}
                            </div>
                            <div id="bio">"{user.bio || "None"}"</div>
                            <div id="likes"><b>Likes:</b> {user.likes?.join(", ") || "None"}</div>
                            <div>
                                <button id="change" onClick={() => document.getElementById('edit').scrollIntoView({ behavior: 'smooth' })}>Edit Profile</button>
                            </div>
                            <div id="location">
                                {location ? (
                                    <>
                                        <b>City:</b> {location.city}
                                    </>
                                ) : "Fetching location..."}
                            </div>
                        </div>
                    ) : (
                        <p>Loading user data...</p>
                    )}
                </section>
                <section id="edit">
                    <fieldset>
                        {preview ? (
                            <img src={preview} alt="Preview" />
                        ) : user?.profilePicture ? (
                            <img src={`data:image/png;base64, ${user.profilePicture}`} alt="Profile" />
                        ) : (
                            <p>No profile picture</p>
                        )}
                        <input type="file" onChange={handleFileChange} />

                    </fieldset>
                    <fieldset>
                        <legend>About me</legend>
                        <textarea value={bio} onChange={handleBio}></textarea>
                    </fieldset>
                    <Options></Options>
                    <button onClick={handleEditProfile}>Edit Profile</button>
                </section>
            </div>
        </div>
    );
}

export default Profile;
