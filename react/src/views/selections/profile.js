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


    const handleChange = (event) => {
        const { name, value } = event.target;

        if (name === "food") {
            setSelectedFood(value);
        } else if (name === "sport") {
            setSelectedSport(value);
        } else if (name === "movie") {
            setSelectedMovie(value);
        } else if (name === "music") {
            setSelectedMusic(value);
        } else if (name === "animal") {
            setSelectedAnimal(value);
        } else if (name === "vacation") {
            setSelectedVacation(value);
        } else if (name === "season") {
            setSelectedSeason(value);
        } else if (name === "car") {
            setSelectedCar(value);
        } else if (name === "pet") {
            setSelectedPet(value);
        } else if (name === "beverage") {
            setSelectedBeverage(value);
        }
    };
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
        formData.append("bio", bio)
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
                    <fieldset>
                        <legend>Favourite Food Type</legend>
                        <label>
                            <input type="radio" name="food" value="Pizza" onChange={handleChange} checked={selectedFood === "Pizza"} /> Pizza
                        </label>
                        <label>
                            <input type="radio" name="food" value="Sushi" onChange={handleChange} checked={selectedFood === "Sushi"} /> Sushi
                        </label>
                        <label>
                            <input type="radio" name="food" value="Burger" onChange={handleChange} checked={selectedFood === "Burger"} /> Burger
                        </label>
                        <label>
                            <input type="radio" name="food" value="Pasta" onChange={handleChange} checked={selectedFood === "Pasta"} /> Pasta
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Sport</legend>
                        <label>
                            <input type="radio" name="sport" value="Football" onChange={handleChange} checked={selectedSport === "Football"} /> Football
                        </label>
                        <label>
                            <input type="radio" name="sport" value="Basketball" onChange={handleChange} checked={selectedSport === "Basketball"} /> Basketball
                        </label>
                        <label>
                            <input type="radio" name="sport" value="Tennis" onChange={handleChange} checked={selectedSport === "Tennis"} /> Tennis
                        </label>
                        <label>
                            <input type="radio" name="sport" value="Swimming" onChange={handleChange} checked={selectedSport === "Swimming"} /> Swimming
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Movie Genre</legend>
                        <label>
                            <input type="radio" name="movie" value="Action" onChange={handleChange} checked={selectedMovie === "Action"} /> Action
                        </label>
                        <label>
                            <input type="radio" name="movie" value="Comedy" onChange={handleChange} checked={selectedMovie === "Comedy"} /> Comedy
                        </label>
                        <label>
                            <input type="radio" name="movie" value="Drama" onChange={handleChange} checked={selectedMovie === "Drama"} /> Drama
                        </label>
                        <label>
                            <input type="radio" name="movie" value="Horror" onChange={handleChange} checked={selectedMovie === "Horror"} /> Horror
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Music Genre</legend>
                        <label>
                            <input type="radio" name="music" value="Rock" onChange={handleChange} checked={selectedMusic === "Rock"} /> Rock
                        </label>
                        <label>
                            <input type="radio" name="music" value="Pop" onChange={handleChange} checked={selectedMusic === "Pop"} /> Pop
                        </label>
                        <label>
                            <input type="radio" name="music" value="Jazz" onChange={handleChange} checked={selectedMusic === "Jazz"} /> Jazz
                        </label>
                        <label>
                            <input type="radio" name="music" value="Classical" onChange={handleChange} checked={selectedMusic === "Classical"} /> Classical
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Animal</legend>
                        <label>
                            <input type="radio" name="animal" value="Dog" onChange={handleChange} checked={selectedAnimal === "Dog"} /> Dog
                        </label>
                        <label>
                            <input type="radio" name="animal" value="Cat" onChange={handleChange} checked={selectedAnimal === "Cat"} /> Cat
                        </label>
                        <label>
                            <input type="radio" name="animal" value="Elephant" onChange={handleChange} checked={selectedAnimal === "Elephant"} /> Elephant
                        </label>
                        <label>
                            <input type="radio" name="animal" value="Tiger" onChange={handleChange} checked={selectedAnimal === "Tiger"} /> Tiger
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Vacation Type</legend>
                        <label>
                            <input type="radio" name="vacation" value="Beach" onChange={handleChange} checked={selectedVacation === "Beach"} /> Beach
                        </label>
                        <label>
                            <input type="radio" name="vacation" value="Mountain" onChange={handleChange} checked={selectedVacation === "Mountain"} /> Mountain
                        </label>
                        <label>
                            <input type="radio" name="vacation" value="City" onChange={handleChange} checked={selectedVacation === "City"} /> City
                        </label>
                        <label>
                            <input type="radio" name="vacation" value="Countryside" onChange={handleChange} checked={selectedVacation === "Countryside"} /> Countryside
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Season</legend>
                        <label>
                            <input type="radio" name="season" value="Spring" onChange={handleChange} checked={selectedSeason === "Spring"} /> Spring
                        </label>
                        <label>
                            <input type="radio" name="season" value="Summer" onChange={handleChange} checked={selectedSeason === "Summer"} /> Summer
                        </label>
                        <label>
                            <input type="radio" name="season" value="Fall" onChange={handleChange} checked={selectedSeason === "Fall"} /> Fall
                        </label>
                        <label>
                            <input type="radio" name="season" value="Winter" onChange={handleChange} checked={selectedSeason === "Winter"} /> Winter
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Car Type</legend>
                        <label>
                            <input type="radio" name="car" value="Sedan" onChange={handleChange} checked={selectedCar === "Sedan"} /> Sedan
                        </label>
                        <label>
                            <input type="radio" name="car" value="SUV" onChange={handleChange} checked={selectedCar === "SUV"} /> SUV
                        </label>
                        <label>
                            <input type="radio" name="car" value="Truck" onChange={handleChange} checked={selectedCar === "Truck"} /> Truck
                        </label>
                        <label>
                            <input type="radio" name="car" value="Convertible" onChange={handleChange} checked={selectedCar === "Convertible"} /> Convertible
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Pet</legend>
                        <label>
                            <input type="radio" name="pet" value="Dog" onChange={handleChange} checked={selectedPet === "Dog"} /> Dog
                        </label>
                        <label>
                            <input type="radio" name="pet" value="Cat" onChange={handleChange} checked={selectedPet === "Cat"} /> Cat
                        </label>
                        <label>
                            <input type="radio" name="pet" value="Fish" onChange={handleChange} checked={selectedPet === "Fish"} /> Fish
                        </label>
                        <label>
                            <input type="radio" name="pet" value="Bird" onChange={handleChange} checked={selectedPet === "Bird"} /> Bird
                        </label>
                    </fieldset>

                    <fieldset>
                        <legend>Favourite Beverage</legend>
                        <label>
                            <input type="radio" name="beverage" value="Coffee" onChange={handleChange} checked={selectedBeverage === "Coffee"} /> Coffee
                        </label>
                        <label>
                            <input type="radio" name="beverage" value="Tea" onChange={handleChange} checked={selectedBeverage === "Tea"} /> Tea
                        </label>
                        <label>
                            <input type="radio" name="beverage" value="Juice" onChange={handleChange} checked={selectedBeverage === "Juice"} /> Juice
                        </label>
                        <label>
                            <input type="radio" name="beverage" value="Soda" onChange={handleChange} checked={selectedBeverage === "Soda"} /> Soda
                        </label>
                    </fieldset>

                    <button onClick={handleEditProfile}>Edit Profile</button>
                </section>
            </div>
        </div>
    );
}

export default Profile;
