import React, { useEffect, useState, useRef} from 'react';
import { authFetch } from '../../../auth/authFetch';
import '../../../styles/Chat.css'
import { useWebSocket } from '../../../WebSocketContext';
import StatusIndicator from './StatusIndicator';
import { useUnreadMessages } from "./UnreadMessagesContext";

function Chat({ conversationId, onViewOtherProfile }) {
    const [messages, setMessages] = useState([]);
    const [page, setPage] = useState(null);
    const [pageSize] = useState(50); //Adjust this use state for the message history pagination size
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

    useEffect(() => {
        const init = async () => {
            const countRes = await authFetch(`${backendUrl}/inbox/conversation/${conversationId}/messages/count`);
            if (countRes.ok) {
                const count = await countRes.json();
                const lastPage = Math.max(0, Math.floor((count - 1) / pageSize));
                setPage(lastPage);
                fetchInitialMessages(lastPage, count);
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

    const fetchMessages = async (pageNum, replace = false) => {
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
            }
        } finally {
            setIsLoading(false);
        }
    }

    const fetchInitialMessages = async (lastPage, totalCount) => {
        const response = await authFetch(`${backendUrl}/inbox/conversation/${conversationId}/messages?page=${lastPage}&size=${pageSize}`);
        if (response.ok) {
            let data = await response.json();
            if (data.length < pageSize && lastPage > 0) {
                const prevPage = lastPage -1;
                const prevResponse = await authFetch(`${backendUrl}/inbox/conversation/${conversationId}/messages?page=${prevPage}&size=${pageSize}`);
                if (prevResponse.ok) {
                    const prevData = await prevResponse.json();
                    data = [...prevData, ...data].slice(-pageSize);
                }
            }
            setMessages(data);
            setPage(lastPage);
            setHasMore(lastPage > 0);
        }
    }

    const loadEarlierMessages = () => {
        if (page > 0 && !isLoading) {
            isPaginatingRef.current = true;
            const prevPage = page -1;
            setPage(prevPage);
            fetchMessages(prevPage);
        }
    }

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
                    const profileResponse = await authFetch(`${backendUrl}/users/${otherUserId}/profile`);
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
            if (typingUpdate.userId !== currentUser?.id) {
                setIsTyping(typingUpdate.typing);
            }
        });

        return () => {
            if (unsubscibe) unsubscibe();
            if (subscribeTyping) subscribeTyping();
        };
    }, [conversationId, subscribe, currentUser, isConnected]);

    const handleTyping = (e) => {
        setNewMessage(e.target.value);

        //only sending typing indicator if connected and we have user info
        if (!isConnected || !currentUser ) return;

        //send typing started event
        send(`/app/conversation/${conversationId}/typing`, {
            userId: currentUser.id,
            typing: true
        });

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
        }, 1000);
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
        if (!isPaginatingRef.current) {
            messageEndRef.current?.scrollIntoView({ behavior: "smooth"});
        }
        isPaginatingRef.current = false;
    }, [messages, isTyping]);

    const formatTimestamp = (timestamp) => {
        const date = new Date(timestamp)
        const day = date.getDate().toString().padStart(2, '0');
        const month = (date.getMonth() + 1).toString().padStart(2, '0');
        const year = date.getFullYear();
        const hours = date.getHours().toString().padStart(2, '0');
        const minutes = date.getMinutes().toString().padStart(2, '0');
        return `${day}/${month}/${year} ${hours}:${minutes}`;
    }

    const toggleTimestamp = (messageId) => {
        if (expandedMessageId === messageId) {
            setExpandedMessageId(null);
        } else {
            setExpandedMessageId(messageId);
        }
    }

    const getProfileImageUrl = () => {
        return otherUserProfile?.profilePicture ?
            `${backendUrl}/profile_pictures/${otherUserProfile.profilePicture}` :
            `${backendUrl}/default.png`;
    }

    const viewProfile = () => {
        if (otherUser?.id) {
            onViewOtherProfile(otherUser.id);
        }
    }

    return (
        <div className='chat'>
            <div className='chat-profile-container' onClick={viewProfile} >
                <img className='chat-profile-pic' src={getProfileImageUrl()} alt='profile-pic'/>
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