import React, { useEffect, useState } from "react";
import { BrowserRouter as Router, Route, Routes, useLocation } from "react-router-dom";
import MainPage from "./views/MainPage.js";
import SignIn from "./views/LogIn.js";
import UserPage from "./views/UserPage.js";
import "./styles/theme.css";
import "./styles/index.css";
import "./styles/App.css";
import { RouteToUser, RouteToLogin } from "./auth/RouteGuards.js";
import Inbox from "./views/Inbox.js";
import Chat from "./views/Chat.js"
import { WebSocketProvider } from './WebSocketContext.js'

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
        <Route path="/login" element={<RouteToUser><SignIn /></RouteToUser>} />
        <Route path="/users/me" element={<RouteToLogin><UserPage /></RouteToLogin>} />
        <Route path="/inbox" element={<Inbox/>} />
        <Route path="/chat/:conversationId" element={<Chat />} />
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
