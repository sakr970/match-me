import React from "react";

function Photo({ preview, setFile, setPreview, user }) {
    const handleFileChange = (event) => {
        const uploadedFile = event.target.files[0];
        setFile(uploadedFile);

        if (uploadedFile) {
            const objectUrl = URL.createObjectURL(uploadedFile);
            setPreview(objectUrl);
        }
    };

    return (
        <fieldset>
            <legend>Picture</legend>
            {preview ? (
                <img src={preview} alt="Preview" />
            ) : user?.profilePicture ? (
                <img src={`data:image/png;base64, ${user.profilePicture}`} alt="Profile" />
            ) : (
                <p>No profile picture</p>
            )}
            <input type="file" onChange={handleFileChange} />
        </fieldset>
    );
}

export default Photo;
