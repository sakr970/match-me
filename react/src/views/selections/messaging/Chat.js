import React, { useEffect, useState, useRef} from 'react';
import { authFetch } from '../../../auth/authFetch';
import '../../../styles/Chat.css'
import { useWebSocket } from '../../../WebSocketContext';
import StatusIndicator from './StatusIndicator';
import { useUnreadMessages } from "./UnreadMessagesContext";

function Chat({ conversationId }) {
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const { currentUser, subscribe, send, isConnected } = useWebSocket();
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const messageEndRef = useRef(null);
    const [otherUser, setOtherUser] = useState(null);
    const [isTyping, setIsTyping] = useState(false);
    const typingTimoutRef = useRef(null);
    const { markConversationAsRead } = useUnreadMessages();
    const hasMarkedAsReadRef = useRef(false);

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

    //separate effect just for getting messages
    useEffect(() => {
        //resetting the read marker when conversation changes
        hasMarkedAsReadRef.current = false;

        const fetchMessages = async () => {
            try {
                const response = await authFetch(`${backendUrl}/inbox/conversation/${conversationId}/messages`);
                if (response.ok) {
                    const data = await response.json();
                    setMessages(data);
                    //only marking as read once per conversation load
                    if (!hasMarkedAsReadRef.current && currentUser && isConnected) {
                        markConversationAsRead(conversationId);
                        hasMarkedAsReadRef.current = true;
                    }
                }
            } catch (error) {
                console.error("Error fetching messages: ", error);
            }
            
        }

        if(conversationId) {
            fetchMessages();
        }

    }, [conversationId, backendUrl, currentUser, isConnected]);

    //separate effect for websocket subscription
    useEffect(() => {
        if (!conversationId || !currentUser || !isConnected) return;

        //subscibing to conversation updates
        const unsubscibe = subscribe(`/topic/conversation/${conversationId}`, (message) => {
            setMessages((prevMessages) => [...prevMessages, message]);
            //mark new message as read if from other user
            if (message.senderId !== currentUser.id) {
                markConversationAsRead(conversationId);
            }
        });

        //subscribing to typing indicator at new endpoint 
        const subscribeTyping = subscribe(`/topic/conversation/${conversationId}/typing`, (typingUpdate) => {
            console.log("Received typing update: ", typingUpdate);
            if (typingUpdate.userId !== currentUser?.id) {
                console.log("Setting isTyping to:", typingUpdate.typing);
                setIsTyping(typingUpdate.typing);
            }
        });

        return () => {
            if (unsubscibe) unsubscibe();
            if (subscribeTyping) subscribeTyping();
        };
    }, [conversationId, subscribe, currentUser, isConnected]);

    useEffect(() => {
        console.log("isTyping state changed to:", isTyping);
    }, [isTyping]);

    const handleTyping = (e) => {
        setNewMessage(e.target.value);

        //only sending typing indicator if connected and we have user info
        if (!isConnected || !currentUser ) return;

        //send typing started event
        send(`/app/conversation/${conversationId}/typing`, {
            userId: currentUser.id,
            typing: true
        });

        console.log('Sending typing started event from client!');

        //clearing existing timeout
        if (typingTimoutRef.current) {
            clearTimeout(typingTimoutRef.current)
        }

        // setting timeout to send typong stopped event after 2 seconds of inactivity
        typingTimoutRef.current = setTimeout(() => {
            send(`/app/conversation/${conversationId}/typing`, {
                userId: currentUser.id,
                typing: false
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
            <div className='chat-profile-container'>
                <div className='profile-pic'>
                    <img src='/profile.png' alt='profile-pic'/>
                </div>
                <div >
                    <span className='profile-name'>{otherUser?.username || 'Loading...'}</span>
                    {otherUser && <StatusIndicator userId={otherUser.id} className='status-indicator' />}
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

            {isTyping && (
                <div className="typing-indicator-container">
                    <span className='typing-indicator'>typing...</span>
                </div>
            )}

            <div className='chat-input-container'>
                <input 
                    className='chat-input'
                    type='text'
                    value={newMessage}
                    onChange={handleTyping}
                    placeholder='Type a message...'
                    onKeyDown={(e) => {
                        if(e.key === 'Enter') {
                            sendMessage();
                            //sending typing stopped when message is sent
                            send(`/app/conversation/${conversationId}/typing`, {
                                userId: currentUser.id,
                                typing: false
                            });
                        }
                    }}
                />
                <button 
                    className={`send-button ${newMessage.trim() ? 'visible' : ''}`}
                    onClick={sendMessage}
                >↑</button>
            </div>
        </div>
    );
}

export default Chat;