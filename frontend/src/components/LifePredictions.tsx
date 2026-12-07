
export interface Interpretation {
    category: string;
    title: string;
    description: string;
    planetName: string | null;
    zodiacSign: string | null;
    houseNumber: number | null;
}

export interface PredictionSection {
    category: string;
    title: string;
    summary: string;
    supportingInterpretations: Interpretation[];
}

export interface LifePrediction {
    birthProfileId: number;
    overallSummary: string;
    sections: PredictionSection[];
}

interface LifePredictionsProps {
    lifePrediction: LifePrediction | null;
    loading: boolean;
    error: string;
    selectedProfileName: string;
    getCategoryIcon: (category: string) => string;
}

export default function LifePredictions({
                                            lifePrediction,
                                            loading,
                                            error,
                                            selectedProfileName,
                                            getCategoryIcon,
                                        }: LifePredictionsProps) {
    return (
        <section className="dashboard-panel" id="life-predictions">
            <div className="panel-heading">
                <div>
                    <span className="panel-kicker">YOUR COMPLETE LIFE READING</span>
                    <h2>Life Predictions</h2>
                    <p>
                        Explore traditional Vedic interpretations across
                        the important areas of your life.
                    </p>
                </div>
                <span className="panel-heading-icon">✧</span>
            </div>

            {loading ? (
                <div className="kundli-note">
                    <span>✧</span>
                    <p>Preparing your complete life reading...</p>
                </div>
            ) : error ? (
                <div className="form-message" data-type="error" role="alert">
                    {error}
                </div>
            ) : lifePrediction ? (
                <>
                    <div className="reading-profile">
                        <span>LIFE READING FOR</span>
                        <strong>{selectedProfileName}</strong>
                    </div>

                    <p className="prediction-description">
                        {lifePrediction.overallSummary}
                    </p>

                    <div className="interpretation-list">
                        {lifePrediction.sections.map((section) => (
                            <article
                                className="interpretation-card"
                                key={section.category}
                            >
                                <div className="prediction-card-heading">
                                    <span className="prediction-icon">
                                        {getCategoryIcon(section.category)}
                                    </span>
                                    <div>
                                        <span className="panel-kicker">
                                            {section.category}
                                        </span>
                                        <h3>{section.title}</h3>
                                    </div>
                                </div>

                                <p className="prediction-description">
                                    {section.summary}
                                </p>

                                {section.supportingInterpretations.length > 0 && (
                                    <details className="prediction-details">
                                        <summary>
                                            <span>View supporting interpretations</span>
                                            <span className="details-chevron">⌄</span>
                                        </summary>

                                        <div className="prediction-influences">
                                            {section.supportingInterpretations.map(
                                                (item, index) => (
                                                    <p key={`${item.title}-${index}`}>
                                                        <strong>{item.title}:</strong>{" "}
                                                        {item.description}
                                                    </p>
                                                )
                                            )}
                                        </div>
                                    </details>
                                )}
                            </article>
                        ))}
                    </div>

                    <p className="form-footnote">
                        These readings reflect traditional Vedic astrology
                        interpretations. They are not guaranteed outcomes
                        or scientifically established predictions.
                    </p>
                </>
            ) : (
                <div className="prediction-empty">
                    <div className="prediction-empty-icon">✧</div>
                    <h3>Your complete life reading awaits</h3>
                    <p>
                        Select a saved birth profile and generate your
                        complete life reading to explore your personalized
                        interpretations and life areas.
                    </p>
                    <a href="#saved-profiles" className="text-action">
                        Choose a birth profile ↗
                    </a>
                </div>
            )}
        </section>
    );
}
