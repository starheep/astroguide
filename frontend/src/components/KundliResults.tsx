
import { NorthIndianKundli, type BirthChart } from "./NorthIndianKundli";

interface KundliResultsProps {
    birthChart: BirthChart | null;
    selectedProfileName: string;
    chartLoading: boolean;
    chartError: string;
}



const PLANET_COLORS: Record<string, string> = {
    Sun: "#f5a623",
    Moon: "#c7d9f5",
    Mars: "#e45c4b",
    Mercury: "#64c9a0",
    Jupiter: "#c18af5",
    Venus: "#ec8fbd",
    Saturn: "#c49b80",
    Rahu: "#9d83e8",
    Ketu: "#d49b9b",
};

function PlanetArtwork({ name }: { name: string }) {
    const slug = name.toLowerCase().replace(/[^a-z0-9]/g, "");
    const gradientId = `planet-${slug}`;
    const color = PLANET_COLORS[name] || "#d9b879";

    return (
        <svg
            className={`planet-artwork planet-artwork-${slug}`}
            viewBox="0 0 72 72"
            role="img"
            aria-label={`${name} illustration`}
        >
            <defs>
                <radialGradient id={`${gradientId}-surface`} cx="32%" cy="27%">
                    <stop offset="0%" stopColor="#fff4cf" stopOpacity="0.95" />
                    <stop offset="35%" stopColor={color} />
                    <stop offset="100%" stopColor="#171526" />
                </radialGradient>

                <radialGradient id={`${gradientId}-glow`}>
                    <stop offset="0%" stopColor={color} stopOpacity="0.35" />
                    <stop offset="100%" stopColor={color} stopOpacity="0" />
                </radialGradient>
            </defs>

            <circle cx="36" cy="36" r="34" fill={`url(#${gradientId}-glow)`} />

            {name === "Saturn" && (
                <ellipse
                    cx="36"
                    cy="36"
                    rx="32"
                    ry="11"
                    transform="rotate(-24 36 36)"
                    fill="none"
                    stroke="#d8b18a"
                    strokeWidth="5"
                    opacity="0.85"
                />
            )}

            {name === "Sun" && (
                <g stroke="#f6c45f" strokeWidth="2" opacity="0.9">
                    {Array.from({ length: 12 }, (_, i) => (
                        <line
                            key={i}
                            x1="36"
                            y1="4"
                            x2="36"
                            y2="11"
                            transform={`rotate(${i * 30} 36 36)`}
                        />
                    ))}
                </g>
            )}

            <circle
                cx="36"
                cy="36"
                r={name === "Sun" ? 21 : 23}
                fill={`url(#${gradientId}-surface)`}
                stroke={color}
                strokeOpacity="0.65"
                strokeWidth="1"
            />

            {name === "Moon" && (
                <g fill="#65728b" opacity="0.45">
                    <circle cx="25" cy="26" r="4" />
                    <circle cx="43" cy="43" r="6" />
                    <circle cx="29" cy="47" r="2.5" />
                    <circle cx="44" cy="24" r="2" />
                </g>
            )}

            {name === "Jupiter" && (
                <g fill="none" stroke="#fff0d1" strokeWidth="4" opacity="0.55">
                    <path d="M15 28 Q36 21 57 30" />
                    <path d="M14 38 Q36 31 58 40" />
                    <path d="M20 48 Q36 43 52 49" />
                </g>
            )}

            {name === "Mars" && (
                <g fill="#782d2c" opacity="0.55">
                    <circle cx="25" cy="29" r="5" />
                    <circle cx="44" cy="43" r="4" />
                    <circle cx="43" cy="25" r="2" />
                </g>
            )}

            {(name === "Rahu" || name === "Ketu") && (
                <g
                    fill="none"
                    stroke="#e4c5d8"
                    strokeWidth="2"
                    opacity="0.8"
                >
                    <path d="M17 38 Q36 5 55 38" />
                    <path d="M17 43 Q36 68 55 43" />
                </g>
            )}

            {name === "Saturn" && (
                <ellipse
                    cx="36"
                    cy="36"
                    rx="32"
                    ry="11"
                    transform="rotate(-24 36 36)"
                    fill="none"
                    stroke="#f1d0a3"
                    strokeWidth="2"
                />
            )}

            {name === "Mercury" && (
                <g fill="#d7ffe9" opacity="0.4">
                    <circle cx="25" cy="30" r="3" />
                    <circle cx="43" cy="40" r="5" />
                    <circle cx="36" cy="22" r="2" />
                </g>
            )}

            {name === "Venus" && (
                <path
                    d="M20 42 Q36 18 52 34"
                    fill="none"
                    stroke="#ffe0ef"
                    strokeWidth="4"
                    opacity="0.55"
                />
            )}

            {name === "Saturn" && (
                <circle cx="36" cy="36" r="23" fill={`url(#${gradientId}-surface)`} />
            )}
        </svg>
    );
}

