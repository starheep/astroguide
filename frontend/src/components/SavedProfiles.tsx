export interface BirthProfile {
    id: number;
    profileName: string;
    birthDate: string;
    birthTime: string | null;
    birthTimeKnown: boolean;
    birthplaceCity: string;
    birthplaceCountry: string;
    latitude: number | null;
    longitude: number | null;
    timeZoneId: string;
    createdAt: string;
    updatedAt: string;
}

interface SavedProfilesProps {
    profiles: BirthProfile[];
    profilesLoading: boolean;
    saving: boolean;
    anyGenerationLoading: boolean;
    chartLoading: boolean;
    activeProfileId: number | null;
    interpretationLoading: boolean;
    lifePredictionLoading: boolean;
    onEdit: (profile: BirthProfile) => void;
    onGenerateKundli: (profile: BirthProfile) => void;
    onGenerateLifeReading: (profile: BirthProfile) => void;
    onDelete: (profileId: number) => void;
}

export default function SavedProfiles({
                                          profiles,
                                          profilesLoading,
                                          saving,
                                          anyGenerationLoading,
                                          chartLoading,
                                          activeProfileId,
                                          interpretationLoading,
                                          lifePredictionLoading,
                                          onEdit,
                                          onGenerateKundli,
                                          onGenerateLifeReading,
                                          onDelete,
                                      }: SavedProfilesProps) {
    return (
        <section className="dashboard-panel saved-profiles-panel" id="saved-profiles">
            <div className="panel-heading">
                <div>
                    <span className="panel-kicker">YOUR SAVED DETAILS</span>
                    <h2>Birth profiles</h2>
                    <p>
                        Choose a profile to generate its Kundli or complete
                        life reading, or edit your saved details.
                    </p>
                </div>
            </div>

            {profilesLoading ? (
                <p>Loading your profiles...</p>
            ) : profiles.length === 0 ? (
                <p>No birth profiles saved yet.</p>
            ) : (
                <div className="saved-profiles-list">
                    {profiles.map((profile) => (
                        <article className="saved-profile" key={profile.id}>
                            <div>
                                <strong>{profile.profileName}</strong>
                                <p>
                                    {profile.birthplaceCity},{" "}
                                    {profile.birthplaceCountry}
                                </p>
                                <p>
                                    {profile.birthDate}
                                    {" · "}
                                    {profile.birthTimeKnown
                                        ? profile.birthTime
                                        : "Birth time unknown"}
                                </p>
                                <p>{profile.timeZoneId}</p>
                            </div>

                            <div className="saved-profile-actions">
                                <button
                                    type="button"
                                    onClick={() => onEdit(profile)}
                                    disabled={saving || anyGenerationLoading}
                                >
                                    Edit
                                </button>

                                <button
                                    type="button"
                                    onClick={() => onGenerateKundli(profile)}
                                    disabled={anyGenerationLoading || saving}
                                >
                                    {chartLoading && activeProfileId === profile.id
                                        ? "Generating..."
                                        : "Generate Kundli"}
                                </button>

                                <button
                                    type="button"
                                    onClick={() => onGenerateLifeReading(profile)}
                                    disabled={anyGenerationLoading || saving}
                                >
                                    {interpretationLoading &&
                                    lifePredictionLoading &&
                                    activeProfileId === profile.id
                                        ? "Generating reading..."
                                        : "Generate Complete Life Reading"}
                                </button>

                                <button
                                    type="button"
                                    onClick={() => onDelete(profile.id)}
                                    disabled={saving || anyGenerationLoading}
                                >
                                    Delete
                                </button>
                            </div>
                        </article>
                    ))}
                </div>
            )}
        </section>
    );
}
