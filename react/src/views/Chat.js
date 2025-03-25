import React, { useEffect, useState, useRef} from 'react';
import { useParams } from 'react-router-dom';

function Chat() {
    const { conversationId } = useParams();
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const backendUrl = `ws://${window.location.protocol}//${window.location.hostname}:8080`;
    const socket = useRef(null);

    useEffect(() => {

        //websocket connection
        socket.current = new WebSocket(`ws://${window.location.hostname}:8080/chat/${conversationId}`);

        const fetchMessages = async () => {
            try {
                const response = await fetch(`${backendUrl}/chat/messages/${conversationId}`);
                const data = await response.json();
                setNewMessage(data);
            } catch (error) {
                console.log("Error fetching messages: ", error);
            }
        }

        //fetching messages from the backend
        fetchMessages();

        //listemer for incoming messages
        socket.onmessage = (event) => {
            const message = JSON.parse(event.data);
            setMessages((prevMessages) => [...prevMessages, message]);
        }

        return () => {
            socket.current.close();
        }


    }, [backendUrl, conversationId]);

    const sendMessage = () => {
        if (newMessage.trim()) {
            const message = { content: newMessage };
            socket.send(JSON.stringify(message));
            setNewMessage('');
        }
    };


    return (
        <div className='chat'>
            <div className='messages'>
                {messages.map((msg, index) => (
                    <div key={index} className='message'>
                        {msg.content}
                    </div>
                ))}
            </div>
            <input 
                type='text'
                value={newMessage}
                onChange={(e) => setNewMessage(e.target.value)}
                placeholder='Type a message...'
            />
            <button onClick={sendMessage}>Send</button>
        </div>
    );
}

export default Chat;