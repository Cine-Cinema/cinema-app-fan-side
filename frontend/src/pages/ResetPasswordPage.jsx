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

    // Password requirements
    const passwordRequirements = [
        {
            label: "At least 8 characters",
            test: newPassword.length >= 8
        },
        {
            label: "At least one uppercase letter",
            test: /[A-Z]/.test(newPassword)
        },
        {
            label: "At least one lowercase letter",
            test: /[a-z]/.test(newPassword)
        },
        {
            label: "At least one number",
            test: /[0-9]/.test(newPassword)
        },
        {
            label: "At least one special character",
            test: /[^A-Za-z0-9]/.test(newPassword)
        }
    ];

    // Check whether all password requirements are satisfied
    const isPasswordValid = passwordRequirements.every(
        (requirement) => requirement.test
    );

    // Handle password reset
    const handleSubmit = async (e) => {

        e.preventDefault();

        setError("");

        // Check whether both password fields are filled
        if (!newPassword || !confirmPassword) {
            setError("Please fill in both password fields.");
            return;
        }

        // Check password requirements
        if (!isPasswordValid) {
            setError("Please meet all password requirements.");
            return;
        }

        // Check whether passwords match
        if (newPassword !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        // Check reset token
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
                    {/* New password field */}
                    <div className="form-group">
                        <label htmlFor="newPassword">
                            New password
                        </label>

                        <input
                            id="newPassword"
                            type="password"
                            placeholder="Enter your new password"
                            value={newPassword}
                            onChange={(e) => {
                                setNewPassword(e.target.value);
                                setError("");
                            }}
                            required
                        />

                        {/* Password requirements */}
                        <div className="password-requirements">
                            {passwordRequirements.map((requirement, index) => (
                                <p
                                    key={index}
                                    className={
                                        requirement.test
                                            ? "password-requirement valid"
                                            : "password-requirement invalid"
                                    }
                                >
                                    <span>
                                        {requirement.test ? "✓" : "✕"}
                                    </span>
                                    {requirement.label}
                                </p>
                            ))}
                        </div>
                    </div>

                    {/* Confirm new password field */}
                    <div className="form-group">

                        <label htmlFor="confirmPassword">
                            Confirm new password
                        </label>

                        <input
                            id="confirmPassword"
                            type="password"
                            placeholder="Confirm your new password"
                            value={confirmPassword}
                            onChange={(e) => {
                                setConfirmPassword(e.target.value);
                                setError("");
                            }}
                            required
                        />
                    </div>

                    {/* Error message */}
                    {error && (
                        <p className="reset-password-error">
                            {error}
                        </p>
                    )}

                    {/* Update password button */}
                    <button
                        type="submit"
                        className="reset-password-button"
                        disabled={loading || !isPasswordValid}
                    >
                        {loading ? "Updating..." : "Update Password"}
                    </button>
                </form>

                {/* Back to login */}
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