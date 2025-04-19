import { backendUrl } from "../../../config";
function User({ user, location }) {
    return (
        user ? (
            <div id="data">
                <img src={user.profilePicture ? `${backendUrl}/profile_pictures/${user.profilePicture}` : `${backendUrl}/default.png`} alt="Profile" />
                <div id="contact">
                    <b>Username:</b> <br />{user.username} <br />
                    <b>Email:</b> <br />{user.email}
                </div>
                <div id="bio">"{user.bio || "Who am I?"}"</div>
                <div id="likes"><b>Likes:</b> {user.likes?.join(", ") || "I have likes?"}</div>

                <div id="location">
                    {location ? (
                        <>
                            <b>Current:</b> {location} / <b>Saved:</b> {user.city}
                        </>
                    ) : "Fetching location..."}
                </div>
                <div>
                    <button id="change" onClick={() => document.getElementById('edit').scrollIntoView({ behavior: 'smooth' })}>Edit Profile</button>
                </div>
            </div>
        ) : (
            <p>Loading user data...</p>
        )
    )
}

export default User;
