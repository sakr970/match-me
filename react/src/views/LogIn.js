import React, { useState } from "react";
import "../styles/Login.css";
import { useNavigate } from "react-router-dom";
import { backendUrl } from "../config.js";
import Swal from "sweetalert2";

function SignIn() {
  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isSignUp, setIsSignUp] = useState(false);
  const navigate = useNavigate();

  // Toggle between Sign In and Sign Up
  const toggleForm = () => {
    setIsSignUp(!isSignUp);
  };

  // Handle form submission (for Sign In or Sign Up)
  const handleSubmit = async (e) => {
    e.preventDefault();

    const endpoint = isSignUp
      ? `${backendUrl}/users/create`
      : `${backendUrl}/users/signin`;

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
        await Swal.fire({
          icon: "error",
          title: isSignUp ? "Sign Up Failed" : "Sign In Failed",
          text: result.message || "An error occurred. Please try again.",
        });
      } else {
        await Swal.fire({
          icon: "success",
          title: isSignUp ? "Sign Up Successful" : "Sign In Successful",
          text: isSignUp ? "You can now sign in." : "Welcome back!",
          confirmButtonColor: "#3085d6",
        });
        if (result.token) {
          localStorage.setItem("token", result.token);
          window.dispatchEvent(new Event("tokenUpdated")); //custom dispatch event meant to establish websocket connection upon a token being added to localStorage
        }
        console.log(`Success: ${result.message || "Operation successful"}`);
        navigate("/home");
        setUsername("");
        setPassword("");
        setEmail("");
      }
    } catch (error) {
      console.error("Error:", error);
      await Swal.fire({
        icon: "error",
        title: "Network Error",
        text: "Something went wrong. Please check your connection and try again.",
      });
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
              <button type="submit" className="submit">
                Sign In
              </button>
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
              <button type="submit" className="submit">
                Sign Up
              </button>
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
