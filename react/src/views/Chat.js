import React, { useEffect, useState, useRef} from 'react';
import { useParams } from 'react-router-dom';
import { authFetch } from '../auth/authFetch'
import '../styles/Chat.css';
import { useWebSocket } from '../WebSocketContext';
import StatusIndicator from '../resusable-components/StatusIndicator';
import NavButtons from '../resusable-components/NavButtons';

function Chat() {
    const { conversationId } = useParams();
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const { currentUser, subscribe, send, isConnected } = useWebSocket();
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const messageEndRef = useRef(null);
    const [otherUser, setOtherUser] = useState(null);
    const [isTyping, setIsTyping] = useState(false);
    const typingTimoutRef = useRef(null);

    useEffect(() => {
        const fetchConversationDetails = async () => {
            try {
                const response = await authFetch(`${backendUrl}/inbox/conversations/${conversationId}`);
                if (response.ok) {
                    const conversation = await response.json();
                    //determining which user is the other person in the conversation
                    const otherUserId = currentUser.id === conversation.user1Id ? conversation.user2Id : conversation.user1Id;
                    const otherUserName = currentUser.id === conversation.user1Id ? conversation.user2Username : conversation.user1Username;
                    
                    setOtherUser({
                        id: otherUserId,
                        username: otherUserName
                    });
                }
            } catch (error) {
                console.error("Error fetching conversation details: ", error);
            }
        };

        if(currentUser) {
            fetchConversationDetails();
        }
    }, [conversationId, currentUser, backendUrl]);



    useEffect(() => {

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

        fetchMessages();

        //subscibing to conversation updates
        const unsubscibe = subscribe(`/topic/conversation/${conversationId}`, (message) => {
            setMessages((prevMessages) => [...prevMessages, message]);
        });

        //subscribing to typing indicator at new endpoint 
        const subscribeTyping = subscribe(`/topic/conversation/${conversationId}/typing`, (typingUpdate) => {
            if (typingUpdate.userId !== currentUser?.id) {
                setIsTyping(typingUpdate.isTyping);
            }
        });

        return () => {
            if (unsubscibe) unsubscibe();
            if (unsubscribeTyping) subscribeTyping();
        };

    }, [conversationId, backendUrl, subscribe, currentUser]);

    const handleTyping = (e) => {
        setNewMessage(e.target.value);

        //only sending typing indicator if connected and we have user info
        if (!isConnected || !currentUser ) return;

        //send typing started event
        send(`/app/conversation/${conversationId}/typing`, {
            userId: currentUser.id,
            isTyping: true
        });

        //clearing existing timeout
        if (typingTimoutRef.current) {
            clearTimeout(typingTimoutRef.current)
        }

        // setting timeout to send typong stopped event after 2 seconds of inactivity
        typingTimoutRef.current = setTimeout(() => {
            send(`/app/conversation/${conversationId}/typing`, {
                userId: currentUser.id,
                isTyping: false
            });
        }, 2000);
    };


    const sendMessage = async () => {
        if (!newMessage.trim() || !currentUser || !isConnected) return;

        const messageToSend = {
            senderId: currentUser.id,
            content: newMessage
        };

        const success = send(`/app/conversation/${conversationId}/send`, messageToSend);
        if (success) {
            setNewMessage('');
        }
        
    };

    useEffect(() => {
        messageEndRef.current?.scrollIntoView({ behavior: "smooth"});
    }, [messages]);


    return (
        <div className='chat'>
            <div className='profile-container'>
                <div className='profile-pic'>
                    <img src='/profile.png' alt='profile-pic'/>
                </div>
                <div className='profile-info'>
                    <span className='profile-name'>{otherUser?.username || 'Loading...'}</span>
                    {otherUser && <StatusIndicator userId={otherUser.id} className='status-indicator' />}
                    {isTyping && <span className='typing-indicator'>typing...</span>}
                </div>
            </div>

            <div className='chat-messages'>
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
                    className='chat-input'
                    type='text'
                    value={newMessage}
                    onChange={(e) => setNewMessage(e.target.value)}
                    placeholder='Type a message...'
                    onKeyDown={(e) => {
                        if(e.key === 'Enter') {
                            sendMessage();
                            //sending typing stopped when message is sent
                            send(`/app/conversation/${conversationId}/typing`, {
                                userId: currentUser.id,
                                isTyping: false
                            });
                        }
                    }}
                />
                <button 
                    className={`send-button ${newMessage.trim() ? 'visible' : ''}`}
                    onClick={sendMessage}
                    
                >↑</button>
            </div>
            <div className='nav-button-container'>
                <NavButtons />
            </div>
        </div>
    );
}

export default Chat;