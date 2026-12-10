import { useState, useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";

import {
    login,
    registerFan,
    verifyRegistrationOtp,
    resendRegistrationOtp,
    forgotPassword
} from "../services/authService";

import "./AuthPage.css";

function AuthPage() {

    const navigate = useNavigate();
    const location = useLocation();

    // Controls which page is displayed
    const [activeView, setActiveView] = useState("login");

    // Form fields
    const [fullName, setFullName] = useState("");
    const [email, setEmail] = useState("");
    const [emailError, setEmailError] = useState("");
    const [password, setPassword] = useState("");
    const [phone, setPhone] = useState("");

    // OTP verification
    const [isOtpStep, setIsOtpStep] = useState(false);
    const [otp, setOtp] = useState("");

    // OTP resend countdown
    const [resendCountdown, setResendCountdown] = useState(0);
    const [resendLoading, setResendLoading] = useState(false);

    // Show or hide password
    const [showPassword, setShowPassword] = useState(false);

    // Loading and messages
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(
        location.state?.message || ""
    );

    const isRegister = activeView === "register";
    const isForgotPassword = activeView === "forgot";

    // Password requirements
    const passwordRequirements = [
        {
            label: "At least 8 characters",
            test: password.length >= 8
        },
        {
            label: "At least one uppercase letter",
            test: /[A-Z]/.test(password)
        },
        {
            label: "At least one lowercase letter",
            test: /[a-z]/.test(password)
        },
        {
            label: "At least one number",
            test: /[0-9]/.test(password)
        },
        {
            label: "At least one special character",
            test: /[^A-Za-z0-9]/.test(password)
        }
    ];

    const isPasswordValid = passwordRequirements.every(
        (requirement) => requirement.test
    );

    // OTP resend countdown timer
    useEffect(() => {

        if (!isOtpStep || resendCountdown === 0) {
            return;
        }

        const timer = setInterval(() => {
            setResendCountdown((previous) =>
                Math.max(previous - 1, 0)
            );
        }, 1000);

        return () => clearInterval(timer);

    }, [isOtpStep, resendCountdown > 0]);

    // Switch between login, registration and forgot password
    function handleViewChange(view) {

        setActiveView(view);

        setError("");
        setSuccess("");
        setEmailError("");
        setShowPassword(false);
    }

    // Handle login and registration
    async function handleSubmit(event) {

        event.preventDefault();

        // Check password requirements during registration
        if (activeView === "register" && !isPasswordValid) {
            setError("Please meet all password requirements.");
            return;
        }

        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!emailPattern.test(email)) {
            setEmailError("Please enter a valid email address.");
            return;
        }

        setError("");
        setSuccess("");
        setEmailError("");
        setLoading(true);

        try {

            if (activeView === "login") {

                await login(email, password);

                navigate("/movies");

            } else {

                await registerFan(fullName, email, password, phone);

                setIsOtpStep(true);
                setOtp("");
                setResendCountdown(60);     // This starts the 60-second countdown immediately after the initial OTP is successfully sent.
                setSuccess("A verification OTP has been sent to your email.");
            }

        } catch (err) {

            setError(err.message || "Something went wrong.");

        } finally {

            setLoading(false);

        }
    }

    // Handle OTP verification
    async function handleOtpSubmit(event) {

        event.preventDefault();

        setError("");
        setSuccess("");

        if (!/^\d{6}$/.test(otp)) {
            setError("Please enter a valid 6-digit OTP.");
            return;
        }

        setLoading(true);

        try {

            await verifyRegistrationOtp(email, otp);

            setIsOtpStep(false);
            setOtp("");
            setActiveView("login");

            setFullName("");
            setPassword("");
            setPhone("");

            setSuccess("Email verified! Registration completed successfully. Please sign in.");

        } catch (err) {
            if (err.message.toLowerCase().includes("incorrect")) {
                setError("Incorrect OTP. Please try again.");
            } else {
                setError(err.message || "OTP verification failed.");
            }
        } finally {
            setLoading(false);
        }
    }

    // Handle OTP resend
    async function handleResendOtp() {

        setError("");
        setSuccess("");
        setResendLoading(true);

        try {

            await resendRegistrationOtp(email);

            setOtp("");
            setResendCountdown(60);
            setSuccess("A new verification OTP has been sent to your email.");

        } catch (err) {
            setError(err.message || "Failed to resend OTP.");

        } finally {
            setResendLoading(false);
        }
    }

    // Handle forgot password
    async function handleForgotPassword(event) {

        event.preventDefault();

        setError("");
        setSuccess("");

        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!emailPattern.test(email)) {
            setEmailError("Please enter a valid email address.");
            return;
        }

        setEmailError("");
        setLoading(true);

        try {

            await forgotPassword(email);

            setSuccess(
                "If an account exists with that email, a password reset link has been sent. Please check your inbox."
            );

        } catch (err) {

            setError(err.message || "Failed to send password reset link.");

        } finally {

            setLoading(false);

        }
    }

    return (

        <div className="auth-page">

            {/* Header */}
            <header className="auth-header">

                <div className="header-content">

                    <div className="brand">

                        <div className="brand-icon">

                            <svg
                                viewBox="0 0 24 24"
                                fill="none"
                                stroke="currentColor"
                                strokeWidth="1.8"
                            >
                                <rect x="5" y="3" width="14" height="18" rx="2" />
                                <path d="M9 3v18M15 3v18M5 8h4M15 8h4M5 16h4M15 16h4" />
                            </svg>

                        </div>

                        <span>Movio</span>

                    </div>

                    <span className="portal-text">
                        Cinema portal
                    </span>

                </div>

            </header>


            {/* Main content */}
            <main className="auth-main">

                {/* Left promotional section */}
                <section className="hero-section">

                    <p className="hero-eyebrow">
                        <span></span>
                        YOUR NIGHT AT THE MOVIES
                    </p>

                    <h1>
                        Big stories.
                        <br />
                        <span>Your seat.</span>
                    </h1>

                    <p className="hero-description">
                        Discover what’s playing, choose the perfect seats together,
                        and confirm your cinema night in a few simple steps.
                    </p>

                    <div className="feature-list">

                        <div className="feature-item">
                            <div className="feature-icon">▤</div>
                            <span>Curated releases</span>
                        </div>

                        <div className="feature-item">
                            <div className="feature-icon">▣</div>
                            <span>Pick together</span>
                        </div>

                        <div className="feature-item">
                            <div className="feature-icon">♧</div>
                            <span>Instant booking</span>
                        </div>

                    </div>

                </section>


                {/* Authentication card */}
                <section className="auth-card">

                    {/* OTP Verification page */}
                    {isOtpStep ? (

                        <>
                            <div className="form-heading">

                                <h2>Verify your email</h2>

                                <p>
                                    We've sent a 6-digit verification code to
                                    <strong> {email}</strong>.
                                    Enter the code below to complete your registration.
                                </p>

                            </div>

                            <form onSubmit={handleOtpSubmit}>

                                <div className="form-group">

                                    <label htmlFor="otp">
                                        Verification code
                                    </label>

                                    <input
                                        id="otp"
                                        type="text"
                                        placeholder="Enter 6-digit OTP"
                                        value={otp}
                                        onChange={(event) => {
                                            const value = event.target.value.replace(/\D/g, "");
                                            setOtp(value.slice(0, 6));
                                        }}
                                        maxLength={6}
                                        inputMode="numeric"
                                        autoComplete="one-time-code"
                                        required
                                    />

                                </div>

                                {error && (
                                    <p className="form-error">{error}</p>
                                )}

                                {success && (
                                    <p className="form-success">{success}</p>
                                )}

                                <button
                                    type="submit"
                                    className="submit-button"
                                    disabled={loading}
                                >
                                    {loading ? "Verifying..." : "Verify email →"}
                                </button>

                                <div className="resend-otp-section">

                                    {resendCountdown > 0 ? (

                                        <p>
                                            Resend OTP in  <strong>{resendCountdown}s</strong>
                                        </p>

                                    ) : (

                                        <button
                                            type="button"
                                            className="resend-otp-button"
                                            onClick={handleResendOtp}
                                            disabled={resendLoading || loading}
                                        >
                                            {resendLoading ? "Sending..." : "Resend OTP"}
                                        </button>

                                    )}

                                </div>

                            </form>

                            <button
                                type="button"
                                className="back-to-login"
                                onClick={() => {
                                    setIsOtpStep(false);
                                    setOtp("");
                                    setError("");
                                    setSuccess("");
                                    setActiveView("register");
                                }}
                            >
                                ← Back to Registration
                            </button>
                        </>

                    ) : isForgotPassword ? (

                        <>

                            <div className="form-heading">

                                <h2>Forgot your password?</h2>

                                <p>
                                    Enter your registered email address and
                                    we'll help you reset your password.
                                </p>

                            </div>

                            <form onSubmit={handleForgotPassword}>

                                <div className="form-group">

                                    <label htmlFor="forgotEmail">
                                        Email address
                                    </label>

                                    <input
                                        id="forgotEmail"
                                        type="email"
                                        placeholder="Enter your email"
                                        value={email}
                                        onChange={(event) => {
                                            setEmail(event.target.value);
                                            setEmailError("");
                                        }}
                                        required
                                    />

                                    {emailError && (
                                        <p className="form-error">
                                            {emailError}
                                        </p>
                                    )}

                                </div>

                                {error && (
                                    <p className="form-error">{error}</p>
                                )}

                                {success && (
                                    <p className="form-success">{success}</p>
                                )}

                                <button
                                    type="submit"
                                    className="submit-button"
                                    disabled={loading}
                                >
                                    {loading ? "Sending..." : "Send reset link →"}
                                </button>

                            </form>

                            <button
                                type="button"
                                className="back-to-login"
                                onClick={() => handleViewChange("login")}
                            >
                                ← Back to Login
                            </button>

                        </>

                    ) : (

                        <>

                            {/* Form heading */}
                            <div className="form-heading">

                                <h2>
                                    {isRegister
                                        ? "Join the front row"
                                        : "Welcome back"}
                                </h2>

                                <p>
                                    {isRegister
                                        ? "Create your free fan account in less than a minute."
                                        : "Sign in to browse showtimes and reserve your seats."}
                                </p>

                            </div>


                            {/* Login / Registration form */}
                            <form onSubmit={handleSubmit}>

                                {/* Registration fields */}
                                {isRegister && (

                                    <>

                                        <div className="form-group">

                                            <label htmlFor="fullName">
                                                Full name
                                            </label>

                                            <input
                                                id="fullName"
                                                type="text"
                                                placeholder="Enter your full name"
                                                value={fullName}
                                                onChange={(event) =>
                                                    setFullName(event.target.value)
                                                }
                                                required
                                            />

                                        </div>


                                        <div className="form-group">

                                            <label htmlFor="phone">
                                                Phone
                                            </label>

                                            <input
                                                id="phone"
                                                type="tel"
                                                placeholder="Enter your phone number"
                                                value={phone}
                                                onChange={(event) =>
                                                    setPhone(event.target.value)
                                                }
                                                required
                                            />

                                        </div>

                                    </>

                                )}


                                {/* Email field */}
                                <div className="form-group">

                                    <label htmlFor="email">
                                        Email address
                                    </label>

                                    <input
                                        id="email"
                                        type="email"
                                        placeholder="Enter your email"
                                        value={email}
                                        onChange={(event) => {

                                            const value = event.target.value;

                                            setEmail(value);

                                            const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

                                            if (value && !emailPattern.test(value)) {
                                                setEmailError("Please enter a valid email address.");
                                            } else {
                                                setEmailError("");
                                            }

                                        }}
                                        required
                                    />

                                    {emailError && (
                                        <p className="form-error">
                                            {emailError}
                                        </p>
                                    )}

                                </div>


                                {/* Password field */}
                                <div className="form-group">

                                    <label htmlFor="password">
                                        Password
                                    </label>

                                    <div className="password-input-wrapper">

                                        <input
                                            id="password"
                                            type={showPassword ? "text" : "password"}
                                            placeholder="Enter your password"
                                            value={password}
                                            onChange={(event) =>
                                                setPassword(event.target.value)
                                            }
                                            required
                                        />

                                        <button
                                            type="button"
                                            className="password-toggle"
                                            onClick={() =>
                                                setShowPassword(!showPassword)
                                            }
                                            aria-label={
                                                showPassword
                                                    ? "Hide password"
                                                    : "Show password"
                                            }
                                        >

                                            {showPassword ? (

                                                // Eye with a slash (password visible)
                                                <svg viewBox="0 0 24 24" fill="none"
                                                     stroke="currentColor" strokeWidth="1.8"
                                                     strokeLinecap="round" strokeLinejoin="round">

                                                    <path d="M3 3l18 18" />
                                                    <path d="M10.6 10.6a2 2 0 0 0 2.8 2.8" />
                                                    <path d="M9.9 5.2A11 11 0 0 1 12 5c5 0 9 7 9 7a15 15 0 0 1-4 4.5" />
                                                    <path d="M6.2 6.2C4.1 7.6 3 12 3 12s4 7 9 7c1.2 0 2.3-.3 3.3-.8" />

                                                </svg>

                                            ) : (

                                                // Normal eye (password hidden)
                                                <svg viewBox="0 0 24 24" fill="none"
                                                     stroke="currentColor" strokeWidth="1.8"
                                                     strokeLinecap="round" strokeLinejoin="round">

                                                    <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12z" />
                                                    <circle cx="12" cy="12" r="3" />

                                                </svg>

                                            )}

                                        </button>

                                    </div>

                                    {/* Password requirements - registration only */}
                                    {isRegister && (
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
                                    )}

                                </div>


                                {/* Forgot password link - login only */}
                                {!isRegister && (

                                    <div className="forgot-password">

                                        <button
                                            type="button"
                                            onClick={() => handleViewChange("forgot")}
                                        >
                                            Forgot Password?
                                        </button>

                                    </div>

                                )}


                                {/* Error and success messages */}
                                {error && (
                                    <p className="form-error">{error}</p>
                                )}

                                {success && (
                                    <p className="form-success">{success}</p>
                                )}


                                {/* Submit button */}
                                <button
                                    type="submit"
                                    className="submit-button"
                                    disabled={loading || (isRegister && !isPasswordValid)}
                                >

                                    {loading
                                        ? "Please wait..."
                                        : isRegister
                                            ? "Create account →"
                                            : "Sign in →"}

                                </button>

                            </form>


                            {/* Switch between login and registration */}
                            <div className="auth-switch">

                                {isRegister ? (

                                    <>
                                        <span>Already have an account?</span>

                                        <button
                                            type="button"
                                            onClick={() => handleViewChange("login")}
                                        >
                                            Sign In
                                        </button>
                                    </>

                                ) : (

                                    <>
                                        <span>Don't have an account?</span>

                                        <button
                                            type="button"
                                            onClick={() => handleViewChange("register")}
                                        >
                                            Sign Up
                                        </button>
                                    </>

                                )}

                            </div>

                        </>

                    )}

                </section>

            </main>

        </div>

    );
}

export default AuthPage;