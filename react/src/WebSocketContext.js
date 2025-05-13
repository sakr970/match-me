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
    
    // Only attempt to connect if there's a token
    const initializeWebSocket = () => {
        const token = localStorage.getItem("token");
        if (!token) {
            // Clear any existing connection/state if we don't have a token
            if(stompClient.current) {
                stompClient.current.deactivate();
                setIsConnected(false);
                setCurrentUser(null);
            }
            return;
        }

        // Only fetch user and connect if not already connected
        const fetchCurrentUser = async () => {
            try {
                const response = await authFetch(`${backendUrl}/users/me`);
                if (response.ok) {
                    const userData = await response.json();
                    setCurrentUser(userData);
                    connectWebSocket(token);
                }
            } catch (error) {
                console.error("Error fetching current user: ", error);
            }
        }

        // Only connect if not already connected
        const connectWebSocket = (token) => {
            if (stompClient.current?.connected) return;

            stompClient.current = new Client({
                webSocketFactory: () => new SockJS(`${backendUrl}/ws`),
                connectHeaders: {
                    Authorization: `Bearer ${token}`
                },
                onConnect: () => {
                    setIsConnected(true);

                    // reconnect any subscriptions that were registered
                    for (const [destination, callback] of subscriptions.current.entries()) {
                        subscribe(destination, callback);
                    }
                },
                onStompError: (error) => {
                    console.error("WebSocket connection error: ", error);
                    setIsConnected(false);
                },
                onDisconnect: () => {
                    setIsConnected(false);
                }
            });

            stompClient.current.activate();
        }

        
            fetchCurrentUser();
        
        
    }

    // Initialize on component mount and token changes
    useEffect(() => {
        
        initializeWebSocket();
        
        // Setup listener for token changes (login/logout events)
        const handleStorageChange = (e) => {
            if (e.key === 'token') {
                initializeWebSocket();
            }
        };

        const handleTokenUpdated = () => {
            initializeWebSocket();
        }

        const handleTokenRemoved = () => {
            if(stompClient.current) {
                stompClient.current.deactivate();
                setIsConnected(false);
                setCurrentUser(null);
            }
        }
        
        window.addEventListener('storage', handleStorageChange);
        window.addEventListener('tokenUpdated', handleTokenUpdated);
        window.addEventListener('tokenRemoved', handleTokenRemoved);
        
        // Cleanup function
        return () => {
            window.removeEventListener('storage', handleStorageChange);
            window.removeEventListener('tokenUpdated', handleTokenUpdated);
            window.removeEventListener('tokenRemoved', handleTokenRemoved);
            if (stompClient.current) {
                stompClient.current.deactivate();
                setIsConnected(false);
            }
        };
    }, [backendUrl]);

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

        stompClient.current.publish({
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