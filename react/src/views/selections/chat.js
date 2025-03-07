import React, { useEffect, useState } from "react";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
function Chat() {
return(
        <div>
            <h1>Chat</h1>
                <p>Loading user data...</p>
        </div>
);
}
export default Chat;
