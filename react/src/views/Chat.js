import React, { useEffect, useState } from 'react';


function Chat() {
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const backendUrl = `ws://${window.location.protocol}//${window.location.hostname}:8080`;

    useEffec(() => {

        //websocket connection
        socket = new WebSocket(`ws://${window.location.hostname}:8080/chat`);

        const fetchMessages = async () => {
            try {
                const response = await fetch(`${backendUrl}/chat/messages`);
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
            socket.close();
        }


    }, [backendUrl]);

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
                {messages.map((msg, index) => {
                    <div key={index} className='message'>
                        {meg.content}
                    </div>
                })}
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