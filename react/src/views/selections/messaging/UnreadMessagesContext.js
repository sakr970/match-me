import React, { createContext, useContext, useState, useEffect } from 'react';
import { useWebSocket } from '../../../WebSocketContext';
import { authFetch } from '../../../auth/authFetch';

const unreadMessagesContext = createContext();
export const unreadMessages = () => useContext(unreadMessagesContext);

export const UnreadMessagesProvider = ({ children }) => {
    const [unreadCounts, setUnreadCounts] = useState({});
    const [totalUnread, setTotalUnread] = useState(0);
}