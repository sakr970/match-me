import React, { useEffect, useState } from "react";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
function Profile() {
    return (
        <div>
            <h1>Profile</h1>
            <button>Edit Profile</button>
            <fieldset>

                <legend>Favourite food type</legend>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food1"
                    />
                    Food 1
                </label>

                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food2"
                    />
                    Food 2
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food3"
                    />
                    Food 3
                </label>
                <label>
                    <input
                        type="radio"
                        name="food"
                        value="food4"
                    />
                    Food 4
                </label>
            </fieldset>
        </div>
    );
}
export default Profile;
