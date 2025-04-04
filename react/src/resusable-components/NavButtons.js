import React from 'react';
import { useNavigate } from 'react-router-dom';
import "../styles/NavButtons.css";


function NavButtons() {
    const navigate = useNavigate();

    const handleLogout = () => {
        localStorage.removeItem("token");
        window.dispatchEvent(new Event('tokenRemoved'))
        navigate("/login");
      };

    return (
        <header className="nav-buttons">
            <button>
                <img src="/profile.png" alt="Profile" />
            </button>
            <button onClick={() => navigate("/inbox")}>
                <img src="/chat.png" alt="Chat" />
            </button>
            <button>
                <img src="/connections.png" alt="Connections" />
            </button>
            <button>
                <img src="/options.png" alt="Options" />
            </button>
            <button onClick={handleLogout}>
                <img src="/logout.png" alt="Logout" />
            </button>
      </header>
    )
}

export default NavButtons;