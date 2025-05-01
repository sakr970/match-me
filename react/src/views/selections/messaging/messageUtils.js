

export function formatTimestamp(timestamp) {
    const date = new Date(timestamp)
    const day = date.getDate().toString().padStart(2, '0');
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const year = date.getFullYear();
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    return `${day}/${month}/${year} ${hours}:${minutes}`;
}

export function getProfileImageUrl(otherUserProfile, backendUrl) {
    return otherUserProfile?.profilePicture ?
        `${backendUrl}/profile_pictures/${otherUserProfile.profilePicture}` :
        `${backendUrl}/default.png`;
}