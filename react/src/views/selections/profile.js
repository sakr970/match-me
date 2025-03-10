import React, { useState } from "react";
import { authFetch } from "../../auth/authFetch";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

function Profile() {
    const [selectedFood, setSelectedFood] = useState("");
    const [selectedSport, setSelectedSport] = useState("");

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
            method: 'POST',
            body: JSON.stringify({ likes }),
            headers: { 'Content-Type': 'application/json' },
        }).then((response) => {
            if (response.ok) {
                console.log("Profile updated successfully!");
            } else {
                console.error("Failed to update profile.");
            }
        });
    };

    return (
        <div>
            <h1>Profile</h1>
            <fieldset>
                <legend>Favourite food type</legend>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food1"
                        onChange={handleChange}
                        checked={selectedFood === "food1"}
                    />
                    Food 1
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food2"
                        onChange={handleChange}
                        checked={selectedFood === "food2"}
                    />
                    Food 2
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food3"
                        onChange={handleChange}
                        checked={selectedFood === "food3"}
                    />
                    Food 3
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food4"
                        onChange={handleChange}
                        checked={selectedFood === "food4"}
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
                        value="sport1"
                        onChange={handleChange}
                        checked={selectedSport === "sport1"}
                    />
                    Sport 1
                </label>
                <label>
                    <input
                        type="radio"
                        name="sport"
                        value="sport2"
                        onChange={handleChange}
                        checked={selectedSport === "sport2"}
                    />
                    Sport 2
                </label>
            </fieldset>

            <button onClick={handleEditProfile}>Edit Profile</button>
        </div>
    );
}

export default Profile;
