import type { FormEvent, FocusEvent } from "react";

interface BirthProfileFormProps {
    editingProfileId: number | null;
    birthName: string;
    onBirthNameChange: (value: string) => void;
    birthDate: string;
    today: string;
    onBirthDateChange: (value: string) => void;
    birthTime: string;
    onBirthTimeChange: (value: string) => void;
    birthTimeKnown: boolean;
    onBirthTimeKnownChange: (value: boolean) => void;
    birthplaceCity: string;
    onBirthplaceCityChange: (value: string) => void;
    birthplaceCountry: string;
    onBirthplaceCountryChange: (value: string) => void;
    latitude: string;
    onLatitudeChange: (value: string) => void;
    longitude: string;
    onLongitudeChange: (value: string) => void;
    timeZoneId: string;
    timeZoneSearch: string;
    onTimeZoneSearchChange: (value: string) => void;
    showTimeZoneOptions: boolean;
    onShowTimeZoneOptionsChange: (value: boolean) => void;
    filteredTimeZones: string[];
    getTimeZoneLabel: (timeZone: string) => string;
    onSelectTimeZone: (timeZone: string) => void;
    saving: boolean;
    onSubmit: (event: FormEvent<HTMLFormElement>) => void;
    onCancelEditing: () => void;
    message: string;
    messageType: "success" | "error" | "info";
}

