import React, { useEffect, useState } from "react";

const backendUrl = `${window.location.protocol}//${window.location.hostname}:8080`;
function Connections() {
return(
        <div>
            <h1>Connections</h1>
                <p>Loading user data...</p>
        </div>
);
}
export default Connections;
