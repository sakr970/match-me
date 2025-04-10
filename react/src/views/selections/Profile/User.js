function User({ user, location, onEditClick, isEditing }) {
    return (
        user ? (
            <div id="data">
                {user.profilePicture && (
                    <img src={`data:image/png;base64, ${user.profilePicture}`} alt="Profile" />
                )}
                <div id="contact">
                    <b>Username:</b> <br />{user.username} <br />
                    <b>Email:</b> <br />{user.email}
                </div>
                <div id="bio">"{user.bio || "Who am I?"}"</div>
                <div id="likes"><b>Likes:</b> {user.likes?.join(", ") || "I have likes?"}</div>
                
                <div id="location">
                    {location ? (
                        <>
                            <b>Current:</b> {location.city} / <b>Saved:</b> {user.city}
                        </>
                    ) : "Fetching location..."}
                </div>
                <div>
                    <button id="change" onClick={onEditClick}>
                        {isEditing ? "Cancel Edit" : "Edit Profile"}
                    </button>
                </div>
            </div>
        ) : (
            <p>Loading user data...</p>
        )
    )
}  

export default User