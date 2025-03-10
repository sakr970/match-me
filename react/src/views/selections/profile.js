import React, { useState, useEffect , useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function Profile() {
    const navigate = useNavigate();
    const [selectedFood, setSelectedFood] = useState("");
    const [selectedSport, setSelectedSport] = useState("");
    const [user, setUser] = useState(null);

    const handleChange = (event) => {
        const { name, value } = event.target;

        if (name === "food") {
            setSelectedFood(value);
        } else if (name === "sport") {
            setSelectedSport(value);
        }
    };

    const handleEditProfile = () => {
        const likes = [selectedFood, selectedSport];

        console.log("Selected values: ", likes);
        authFetch(`${backendUrl}/users/update`, {
            method: 'PUT',
            body: JSON.stringify({ likes }),
            headers: { 'Content-Type': 'application/json' },
        }).then((response) => {
            if (response.ok) {
                console.log("Profile updated successfully!");
                fetchUserData();
            } else {
                console.error("Failed to update profile.");
            }
        });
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
            }
        } catch (error) {
            console.error("Error fetching user data:", error);
        }
    }, [navigate]);

    useEffect(() => {
        fetchUserData();
    }, [fetchUserData]);


    return (
        <div>
            <h1>Profile</h1>
            <div>{user ? (
                <p>Username: {user.username} <br/>Email: {user.email} <br/>Likes: {user.likes?.join(", ") || "None"}</p>
            ) : (
                <p>Loading user data...</p>
            )}
            </div>
            <fieldset>
                <legend>Favourite food type</legend>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="Food1"
                        onChange={handleChange}
                        checked={selectedFood === "Food1"}
                    />
                    Food 1
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="Food2"
                        onChange={handleChange}
                        checked={selectedFood === "Food2"}
                    />
                    Food 2
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="Food3"
                        onChange={handleChange}
                        checked={selectedFood === "Food3"}
                    />
                    Food 3
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="Food4"
                        onChange={handleChange}
                        checked={selectedFood === "Food4"}
                    />
                    Food 4
                </label>
            </fieldset>

            <fieldset>
                <legend>Favourite sport</legend>
                <label>
                    <input
                        type="radio"
                        name="sport"
                        value="Sport1"
                        onChange={handleChange}
                        checked={selectedSport === "Sport1"}
                    />
                    Sport 1
                </label>
                <label>
                    <input
                        type="radio"
                        name="sport"
                        value="Sport2"
                        onChange={handleChange}
                        checked={selectedSport === "Sport2"}
                    />
                    Sport 2
                </label>
            </fieldset>

            <button onClick={handleEditProfile}>Edit Profile</button>
        </div>
    );
}

export default Profile;
