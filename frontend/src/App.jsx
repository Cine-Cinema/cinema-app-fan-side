import { Routes, Route, Navigate, Outlet } from "react-router-dom";

import AuthPage from "./pages/AuthPage";
import AccountPage from "./pages/AccountPage";

import ProtectedRoute from "./components/ProtectedRoute";
import MoviesPage from "./pages/MoviesPage.jsx";
import MovieDetailsPage from "./pages/MovieDetailsPage.jsx";
import ResetPasswordPage from "./pages/ResetPasswordPage";
import Chatbot from "./components/Chatbot";

function ProtectedLayout() {

    return (
        <>
            <Outlet />
            <Chatbot />
        </>
    );
}

function App() {
    return (
        <Routes>
            <Route path="/login" element={<AuthPage />} />
            {/* Reset Password */}
            <Route path="/reset-password" element={<ResetPasswordPage />} />
            <Route element={<ProtectedRoute />}>
                <Route element={<ProtectedLayout />}>
                    <Route path="/account" element={<AccountPage />} />
                    <Route path="/movies" element={<MoviesPage />} />
                    <Route
                        path="/movies/:movieId"
                        element={<MovieDetailsPage />}
                    />
                </Route>
            </Route>
            <Route
                path="/"
                element={<Navigate to="/login" replace />}
            />
        </Routes>
    );
}

export default App;