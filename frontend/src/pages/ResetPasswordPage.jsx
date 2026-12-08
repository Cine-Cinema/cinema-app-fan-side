import { useState } from "react";
import { useSearchParams, useNavigate } from "react-router-dom";

import { resetPassword } from "../services/authService";

import "./ResetPasswordPage.css";

function ResetPasswordPage() {

    const [searchParams] = useSearchParams();
    const navigate = useNavigate();

    const token = searchParams.get("token");

    const [newPassword, setNewPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");

    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (e) => {

        e.preventDefault();

        setError("");

        if (!newPassword || !confirmPassword) {
            setError("Please fill in both password fields.");
            return;
        }

        if (newPassword !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        if (!token) {
            setError("Invalid or missing password reset link.");
            return;
        }

        setLoading(true);

        try {

            await resetPassword(token, newPassword);

            navigate("/login", {
                state: {
                    message: "Your password has been updated successfully. Please sign in."
                }
            });

        } catch (err) {

            setError(err.message || "Failed to reset password.");

        } finally {

            setLoading(false);

        }
    };

    return (

        <div className="reset-password-page">

            <div className="reset-password-card">

                <div className="reset-password-heading">

                    <h2>Reset Your Password</h2>

                    <p>
                        Create a new password for your Movio account.
                        Enter your new password below.
                    </p>

                </div>

                <form
                    className="reset-password-form"
                    onSubmit={handleSubmit}
                >

                    <div className="form-group">

                        <label htmlFor="newPassword">
                            New password
                        </label>

                        <input
                            id="newPassword"
                            type="password"
                            placeholder="Enter your new password"
                            value={newPassword}
                            onChange={(e) => setNewPassword(e.target.value)}
                            required
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="confirmPassword">
                            Confirm new password
                        </label>

                        <input
                            id="confirmPassword"
                            type="password"
                            placeholder="Confirm your new password"
                            value={confirmPassword}
                            onChange={(e) => setConfirmPassword(e.target.value)}
                            required
                        />

                    </div>

                    {error && (
                        <p className="reset-password-error">
                            {error}
                        </p>
                    )}

                    <button
                        type="submit"
                        className="reset-password-button"
                        disabled={loading}
                    >
                        {loading ? "Updating..." : "Update Password"}
                    </button>

                </form>

                <button
                    type="button"
                    className="reset-password-back"
                    onClick={() => navigate("/login")}
                >
                    ← Back to Login
                </button>

            </div>

        </div>

    );
}

export default ResetPasswordPage;