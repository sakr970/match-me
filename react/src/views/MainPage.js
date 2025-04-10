import React from "react";
import { useNavigate } from "react-router-dom";
import "../styles/MainPage.css";

function MainPage() {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate("/signin");
  };

  return (
    <div id="mainPage">
      <div className="mainGrid" style={{ gridArea: 'logo' }}>
        <img src="/logo.png" alt="Logo" className="logo" />
      </div>
      <div className="mainGrid content" style={{ gridArea: 'content' }}>
        <h1>Make connections for tomorrow</h1>
        <button onClick={handleClick} className="btn-primary">Sign In</button>
      </div>
    </div>
  );
}

export default MainPage;
