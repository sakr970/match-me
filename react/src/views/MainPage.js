import React from "react";
import { useNavigate } from "react-router-dom";
import "../styles/MainPage.css";

function MainPage() {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate("/login");
  };

  return (
    <div id="mainPage">
      <div className="mainGrid" style={{ gridArea: 'logo' }}>
        <img src="/logo.png" alt="Logo" className="logo" />
      </div>
      <div className="mainGrid content" style={{ gridArea: 'content' }}>
        <h1>Connecting You with Like-Minded Souls</h1>
        <button onClick={handleClick}>Sign In</button>
      </div>
    </div>
  );
}

export default MainPage;
