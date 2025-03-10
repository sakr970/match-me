import { useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";
import Swal from 'sweetalert2';

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
function Options() {
    const navigate = useNavigate();

    const deleteUser = async () => {
        const result = await Swal.fire({
            title: "Are you sure?",
            text: "This action cannot be undone!",
            icon: "warning",
            showCancelButton: true,
            confirmButtonText: "Yes, delete it!",
            cancelButtonText: "No, cancel!",
            confirmButtonColor: "#d33",
            cancelButtonColor: "#3085d6",
        });

        if (result.isConfirmed) {
            authFetch(`${backendUrl}/users/delete`, {
                method: "DELETE",
                headers: {
                    "Content-Type": "application/json",
                },
            })
                .then((response) => {
                    if (response.ok) {
                        Swal.fire("Deleted!", "Your account has been deleted.", "success");
                        navigate("/login");
                    } else {
                        Swal.fire("Error", "Failed to delete user.", "error");
                    }
                })
                .catch((error) => {
                    console.error("Error deleting user:", error);
                    Swal.fire("Error", "Something went wrong!", "error");
                });
        }
    };

    const toggleFullscreen = () => {
        if (!document.fullscreenElement) {
            document.documentElement.requestFullscreen().catch((err) => {
                console.error(`Error attempting fullscreen: ${err.message}`);
            });
        } else {
            document.exitFullscreen();
        }
    };
    return (
        <div>
            <h1>Options</h1>
            <button onClick={deleteUser}>Delete User</button>
            <button onClick={toggleFullscreen}>FullScreen</button>
        </div>
    );
}
export default Options;
