
import { useNavigate } from "react-router-dom";
import { authFetch } from "../../auth/authFetch";
const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
function Options() {
  const navigate = useNavigate();
    const deleteUser = (id) => {
        authFetch(`${backendUrl}/users/delete`, {
            method: "DELETE",
            headers: {
                "Content-Type": "application/json",
            },
        })
        .then((response) => {
            if (response.ok) {
                alert("User deleted successfully!");
                navigate("/login"); 
            } else {
                alert("Error deleting user.");
            }
        })
        .catch((error) => {
            console.error("Error deleting user:", error);
        });
    };
return(
        <div>
            <h1>Options</h1>
                <button onClick={deleteUser}>Delete User</button>
        </div>
);
}
export default Options;
