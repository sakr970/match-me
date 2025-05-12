import React, { useRef } from "react";
import { backendUrl } from "../../../config";
function Photo({ preview, setFile, setPreview, user, deleteProfilePicture, setDeleteProfilePicture }) {
    const fileInputRef = useRef();

    const handleFileChange = (event) => {
        const uploadedFile = event.target.files[0];
        setFile(uploadedFile);
        setDeleteProfilePicture(false);

        if (uploadedFile) {
            const objectUrl = URL.createObjectURL(uploadedFile);
            setPreview(objectUrl);
        }
    };

    const handleDeletePicture = () => {
        setFile(null);
        setPreview(`${backendUrl}/default.png`);
        setDeleteProfilePicture(true);
        if (fileInputRef.current) {
            fileInputRef.current.value = null;
        }
    };

    return (
        <fieldset>
            <legend>Picture</legend>
            <div id="editPicture">
                {preview ? (
                    <img src={preview} alt="Preview" />
                ) : user?.profilePicture ? (
                    <img src={`${backendUrl}/profile_pictures/${user.profilePicture}`} alt="Profile" />
                ) : (
                    <img src={`${backendUrl}/default.png`} alt="Profile" />
                )}
                {(preview || user?.profilePicture) && (
                    <button type="button" onClick={handleDeletePicture}>
                        Delete Picture
                    </button>
                )}
            </div>

            <input type="file" onChange={handleFileChange} ref={fileInputRef} />

        </fieldset>
    );
}

export default Photo;
