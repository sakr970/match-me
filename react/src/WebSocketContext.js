import React, { createContext, useContext, useEffect, useRef, useState} from 'react';
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs';
import { authFetch } from './auth/authFetch';

const WebSocketContext = createContext(null);

export const useWebSocket = () => useContext(WebSocketContext);

export const WebSocketProvider = ({ children }) => {
    const stompClient = useRef(null);
    const [isConnected, setIsConnected] = useState(false);
    const [currentUser, setCurrentUser] = useState(null);
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const subscriptions = useRef(new Map());

    useEffect(() => {
        const token = localStorage.getItem("token");
        if (!token) return;

        //fetching the logged in user info
        const fetchCurrentUser = async () => {
            try {
                const response = await authFetch(`${backendUrl}/users/me`);
                if (response.ok) {
                    const userData = await response.json();
                    setCurrentUser(userData);
                    connectWebSocket();
                }
            } catch (error) {
                console.error("Error fetching current user: ", error);
            }
        }

        //connecting to WebSocket
        const connectWebSocket = () => {
            if (stompClient.current?.connected) return;

            stompClient.current = new Client({
                webSocketFactory: () => new SockJS(`${backendUrl}/ws`),
                onConnect: () => {
                    console.log("Connected to WebSocket!");
                    setIsConnected(true);

                    // reconnect any subscriptions that were registered
                    for (const [destination, callback] of subscriptions.current.entries()) {
                        subscribe(destination, callback);
                    }
                },

                onStompError: (error) => {
                    console.error("WebSocket connection error: " ,error);
                    setIsConnected(false);
                },

                onDisconnect: () => {
                    console.log("Disconnected from Websocket!");
                    setIsConnected(false);
                }
                
            });

            stompClient.current.activate();
        }

        fetchCurrentUser();

        return () => {
            if(stompClient.current) {
                stompClient.current.deactivate();
                setIsConnected(false);
            }
        };
    }, [backendUrl]);

    //another useEffect to check for token changes to reconnect or disconnect
    useEffect(() => {
        const handleStorageChange = (e) => {
            if(e.key === 'token') {
                if(!e.newValue && stompClient.current) {
                    //user logged out
                    stompClient.current.deactivate();
                    setIsConnected(false);
                    setCurrentUser(null);
                } else if (e.newValue && !stompClient.current?.connected) {
                    //user logged in
                    window.location.reload(); //reload to connect
                }
            }
        };

        window.addEventListener('storage', handleStorageChange);
        return () => window.removeEventListener('storage', handleStorageChange);
    }, []);

    //subscribe to a topic
    const subscribe = (destination, callback) => {
        if (!stompClient.current?.connected) {
            //storing subscription for when connection established
            subscriptions.current.set(destination, callback);
            return null;
        }

        const subscription = stompClient.current.subscribe(destination, (message) => {
            const data = JSON.parse(message.body);
            callback(data);
        });

        //storing subscription reference
        subscriptions.current.set(destination, callback);

        return () => {
            subscription.unsubscribe();
            subscriptions.current.delete(destination);
        };
    };

    //sending a message
    const send = (destination, body) => {
        if (!stompClient.current?.connected) {
            console.error("Cannot send message: Websocket not connected!");
            return false;
        }

        stompClient.current.publishj({
            destination,
            body: JSON.stringify(body)
        })

        return true;
    };

    const value = {
        isConnected,
        currentUser,
        subscribe,
        send,
        client: stompClient.current
    };

    return (
        <WebSocketContext.Provider value={value}>
            {children}
        </WebSocketContext.Provider>
    );

}