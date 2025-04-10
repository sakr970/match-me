import React, { useState, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../../../auth/authFetch";
import { backendUrl } from "../../../config";
import "../../../styles/Profile.css"
import Options from "./Options";
import Photo from "./Photo";
import AboutMe from "./AboutMe";
import User from "./User";
import Swal from "sweetalert2";


function Profile() {
    const navigate = useNavigate();
    const [isEditing, setIsEditing] = useState(false);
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



    const handleEditProfile = async () => {
        const likes = [selectedFood, selectedSport, selectedMovie, selectedMusic, selectedAnimal, selectedVacation, selectedSeason, selectedCar, selectedPet, selectedBeverage];
        const formData = new FormData();
        const city = location.city;
        const longitude = location.longitude;
        const latitude = location.latitude;
        const allSelected = likes.every((item) => item && item.trim() !== "");
        if (!allSelected) {
            await Swal.fire({
                title: "Incomplete!",
                text: "Please select one option from each category.",
                confirmButtonColor: "#3085d6",
            });
            return;
        }
        formData.append("likes", likes);
        formData.append("bio", bio);
        formData.append("location", city);
        formData.append("longitude", longitude);
        formData.append("latitude", latitude);
        formData.append("file", file);


        try {
            const response = await fetch(`${backendUrl}/users/update`, {
                method: "PUT",
                headers: { Authorization: `Bearer ${localStorage.getItem("token")}` },
                body: formData,
            });

            if (response.ok) {
                fetchUserData();
                setIsEditing(false);
            }
        } catch (error) {
            console.error("Error updating profile:", error);
        }
    };

    const toggleEditMode = () => {
        setIsEditing(!isEditing);
    }

    return (
        <div>
            <div className="page">
                {!isEditing ? (
                    <section id="profile">
                        <User
                            user={user}
                            location={location} 
                            onEditClick={toggleEditMode}
                            isEditing={isEditing}
                        />
                    </section>
                ) : (
                    <section id="edit">
                    <Photo user={user} preview={preview} setFile={setFile} setPreview={setPreview}></Photo>
                    <AboutMe bio={bio} setBio={setBio}></AboutMe>
                    <Options
                        selectedFood={selectedFood} setSelectedFood={setSelectedFood}
                        selectedSport={selectedSport} setSelectedSport={setSelectedSport}
                        selectedMovie={selectedMovie} setSelectedMovie={setSelectedMovie}
                        selectedMusic={selectedMusic} setSelectedMusic={setSelectedMusic}
                        selectedAnimal={selectedAnimal} setSelectedAnimal={setSelectedAnimal}
                        selectedVacation={selectedVacation} setSelectedVacation={setSelectedVacation}
                        selectedSeason={selectedSeason} setSelectedSeason={setSelectedSeason}
                        selectedCar={selectedCar} setSelectedCar={setSelectedCar}
                        selectedPet={selectedPet} setSelectedPet={setSelectedPet}
                        selectedBeverage={selectedBeverage} setSelectedBeverage={setSelectedBeverage}
                    />
                    <button onClick={handleEditProfile}>Save changes</button>
                    </section>
                )}
                

                    
            
                
            </div>
        </div>
    );
}

export default Profile;
