import React, { useState } from "react";
import "../styles/Login.css";

function SignIn() {
  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isSignUp, setIsSignUp] = useState(false);

  // Toggle between Sign In and Sign Up
  const toggleForm = () => {
    setIsSignUp(!isSignUp);
  };

  // Handle form submission (for Sign In or Sign Up)
  const handleSubmit = (e) => {
    e.preventDefault();
    console.log({
      email,
      username,
      password,
      formType: isSignUp ? "Sign Up" : "Sign In",
    });

    // Reset form fields after submit
    setEmail("");
    setUsername("");
    setPassword("");
  };

  return (
    <div id="formContainer">
      <div className={`formWrapper ${isSignUp ? "flip" : ""}`}>
        {/* Sign In Form */}
        <div className="formFront">
          <h2>Sign In</h2>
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
                  placeholder="Password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
              </div>
            </div>
            <button type="submit" class="submit">Sign In</button>
            <button type="button" onClick={toggleForm}>
              {"Don't have an account? Sign Up"}
            </button>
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
            <button type="submit" class="submit">Sign Up</button>
            <button type="button" onClick={toggleForm}>
              {"Already have an account? Sign In"}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

export default SignIn;
