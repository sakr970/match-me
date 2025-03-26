import React, { useEffect, useState, useRef} from 'react';
import { useParams } from 'react-router-dom';
import '../styles/Chat.css';

function Chat() {
    const { conversationId } = useParams();
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const backendUrl = `${window.location.protocol === 'https:' ? 'wss' : 'ws'}://${window.location.hostname}:8080`;
    const socket = useRef(null);

    useEffect(() => {

        //websocket connection
        const token = localStorage.getItem('token');
        socket.current = new WebSocket(`${backendUrl}/chat/${conversationId}?token=${token}`);

        socket.current.onerror = (error) => {
            console.error('Websocket error: ', error);
        }

        socket.current.onclose = (event) => {
            console.log('Websocket closed: ', event.code, event.reason);
        }

        socket.current.onopen = () => {
            console.log('Websocket connection established');
        }

        const fetchMessages = async () => {
            try {
                const response = await fetch(`${window.location.protocol}//${window.location.hostname}:8080/inbox/conversation/${conversationId}/messages`, {headers: {'Authorization': `Bearer ${token}`}});
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                const data = await response.json();
                setMessages(data);
            } catch (error) {
                console.log("Error fetching messages: ", error);
            }
        }

        //fetching messages from the backend
        fetchMessages();

        //listemer for incoming messages
        socket.current.onmessage = (event) => {
            const message = JSON.parse(event.data);
            setMessages((prevMessages) => [...prevMessages, message]);
        }

        return () => {
            if(socket.current) {
                socket.current.close();
            }
        }


    }, [conversationId, backendUrl]);

    const sendMessage = () => {
        if (newMessage.trim()) {
            const message = { content: newMessage, sender: 'me' };
            socket.current.send(JSON.stringify(message));
            setMessages((prevMessages) => [...prevMessages, message]);
            setNewMessage('');
        }
    };


    return (
        <div className='chat'>
            <div className='messages'>
                {messages.map((msg, index) => (
                    <div key={index} className={`message ${msg.sender === 'me' ? 'sent' : 'received'}`}>
                        {msg.content}
                    </div>
                ))}
            </div>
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
            <button onClick={sendMessage}>Send</button>
        </div>
    );
}

export default Chat;