export default function BirthProfileForm({
                                             editingProfileId, birthName, onBirthNameChange, birthDate, today,
                                             onBirthDateChange, birthTime, onBirthTimeChange, birthTimeKnown,
                                             onBirthTimeKnownChange, birthplaceCity, onBirthplaceCityChange,
                                             birthplaceCountry, onBirthplaceCountryChange, latitude, onLatitudeChange,
                                             longitude, onLongitudeChange, timeZoneId, timeZoneSearch,
                                             onTimeZoneSearchChange, showTimeZoneOptions,
                                             onShowTimeZoneOptionsChange, filteredTimeZones, getTimeZoneLabel,
                                             onSelectTimeZone, saving, onSubmit, onCancelEditing, message, messageType,
                                         }: BirthProfileFormProps) {
    const handleTimeZoneBlur = (event: FocusEvent<HTMLDivElement>) => {
        const nextTarget = event.relatedTarget as Node | null;
        if (!nextTarget || !event.currentTarget.contains(nextTarget)) {
            onShowTimeZoneOptionsChange(false);
        }
    };

    return (
        <section className="dashboard-panel birth-panel" id="birth-profile">
            <div className="panel-heading">
                <div>
                    <span className="panel-kicker">YOUR FOUNDATIONS</span>
                    <h2>
                        {editingProfileId
                            ? "Edit birth profile"
                            : "Create a birth profile"}
                    </h2>
                    <p>
                        {editingProfileId
                            ? "Update the saved birth details below."
                            : "Enter the details as accurately as possible."}
                    </p>
                </div>
                <span className="panel-heading-icon">✧</span>
            </div>

            <form className="birth-form" onSubmit={onSubmit}>
                <label>
                    Profile name
                    <input
                        type="text"
                        placeholder="e.g. My Birth Chart"
                        value={birthName}
                        onChange={(event) => onBirthNameChange(event.target.value)}
                        maxLength={100}
                        required
                    />
                </label>

                <div className="form-row">
                    <label className="date-field">
                                        <span className="date-field-label">
                                            <span>✧</span> Date of birth
                                        </span>
                        <input
                            type="date"
                            max={today}
                            value={birthDate}
                            onChange={(event) => onBirthDateChange(event.target.value)}
                            required
                        />
                    </label>

                    <label>
                        Time of birth
                        <input
                            type="time"
                            value={birthTime}
                            onChange={(event) => onBirthTimeChange(event.target.value)}
                            disabled={!birthTimeKnown}
                            required={birthTimeKnown}
                        />
                    </label>
                </div>

                <label className="birth-time-toggle">
                    <input
                        type="checkbox"
                        checked={!birthTimeKnown}
                        onChange={(event) => {
                            const unknown = event.target.checked;
                            onBirthTimeKnownChange(!unknown);
                            if (unknown) onBirthTimeChange("");
                        }}
                    />
                    I don't know my exact birth time
                </label>

                <label>
                    Birth city
                    <input
                        type="text"
                        placeholder="e.g. Dehradun"
                        value={birthplaceCity}
                        onChange={(event) => onBirthplaceCityChange(event.target.value)}
                        maxLength={150}
                        required
                    />
                </label>

                <label>
                    Birth country
                    <input
                        type="text"
                        placeholder="e.g. India"
                        value={birthplaceCountry}
                        onChange={(event) => onBirthplaceCountryChange(event.target.value)}
                        maxLength={100}
                        required
                    />
                    <span className="field-hint">
                                        We'll suggest a timezone based on this country.
                                        You can change it below.
                                    </span>
                </label>

                <div className="form-row">
                    <label>
                        Latitude <span className="optional-label">Optional</span>
                        <input
                            type="number"
                            step="0.000001"
                            min="-90"
                            max="90"
                            placeholder="e.g. 30.3165"
                            value={latitude}
                            onChange={(event) => onLatitudeChange(event.target.value)}
                        />
                    </label>

                    <label>
                        Longitude <span className="optional-label">Optional</span>
                        <input
                            type="number"
                            step="0.000001"
                            min="-180"
                            max="180"
                            placeholder="e.g. 78.0322"
                            value={longitude}
                            onChange={(event) => onLongitudeChange(event.target.value)}
                        />
                    </label>
                </div>

                <div
                    className="timezone-field"
                    onBlur={handleTimeZoneBlur}
                >
                    <label htmlFor="timezone-search">
                        Birthplace timezone
                    </label>

                    <div className="timezone-combobox">
                        <span className="timezone-icon">◷</span>
                        <input
                            id="timezone-search"
                            type="text"
                            placeholder="Search timezone or city..."
                            value={timeZoneSearch}
                            autoComplete="off"
                            onFocus={() => {
                                onTimeZoneSearchChange("");
                                onShowTimeZoneOptionsChange(true);
                            }}
                            onChange={(event) => {
                                onTimeZoneSearchChange(event.target.value);
                                onSelectTimeZone("");
                                onShowTimeZoneOptionsChange(true);
                            }}
                            role="combobox"
                            aria-expanded={showTimeZoneOptions}
                            aria-controls="timezone-options"
                            aria-autocomplete="list"
                            required={!timeZoneId}
                        />
                        <span className="timezone-chevron">⌄</span>
                    </div>

                    {showTimeZoneOptions && (
                        <div
                            className="timezone-options"
                            id="timezone-options"
                            role="listbox"
                        >
                            {filteredTimeZones.length > 0 ? (
                                filteredTimeZones.map((zone) => (
                                    <button
                                        type="button"
                                        className={`timezone-option ${
                                            timeZoneId === zone ? "selected" : ""
                                        }`}
                                        key={zone}
                                        role="option"
                                        aria-selected={timeZoneId === zone}
                                        onClick={() => {
                                            onSelectTimeZone(zone);
                                            onTimeZoneSearchChange(getTimeZoneLabel(zone));
                                            onShowTimeZoneOptionsChange(false);
                                        }}
                                    >
                                        <span>{getTimeZoneLabel(zone)}</span>
                                        {timeZoneId === zone && <span>✓</span>}
                                    </button>
                                ))
                            ) : (
                                <p className="timezone-empty">
                                    No matching timezone found.
                                    Try a city or region name.
                                </p>
                            )}
                        </div>
                    )}

                    <span className="field-hint">
                                        {timeZoneId
                                            ? `Selected: ${timeZoneId}`
                                            : "Select the timezone where the person was born, not necessarily your current timezone."}
                                    </span>
                </div>

                <button
                    className="generate-button"
                    type="submit"
                    disabled={saving}
                >
                    {saving
                        ? editingProfileId
                            ? "Updating profile..."
                            : "Saving profile..."
                        : editingProfileId
                            ? "Update birth profile"
                            : "Save birth profile"}
                    <span>↗</span>
                </button>

                {editingProfileId !== null && (
                    <button
                        className="text-action"
                        type="button"
                        onClick={onCancelEditing}
                        disabled={saving}
                    >
                        Cancel editing
                    </button>
                )}

                {message && (
                    <p
                        className="form-message"
                        role="status"
                        data-type={messageType}
                    >
                        {message}
                    </p>
                )}

                <p className="form-footnote">
                    <span>✧</span> Your birth details are essential
                    for chart calculations.
                </p>
            </form>
        </section>

    );
}