function getHouseOrdinal(house: number): string {
    const remainder = house % 100;

    if (remainder >= 11 && remainder <= 13) {
        return `${house}th`;
    }

    switch (house % 10) {
        case 1:
            return `${house}st`;
        case 2:
            return `${house}nd`;
        case 3:
            return `${house}rd`;
        default:
            return `${house}th`;
    }
}

function getDegreeInSign(longitude: number): string {
    const degree = ((longitude % 30) + 30) % 30;
    const totalMinutes = Math.round(degree * 60);
    const degrees = Math.floor(totalMinutes / 60);
    const minutes = totalMinutes % 60;

    return `${degrees}° ${String(minutes).padStart(2, "0")}′`;
}

function getPlanetDescription(name: string): string {
    const descriptions: Record<string, string> = {
        Sun: "Identity and confidence",
        Moon: "Emotions and inner nature",
        Mars: "Energy and determination",
        Mercury: "Communication and thinking",
        Jupiter: "Wisdom and expansion",
        Venus: "Love and relationships",
        Saturn: "Discipline and responsibility",
        Rahu: "Ambition and worldly desires",
        Ketu: "Detachment and introspection",
    };

    return descriptions[name] || "Planetary influence";
}

export default function KundliResults({
                                          birthChart,
                                          selectedProfileName,
                                          chartLoading,
                                          chartError,
                                      }: KundliResultsProps) {
    return (
        <section className="dashboard-panel kundli-panel" id="kundli">
            <div className="panel-heading">
                <div>
                    <span className="panel-kicker">
                        YOUR CELESTIAL BLUEPRINT
                    </span>
                    <h2>My Kundli</h2>
                    <p>
                        {birthChart
                            ? `Calculated for ${selectedProfileName}`
                            : "Your detailed birth chart, available whenever you want to explore it."}
                    </p>
                </div>
            </div>

            {chartLoading ? (
                <div className="kundli-note">
                    <span>✧</span>
                    <p>Calculating your birth chart. Please wait...</p>
                </div>
            ) : chartError ? (
                <div className="form-message" data-type="error" role="alert">
                    {chartError}
                </div>
            ) : birthChart ? (
                <>
                    <div className="kundli-highlight">
                        <span className="kundli-highlight-symbol">☉</span>
                        <div>
                            <span>YOUR ASCENDANT</span>
                            <strong>{birthChart.ascendantSign || "Unavailable"}</strong>
                        </div>
                    </div>

                    {birthChart.nakshatra && (
                        <div className="nakshatra-card">
                            <span className="nakshatra-symbol">☾</span>
                            <div>
                                <span>YOUR MOON NAKSHATRA</span>
                                <strong>{birthChart.nakshatra}</strong>
                                <small>
                                    {birthChart.nakshatraPada
                                        ? `Pada ${birthChart.nakshatraPada}`
                                        : ""}
                                    {birthChart.nakshatraLord
                                        ? ` · Ruled by ${birthChart.nakshatraLord}`
                                        : ""}
                                </small>
                            </div>
                        </div>
                    )}

                    <NorthIndianKundli chart={birthChart} />

                    <details className="planetary-details">
                        <summary>
                            <span>
                                Explore planetary positions
                                <small>Signs, houses and degrees</small>
                            </span>
                            <span className="details-chevron">⌄</span>
                        </summary>

                        <div className="planetary-card-list">
                            {birthChart.planetaryPositions.map((planet) => (
                                <article
                                    className="planet-position-card"
                                    key={planet.planetName}
                                >
                                    <div className="planet-artwork-wrapper">
                                        <PlanetArtwork name={planet.planetName} />
                                    </div>

                                    <div className="planet-position-main">
                                        <strong>{planet.planetName}</strong>
                                        <span>
                                            {getPlanetDescription(planet.planetName)}
                                        </span>
                                    </div>

                                    <div className="planet-position-info">
                                        <strong>{planet.zodiacSign}</strong>
                                        <span>
                                            {getDegreeInSign(planet.longitude)}
                                        </span>
                                    </div>

                                    <div className="planet-position-house">
                                        <strong>
                                            {planet.houseNumber > 0
                                                ? getHouseOrdinal(planet.houseNumber)
                                                : "—"}
                                        </strong>
                                        <span>House</span>
                                    </div>
                                </article>
                            ))}
                        </div>

                        {birthChart.planetaryPositions.length === 0 && (
                            <p>No planetary positions were returned.</p>
                        )}

                        <p className="form-footnote">
                            Degrees shown here are measured within each zodiac
                            sign, not from the beginning of the full zodiac.
                        </p>
                    </details>
                </>
            ) : (
                <div className="prediction-empty">
                    <div className="prediction-empty-icon">✧</div>
                    <h3>Your Kundli is waiting</h3>
                    <p>
                        Generate a birth chart from one of your saved profiles
                        to explore your ascendant, Nakshatra and planetary placements.
                    </p>
                    <a href="#saved-profiles" className="text-action">
                        View saved profiles ↗
                    </a>
                </div>
            )}
        </section>
    );
}
