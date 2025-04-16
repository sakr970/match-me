import React, { createContext, useContext, useState, useEffect } from 'react';
import { useWebSocket } from '../../../WebSocketContext';
import { authFetch } from '../../../auth/authFetch';

const unreadMessagesContext = createContext();
export const unreadMessages = () => useContext(unreadMessagesContext);

export const UnreadMessagesProvider = ({ children }) => {
    const [unreadCounts, setUnreadCounts] = useState({});
    const [totalUnread, setTotalUnread] = useState(0);
    const { currentUser, subscribe, send, isConnected } = useWebSocket();
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

    useEffect(() => {
        if (!currentUser || !isConnected) return;

        const fetchUnreadCounts = async () => {
            try {
                //getting total unread messages count
                const Totalresponse = await authFetch(`${backendUrl}/api/messages/unread/count`);
                if (Totalresponse.ok) {
                    const total = await response.json();
                    setTotalUnread(total);
                }
    
                //getting unread count by conversation
                const countsResponse = await authFetch(`${backendUrl}/api/messages/unread/conversations`);
                if (countsResponse.ok) {
                    const counts = await countsResponse.json();
    
                    //converting array of objects to object with conversationID as key
                    const countsMap = {};
                    counts.forEach(item => {
                        countsMap[item.conversationId] = item.unreadCount;
                    });
                    setUnreadCounts(countsMap);
                }
            } catch (error) {
                console.error("Error fetching unread message counts: ", error);
            }
        };
    
        fetchUnreadCounts();

        //subscribing to users unread messages topic
        const unsubscribe = subscribe(`/topic/user${currentUser.id}/unread`, (data) => {
            setUnreadCounts(prev => ({
                ...prev,
                [data.conversationId]: data.unreadCount
            }));

            //updating total count
            calculateTotalUnread();
        });

        return () => {
            if (unsubscribe) unsubscribe();
        }
    }, [currentUser, isConnected, subscribe, backendUrl]);   

    //function to calculate total unread messages 
    const calculateTotalUnread = () => {
        const total = Object.values(unreadCounts).reduce((sum, count) => sum + count, 0);
        setTotalUnread(total);
    }

    //function to mark messages in a conversation as read
    const markConversationAsRead = (conversationId) => {
        if (!currentUser || !isConnected) return;

        //sending websocket message to mark messag as read
        send(`/app/conversation/${conversationId}/markAsRead`, currentUser.id);

        //updating local state
        setUnreadCounts(prev => ({
            ...prev,
            [conversationId]: 0
        }));

        //updating local count
        calculateTotalUnread();
    }
    
    const value = {
        unreadCounts,
        totalUnread,
        markConversationAsRead
    };

    return (
        <unreadMessagesContext.Provider value={value}>
            {children}
        </unreadMessagesContext.Provider>
    );
};