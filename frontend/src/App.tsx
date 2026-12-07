
import Dashboard from "./Dashboard";
import { useState } from "react";
import "./App.css";

const API_URL = (
    import.meta.env.VITE_API_URL || "http://localhost:8080"
).replace(/\/$/, "");

const features = [
    {
        number: "01",
        icon: "☼",
        title: "Birth Chart",
        description:
            "Explore your Vedic birth chart, planetary placements, and cosmic blueprint.",
    },
    {
        number: "02",
        icon: "☾",
        title: "Planetary Insights",
        description:
            "Understand the influence of planetary positions and celestial transits.",
    },
    {
        number: "03",
        icon: "✧",
        title: "Compatibility",
        description:
            "Discover traditional Vedic compatibility insights for meaningful connections.",
    },
];

function LandingPage() {
    const [loginStarted, setLoginStarted] = useState(false);

    function signInWithGoogle() {
        setLoginStarted(true);
        window.location.href = `${API_URL}/oauth2/authorization/google`;
    }

    return (
        <main>
            <nav className="navbar">
                <a className="brand" href="#home" aria-label="AstroGuide home">
                    <span className="brand-symbol">✳</span>
                    <span>
                        Astro<span className="brand-highlight">Guide</span>
                    </span>
                </a>

                <div className="nav-links">
                    <a href="#features">Discover</a>
                    <a href="#about">Our philosophy</a>
                </div>

                <button
                    className="nav-signin"
                    onClick={signInWithGoogle}
                    disabled={loginStarted}
                >
                    {loginStarted ? "Connecting..." : "Get started"} <span>↗</span>
                </button>
            </nav>

            <section className="hero" id="home">
                <div className="hero-stars" aria-hidden="true">
                    <span className="star star-one">✦</span>
                    <span className="star star-two">✧</span>
                    <span className="star star-three">·</span>
                    <span className="star star-four">✦</span>
                    <span className="star star-five">✧</span>
                </div>

                <div className="hero-content">
                    <div className="eyebrow">
                        <span className="eyebrow-line" />
                        THE WISDOM OF THE COSMOS
                        <span className="eyebrow-line" />
                    </div>

                    <h1>
                        Written in the
                        <br />
                        <span>stars.</span> Understood
                        <br />
                        within.
                    </h1>

                    <p className="hero-description">
                        Discover the ancient wisdom of Vedic astrology through a more
                        personal, thoughtful, and beautifully connected experience.
                    </p>

                    <div className="hero-actions">
                        <button
                            className="primary-button"
                            onClick={signInWithGoogle}
                            disabled={loginStarted}
                        >
                            <svg viewBox="0 0 48 48" aria-hidden="true">
                                <path
                                    fill="#4285F4"
                                    d="M43.6 24.5c0-1.4-.1-2.7-.4-4H24v7.6h11a9.5 9.5 0 0 1-4.1 6.2v5h6.6c3.9-3.6 6.1-8.8 6.1-14.8Z"
                                />
                                <path
                                    fill="#34A853"
                                    d="M24 44c5.5 0 10.1-1.8 13.5-4.8l-6.6-5c-1.8 1.2-4.1 2-6.9 2-5.3 0-9.8-3.6-11.4-8.4H5.8v5.2A20 20 0 0 0 24 44Z"
                                />
                                <path
                                    fill="#FBBC05"
                                    d="M12.6 27.8a12 12 0 0 1 0-7.6V15H5.8a20 20 0 0 0 0 18l6.8-5.2Z"
                                />
                                <path
                                    fill="#EA4335"
                                    d="M24 12c3 0 5.7 1 7.8 3.1l5.8-5.8A19.5 19.5 0 0 0 24 4 20 20 0 0 0 5.8 15l6.8 5.2C14.2 15.6 18.7 12 24 12Z"
                                />
                            </svg>

                            {loginStarted
                                ? "Connecting to Google..."
                                : "Continue with Google"}

                            <span className="button-arrow">↗</span>
                        </button>

                        <span className="secure-note">
                            <span>✧</span> Your journey begins with you
                        </span>
                    </div>

                    <div className="hero-trust">
                        <div className="trust-icon">☉</div>
                        <div>
                            <strong>Ancient knowledge.</strong>
                            <span>A modern perspective.</span>
                        </div>
                    </div>
                </div>

                <div className="cosmic-art" aria-label="Celestial zodiac illustration">
                    <div className="orbit orbit-outer" />
                    <div className="orbit orbit-middle" />
                    <div className="orbit orbit-inner" />
                    <div className="orbit-dot dot-one" />
                    <div className="orbit-dot dot-two" />
                    <div className="orbit-dot dot-three" />
                    <div className="zodiac zodiac-top">♈</div>
                    <div className="zodiac zodiac-right">♋</div>
                    <div className="zodiac zodiac-bottom">♑</div>
                    <div className="zodiac zodiac-left">♎</div>

                    <div className="cosmic-core">
                        <div className="core-glow" />
                        <span className="core-symbol">ॐ</span>
                        <span className="core-caption">COSMIC ALIGNMENT</span>
                    </div>

                    <span className="art-star art-star-a">✦</span>
                    <span className="art-star art-star-b">✧</span>
                    <span className="art-star art-star-c">✦</span>
                    <span className="art-star art-star-d">·</span>
                    <span className="art-star art-star-e">✧</span>
                    <span className="art-star art-star-f">·</span>
                </div>

                <div className="hero-bottom">
                    <span>ANCIENT WISDOM, REIMAGINED</span>
                    <span className="scroll-cue">
                        SCROLL TO EXPLORE <span>↓</span>
                    </span>
                    <span>MADE FOR YOUR JOURNEY</span>
                </div>
            </section>

            <section className="intro-section" id="about">
                <div className="section-kicker">
                    YOUR STORY, WRITTEN IN THE STARS
                </div>

                <h2>
                    The universe is vast.
                    <br />
                    <span>Your journey is personal.</span>
                </h2>

                <p>
                    Vedic astrology offers a timeless lens through which to reflect on
                    life's patterns, possibilities, and moments of change. AstroGuide
                    brings that tradition into a thoughtful digital experience.
                </p>
            </section>

            <section className="features-section" id="features">
                <div className="features-heading">
                    <div>
                        <div className="section-kicker">EXPLORE YOUR COSMOS</div>
                        <h2>
                            Begin with the <span>stars.</span>
                        </h2>
                    </div>

                    <p>
                        Tools to help you explore your celestial map, one discovery at a
                        time.
                    </p>
                </div>

                <div className="feature-grid">
                    {features.map((feature) => (
                        <article className="feature-card" key={feature.number}>
                            <div className="feature-card-top">
                                <span className="feature-icon">{feature.icon}</span>
                                <span className="feature-number">{feature.number}</span>
                            </div>

                            <h3>{feature.title}</h3>
                            <p>{feature.description}</p>
                            <span className="feature-coming">
                                A NEW DISCOVERY AWAITS
                            </span>
                        </article>
                    ))}
                </div>
            </section>

            <section className="closing-section">
                <span className="closing-symbol">✧</span>
                <div className="section-kicker">
                    YOUR COSMIC STORY STARTS HERE
                </div>

                <h2>
                    Look inward. <span>Look upward.</span>
                </h2>

                <p>A universe of discovery, one birth chart at a time.</p>

                <button
                    className="primary-button"
                    onClick={signInWithGoogle}
                    disabled={loginStarted}
                >
                    {loginStarted ? "Connecting..." : "Begin your journey"}
                    <span className="button-arrow">↗</span>
                </button>
            </section>

            <footer className="footer">
                <a className="brand" href="#home">
                    <span className="brand-symbol">✳</span>
                    <span>
                        Astro<span className="brand-highlight">Guide</span>
                    </span>
                </a>

                <span>Rooted in tradition. Designed for today.</span>
                <span>© {new Date().getFullYear()} AstroGuide</span>
            </footer>
        </main>
    );
}

function App() {
    const isDashboard = window.location.pathname.startsWith("/dashboard");

    return isDashboard ? <Dashboard /> : <LandingPage />;
}

export default App;
