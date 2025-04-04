import React, { useState, useEffect } from 'react';
import { useWebSocket } from '../WebSocketContext';
import '../styles/StatusIndicator.css';

const StatusIndicator = ({ userId }) => {
    const [isOnline, setIsOnline ] = useState(false);
    const { subscribe } = useWebSocket();
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;

    useEffect(() => {

        const fetchUserStatus = async () => {
            try {
                const response = await fetch(`${backendUrl}/user-status/${userId}`, {
                    headers: {
                        'Authorization': `Bearer ${localStorage.getItem('token')}`
                    }
                });
                if (response.ok) {
                    const status = await response.json();
                    console.log("Response: ", status);
                    setIsOnline(status === 'ONLINE');
                }
            } catch (error) {
                console.error('Error fetching user status: ', error);
            }
        };

        fetchUserStatus();

        const unsubscribe = subscribe('/topic/user-status', (statusUpdate) => {
            if (statusUpdate.userId === userId) {
                setIsOnline(statusUpdate.status === 'ONLINE');
            }
        });

        return () => {
            if (unsubscribe) unsubscribe();
        }

    }, [userId, backendUrl, subscribe]);

    return (
        <div className={`status-indicator ${isOnline ? 'online' : 'offline'}`}>
            <span className='status-dot'></span>
            <span className='status-text'>{isOnline ? 'Online' : 'Offline'}</span>
        </div>
    )
}

export default StatusIndicator;