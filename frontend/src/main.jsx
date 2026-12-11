import React from "react";
import ReactDOM from "react-dom/client";

import { BrowserRouter } from "react-router-dom";

import { CapacitorUpdater } from "@capgo/capacitor-updater";

import App from "./App";

import "./index.css";
import "./App.css";

CapacitorUpdater.notifyAppReady()
    .then(() => {
        console.log("Movio app is ready for OTA updates.");
    })
    .catch((error) => {
        console.error("Updater initialization failed:", error);
    });

ReactDOM.createRoot(document.getElementById("root")).render(
    <React.StrictMode>
        <BrowserRouter>
            <App />
        </BrowserRouter>
    </React.StrictMode>

);