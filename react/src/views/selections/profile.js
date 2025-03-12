import React, { useState, useEffect, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";
import { backendUrl } from "../../config";


function Profile() {
    const navigate = useNavigate();
    const [selectedFood, setSelectedFood] = useState("");
    const [selectedSport, setSelectedSport] = useState("");
    const [user, setUser] = useState(null);
    const [file, setFile] = useState(null);
    const [preview, setPreview] = useState(null);

    const handleChange = (event) => {
        const { name, value } = event.target;

        if (name === "food") {
            setSelectedFood(value);
        } else if (name === "sport") {
            setSelectedSport(value);
        }
    };
    const handleFileChange = (event) => {
        const uploadedFile = event.target.files[0];
        setFile(uploadedFile);

        // Create preview
        if (uploadedFile) {
            const objectUrl = URL.createObjectURL(uploadedFile);
            setPreview(objectUrl);
        }
    };

    const handleEditProfile = async () => {
        const likes = [selectedFood, selectedSport];
        const formData = new FormData();

        formData.append("likes", JSON.stringify(likes));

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
            <div>
                {user ? (
                    <div>
                        <p>
                            Username: {user.username} <br />
                            Email: {user.email} <br />
                            Likes: {user.likes?.join(", ") || "None"}
                        </p>
                        {user.profilePicture && !preview && (
                            <img src={`data:image/png;base64, ${user.profilePicture}`} alt="Profile" />
                        )}
                        {preview && (
                            <img src={preview} alt="Preview" width="150" />
                        )}
                    </div>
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
                    <input type="radio"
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
            <input type="file" onChange={handleFileChange} />
            <button onClick={handleEditProfile}>Edit Profile</button>
        </div>
    );
}

export default Profile;
