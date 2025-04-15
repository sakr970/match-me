import React, { useEffect, useState } from "react";
import {
  BrowserRouter as Router,
  Route,
  Routes,
  useLocation,
} from "react-router-dom";
import MainPage from "./views/MainPage.js";
import SignIn from "./views/LogIn.js";
import UserPage from "./views/UserPage.js";
import OtherProfile from "./views/selections/OtherProfile.js";
import "./styles/App.css";
import { RouteToUser, RouteToLogin } from "./auth/RouteGuards.js";
import { WebSocketProvider } from "./WebSocketContext.js";

const AnimatedRoutes = () => {
  const location = useLocation();
  const [animationClass, setAnimationClass] = useState("page-hidden");
  const [currentPath, setCurrentPath] = useState(location.pathname);

  useEffect(() => {
    if (location.pathname !== currentPath) {
      setAnimationClass("page-fade-out");
      const timer = setTimeout(() => {
        setCurrentPath(location.pathname);
        setAnimationClass("page-fade-in");
      }, 800);
      return () => clearTimeout(timer);
    } else {
      setAnimationClass("page-fade-in");
    }
  }, [location, currentPath]);

  return (
    <div className={`page-container ${animationClass}`}>
      <Routes location={{ pathname: currentPath }}>
        <Route path="/" element={<MainPage />} />
        <Route
          path="/signin"
          element={
            <RouteToUser>
              <SignIn />
            </RouteToUser>
          }
        />
        <Route
          path="/home"
          element={
            <RouteToLogin>
              <UserPage />
            </RouteToLogin>
          }
        />
        <Route
          path="/users/:userId/profile"
          element={
            //<RouteToLogin>
            <OtherProfile />
            //</RouteToLogin>
          }
        />
      </Routes>
    </div>
  );
};

function App() {
  return (
    <WebSocketProvider>
      <Router>
        <AnimatedRoutes />
      </Router>
    </WebSocketProvider>
  );
}

export default App;
