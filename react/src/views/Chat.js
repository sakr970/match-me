import React, { useEffect, useState, useRef} from 'react';
import { useParams } from 'react-router-dom';
import { authFetch } from '../auth/authFetch'
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import '../styles/Chat.css';

function Chat() {
    const { conversationId } = useParams();
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const [currentUser, setCurrentUser] = useState(null);
    const stompClient = useRef(null);
    // const backendUrl = `${window.location.protocol === 'https:' ? 'wss' : 'ws'}://${window.location.hostname}:8080`;
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const messageEndRef = useRef(null);
    

    useEffect(() => {

        const fetchCurrentUser = async () => {
            try {
                const response = await authFetch(`${backendUrl}/users/me`);
                if (response.ok) {
                    const userData = await response.json();
                    setCurrentUser(userData);
                }
            } catch (error) {
                console.error("Error fetching current user:", error);
            }
        }

        const fetchMessages = async () => {
            try {
                const response = await authFetch(`${backendUrl}/inbox/conversation/${conversationId}/messages`);
                if (response.ok) {
                    const data = await response.json();
                    setMessages(data);
                }
            } catch (error) {
                console.error("Error fetching messages: ", error);
            }
            
        }

        const connectWebSocket = () => {
            stompClient.current = new Client({
                webSocketFactory: () => new SockJS(`${backendUrl}/ws`),
                onConnect: () => {
                    console.log("Connected to STOMP WebSocket");

                    stompClient.current.subscribe(`/topic/conversation/${conversationId}`, (message) => {
                        const receivedMessage = JSON.parse(message.body);
                        setMessages((preMessages) => [...preMessages, receivedMessage]);
                    });
                },
                onStompError: (error) => {
                    console.error("STOMP connection error: ", error);
                }
            });

            stompClient.current.activate();
        }

        
        
        fetchCurrentUser();
        fetchMessages();
        connectWebSocket();

        return () => {
            if(stompClient.current) {
                stompClient.current.deactivate();
                console.log("Disconnected from Websocket!!!");
            }
        }


    }, [conversationId, backendUrl]);

    const sendMessage = async () => {
        console.log('sendMessage() was called in Chat.js');
        if (!newMessage.trim() || !currentUser) return; //this is to prevent sending empty messages

        if (stompClient.current && stompClient.current.connected) {
            const messageToSend = {
                senderId: currentUser.id,
                content: newMessage
            };

            

            stompClient.current.publish({
                destination: `/app/conversation/${conversationId}/send`,
                body: JSON.stringify(messageToSend)
            });

            setNewMessage('');
        } else {
            console.error("STOMP client not connected");
        }
        
    };

    useEffect(() => {
        messageEndRef.current?.scrollIntoView({ behavior: "smooth"});
    }, [messages]);

    
    const getOtherPartyInfo = () => {

    }

    return (
        <div className='chat'>
            <div className='profile-container'>
                <div className='profile-pic'>
                    <img src='/profile.png'/>
                </div>
                <div className='profile-info'>
                    <span className='profile-name'>name placeholder</span>
                </div>
            </div>

            <div className='messages'>
                {messages.map((msg, index) => (
                    <div key={index} className={`message ${msg.senderId === currentUser?.id ? 'sent' : 'received'}`}>
                        <div className='message-content'>{msg.content}</div>
                        <div className='message-time'>
                            {new Date(msg.timestamp).toLocaleTimeString()}
                        </div>
                    </div>
                ))}
                <div ref={messageEndRef}></div>
            </div>

            <div className='chat-input-container'>
                <input 
                    type='text'
                    value={newMessage}
                    onChange={(e) => setNewMessage(e.target.value)}
                    placeholder='Type a message...'
                    onKeyDown={(e) => {
                        if(e.key === 'Enter') {
                            sendMessage();
                        }
                    }}
                />
                <button 
                    className={newMessage.trim() ? 'visible' : ''}
                    onClick={sendMessage}
                    
                >Send</button>
            </div>
        </div>
    );
}

export default Chat;