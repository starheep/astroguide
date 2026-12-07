export interface PlanetPosition {
    planetName: string;
    longitude: number;
    zodiacSign: string;
    houseNumber: number;
}

export interface BirthChart {
    birthProfileId: number;
    ascendantSign: string | null;
    planetaryPositions: PlanetPosition[];
    nakshatra?: string | null;
    nakshatraPada?: number | null;
    nakshatraLord?: string | null;
}


const ZODIAC_SIGNS = [
    "Aries", "Taurus", "Gemini", "Cancer",
    "Leo", "Virgo", "Libra", "Scorpio",
    "Sagittarius", "Capricorn", "Aquarius", "Pisces",
];

const ZODIAC_SHORT_NAMES: Record<string, string> = {
    Aries: "Ari",
    Taurus: "Tau",
    Gemini: "Gem",
    Cancer: "Can",
    Leo: "Leo",
    Virgo: "Vir",
    Libra: "Lib",
    Scorpio: "Sco",
    Sagittarius: "Sag",
    Capricorn: "Cap",
    Aquarius: "Aqu",
    Pisces: "Pis",
};

const PLANET_SHORT_NAMES: Record<string, string> = {
    Sun: "Su",
    Moon: "Mo",
    Mars: "Ma",
    Mercury: "Me",
    Jupiter: "Ju",
    Venus: "Ve",
    Saturn: "Sa",
    Rahu: "Ra",
    Ketu: "Ke",
};


const HOUSE_POSITIONS = [
    { x: 200, y: 65 },
    { x: 112, y: 112 },
    { x: 65, y: 158 },
    { x: 65, y: 200 },
    { x: 65, y: 242 },
    { x: 112, y: 288 },
    { x: 200, y: 335 },
    { x: 288, y: 288 },
    { x: 335, y: 242 },
    { x: 335, y: 200 },
    { x: 335, y: 158 },
    { x: 288, y: 112 },
];

export function NorthIndianKundli({ chart }: { chart: BirthChart }) {
    const ascendantIndex = ZODIAC_SIGNS.indexOf(chart.ascendantSign || "");

    return (
        <div className="north-indian-kundli">
            <div className="kundli-chart-heading">
                <span>✧</span>
                <div>
                    <strong>JANMA KUNDLI</strong>
                    <small>NORTH INDIAN CHART</small>
                </div>
                <span>✧</span>
            </div>

            <svg
                className="kundli-svg"
                viewBox="0 0 400 400"
                role="img"
                aria-label="Visual overview of the birth chart"
            >
                <rect x="2" y="2" width="396" height="396" className="kundli-border" />
                <path d="M200 2 L398 200 L200 398 L2 200 Z" className="kundli-lines" />
                <path d="M2 2 L398 398 M398 2 L2 398" className="kundli-lines" />

                {HOUSE_POSITIONS.map((position, index) => {
                    const houseNumber = index + 1;
                    const planets = chart.planetaryPositions.filter(
                        (planet) => planet.houseNumber === houseNumber
                    );

                    const zodiacSign =
                        ascendantIndex >= 0
                            ? ZODIAC_SIGNS[(ascendantIndex + index) % 12]
                            : null;

                    return (
                        <g key={houseNumber}>
                            <text
                                x={position.x}
                                y={position.y - 25}
                                className="kundli-house-number"
                                textAnchor="middle"
                            >
                                {houseNumber}
                            </text>

                            {zodiacSign && (
                                <text
                                    x={position.x}
                                    y={position.y - 9}
                                    className="kundli-sign-name"
                                    textAnchor="middle"
                                >
                                    {ZODIAC_SHORT_NAMES[zodiacSign]}
                                </text>
                            )}

                            {houseNumber === 1 && (
                                <text
                                    x={position.x}
                                    y={position.y + 8}
                                    className="kundli-lagna"
                                    textAnchor="middle"
                                >
                                    ASC
                                </text>
                            )}

                            {planets.map((planet, planetIndex) => (
                                <text
                                    key={planet.planetName}
                                    x={position.x}
                                    y={position.y + 23 + planetIndex * 13}
                                    className="kundli-planet"
                                    textAnchor="middle"
                                >
                                    {PLANET_SHORT_NAMES[planet.planetName] ||
                                        planet.planetName.slice(0, 3)}
                                </text>
                            ))}
                        </g>
                    );
                })}

                <rect
                    x="153"
                    y="183"
                    width="94"
                    height="34"
                    rx="7"
                    className="kundli-center-background"
                />
                <text x="200" y="197" textAnchor="middle" className="kundli-center-title">
                    ASTROGUIDE
                </text>
                <text x="200" y="209" textAnchor="middle" className="kundli-center-subtitle">
                    VEDIC CHART
                </text>
            </svg>

            <div className="kundli-planet-legend">
                {Object.entries(PLANET_SHORT_NAMES).map(([name, short]) => (
                    <span key={name}>
                        <strong>{short}</strong> {name}
                    </span>
                ))}
            </div>

            <p className="kundli-chart-disclaimer">
                Traditional chart-style visualisation. Explore the planetary
                placements below for individual details.
            </p>

            {ascendantIndex < 0 && (
                <p className="kundli-note">
                    Ascendant is unavailable. Zodiac sign labels cannot be determined.
                </p>
            )}
        </div>
    );
}
