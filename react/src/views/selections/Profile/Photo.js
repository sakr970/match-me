import React, { useRef } from "react";
function Photo({ preview, setFile, setPreview, user }) {
    const fileInputRef = useRef();
    const handleFileChange = (event) => {
        const uploadedFile = event.target.files[0];
        setFile(uploadedFile);

        if (uploadedFile) {
            const objectUrl = URL.createObjectURL(uploadedFile);
            setPreview(objectUrl);
        }
    };

    const handleDeletePicture = () => {
        setFile(null);
        setPreview(null);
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
                    <img src={`data:image/png;base64, ${user.profilePicture}`} alt="Profile" />
                ) : (
                    <p>No profile picture</p>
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
