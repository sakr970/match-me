import React, { useState } from "react";
import "../styles/Login.css";
import { useNavigate } from "react-router-dom";

function SignIn() {
  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isSignUp, setIsSignUp] = useState(false);
  const [message, setMessage] = useState("");
  const navigate = useNavigate();
  const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

  // Toggle between Sign In and Sign Up
  const toggleForm = () => {
    setIsSignUp(!isSignUp);
    setMessage("");
  };

  // Handle form submission (for Sign In or Sign Up)
  const handleSubmit = async (e) => {
    e.preventDefault();

    const endpoint = isSignUp
      ? `${backendUrl}/users/create`
      : `${backendUrl}/users/login`;

    const payload = isSignUp
      ? { username, email, password }
      : { email, password };

    try {
      const response = await fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
      });

      const result = await response.json();

      if (!response.ok) {
        setMessage(`Error: ${result.message || result}`);
        alert(`Error: ${result.message || result}`);
      } else {
        if (result.token) {
          localStorage.setItem("token", result.token);
        }
        setMessage(`Success: ${result.message || "Operation successful"}`);
        alert(`Success: ${result.message || "Operation successful"}`);
        navigate("/users/me");
        setUsername("");
        setPassword("");
        setEmail("");
        if (result.token) {
          localStorage.setItem("token", result.token); // Save JWT to local storage
          console.log("Received Token:", result.token); // Log the token to verify
        }
      }
    } catch (error) {
      console.error("Error:", error);
      setMessage("An error occurred. Please try again.");
      alert("An error occurred. Please try again.");
    }
  };

  return (
    <div id="formContainer">
      <div className={`formWrapper ${isSignUp ? "flip" : ""}`}>
        {/* Sign In Form */}
        <div className="formFront">
          <h2>Sign In</h2>
          <form onSubmit={handleSubmit}>
            <div className="inputs">
              <div>
                <input
                  placeholder="Email Address"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </div>
              <div>
                <input
                  placeholder="Password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
              </div>
            </div>
            <div className="buttons">
              <button type="submit" className="submit">Sign In</button>
              <button type="button" onClick={toggleForm}>
                {"Don't have an account? Sign Up"}
              </button>
            </div>
          </form>
        </div>

        {/* Sign Up Form */}
        <div className="formBack">
          <h2>Sign Up</h2>
          <form onSubmit={handleSubmit}>
            <div class="inputs">
              <div>
                <input
                  placeholder="Email Address"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </div>
              <div>
                <input
                  placeholder="Username"
                  type="text"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  required
                />
              </div>
              <div>
                <input
                  placeholder="Password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
              </div>
            </div>
            <div className="buttons">
              <button type="submit" className="submit">Sign Up</button>
              <button type="button" onClick={toggleForm}>
                {"Already have an account? Sign In"}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

export default SignIn;
