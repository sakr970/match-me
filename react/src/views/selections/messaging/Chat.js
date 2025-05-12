import React, { useEffect, useState, useRef} from 'react';
import { authFetch } from '../../../auth/authFetch';
import '../../../styles/Chat.css'
import { useWebSocket } from '../../../WebSocketContext';
import StatusIndicator from './StatusIndicator';
import { useUnreadMessages } from "./UnreadMessagesContext";
import { formatTimestamp, getProfileImageUrl } from './messageUtils';
import { useNavigate } from 'react-router-dom';

function Chat({ conversationId, onViewOtherProfile }) {
    const [messages, setMessages] = useState([]);
    const [page, setPage] = useState(null);
    const [pageSize] = useState(30); //Adjust this use state for the message history pagination size
    const [hasMore, setHasMore] = useState(true);
    const [isLoading, setIsLoading] = useState(false);
    const [newMessage, setNewMessage] = useState('');
    const { currentUser, subscribe, send, isConnected } = useWebSocket();
    const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
    const messageEndRef = useRef(null);
    const [otherUser, setOtherUser] = useState(null);
    const [isTyping, setIsTyping] = useState(false);
    const typingTimoutRef = useRef(null);
    const { markConversationAsRead } = useUnreadMessages();
    const hasMarkedAsReadRef = useRef(false);
    const [expandedMessageId, setExpandedMessageId] = useState(null);
    const [otherUserProfile, setOtherUserProfile] = useState(null);
    const isPaginatingRef = useRef(false);
    const navigate = useNavigate();

    const fetchMessages = async ({ pageNum, replace = false, markAsRead = false }) => {
        setIsLoading(true);
        try {
            const response = await authFetch(`${backendUrl}/inbox/conversation/${conversationId}/messages?page=${pageNum}&size=${pageSize}`);
            if (response.ok) {
                const data = await response.json();
                if(replace) {
                    setMessages(data);
                } else {
                    setMessages(prev => [...data, ...prev]);
                }
                setHasMore(pageNum > 0);

                if (markAsRead && currentUser && isConnected && !hasMarkedAsReadRef.current) {
                    markConversationAsRead(conversationId);
                    hasMarkedAsReadRef.current = true;
                }
            }
        } finally {
            setIsLoading(false);
        }
    }

    const loadEarlierMessages = () => {
        if (page > 0 && !isLoading) {
            isPaginatingRef.current = true;
            const prevPage = page -1;
            setPage(prevPage);
            fetchMessages({ pageNum: prevPage });
        }
    }

    const handleTyping = (e) => {
        setNewMessage(e.target.value);

        if (!isConnected || !currentUser ) return;

        send(`/app/conversation/${conversationId}/typing`, { //send typing started event
            userId: currentUser.id,
            typing: true
        });

        if (typingTimoutRef.current) { //clearing existing timeout
            clearTimeout(typingTimoutRef.current)
        }
        // setting timeout to send typing stopped event after 1 second of inactivity
        typingTimoutRef.current = setTimeout(() => {
            send(`/app/conversation/${conversationId}/typing`, {
                userId: currentUser.id,
                typing: false
            });
        }, 1000); // <-- time in miliseconds. Change this to change how long the tying indicator appears for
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

    const toggleTimestamp = (messageId) => {
        if (expandedMessageId === messageId) {
            setExpandedMessageId(null);
        } else {
            setExpandedMessageId(messageId);
        }
    }

    const viewProfile = () => {
        if (otherUser?.id) {
            onViewOtherProfile(otherUser.id);
        }
    }

    useEffect(() => {
        const init = async () => {
            const countRes = await authFetch(`${backendUrl}/inbox/conversation/${conversationId}/messages/count`);
            if (countRes.ok) {
                const count = await countRes.json();
                const lastPage = Math.max(0, Math.floor((count - 1) / pageSize));
                setPage(lastPage);
                fetchMessages({ pageNum: lastPage, replace: true, markAsRead: true });
            }
        };
        if (conversationId) {
            setMessages([]);
            setHasMore(true);
            setIsLoading(false);
            setPage(null);
            init();
        }
    }, [conversationId]);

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

                    //fetching other user profile information to get their profile picture
                    const profileResponse = await authFetch(`${backendUrl}/users/${otherUserId}`);
                    if (profileResponse.ok) {
                        const profileData = await profileResponse.json();
                        setOtherUserProfile(profileData);
                    }
                }
            } catch (error) {
                console.error("Error fetching conversation details: ", error);
            }
        };

        if(currentUser) {
            fetchConversationDetails();
        }
    }, [conversationId, currentUser, backendUrl]);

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
            if (typingUpdate.userId !== currentUser?.id) {
                setIsTyping(typingUpdate.typing);
            }
        });

        return () => {
            if (unsubscibe) unsubscibe();
            if (subscribeTyping) subscribeTyping();
        };
    }, [conversationId, subscribe, currentUser, isConnected]);

    useEffect(() => {
        if (!isPaginatingRef.current) {
            messageEndRef.current?.scrollIntoView({ behavior: "smooth"});
        }
        isPaginatingRef.current = false;
    }, [messages, isTyping]);

    return (
        <div className='chat'>
            <div className='chat-profile-container' onClick={viewProfile} >
                <img className='chat-profile-pic' src={getProfileImageUrl(otherUserProfile, backendUrl)} alt='profile-pic'/>
                <div >
                    <span className='chat-profile-name'>{otherUser?.username || 'Loading...'}</span>
                    {otherUser && <StatusIndicator userId={otherUser.id} className='status-indicator' />}
                </div>
            </div>

            <div className='chat-messages'>
                {hasMore && (
                    <div className="load-more-container">
                        <button
                            className="load-more-button"
                            onClick={loadEarlierMessages}
                            disabled={isLoading}
                        >
                            {isLoading ? "Loading..." : "Load earlier messages"}
                        </button>
                    </div>
                )}

                {messages.map((msg, index) => (
                    <div 
                        key={index} title={formatTimestamp(msg.timestamp)} 
                        className={`message ${msg.senderId === currentUser?.id ? 'sent' : 'received'}`}
                        onClick={() => toggleTimestamp(index)}
                    >
                        <div className='message-content'>{msg.content}</div>

                        {expandedMessageId === index && (
                            <div className={`timestamp-expanded ${msg.senderId === currentUser?.id ? 'sent' : 'received'}`}>
                                {formatTimestamp(msg.timestamp)}
                            </div>
                        )}

                    </div>
                    
                ))}


                {isTyping && (
                    <div className="typing-indicator-container">
                        <span className='typing-indicator'>typing</span>
                    </div>
                )}


                <div ref={messageEndRef}></div>
            </div>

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