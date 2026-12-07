import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import { useEffect, useState, type FormEvent } from "react";
import "./Dashboard.css";
import type { BirthChart } from "./components/NorthIndianKundli";
import BirthProfileForm from "./components/BirthProfileForm";
import SavedProfiles, { type BirthProfile } from "./components/SavedProfiles";
import KundliResults from "./components/KundliResults";
import LifePredictions, {
    type Interpretation,
    type LifePrediction,
} from "./components/LifePredictions";

const API_URL = (
    import.meta.env.VITE_API_URL || "http://localhost:8080"
).replace(/\/$/, "");

interface AuthResponse {
    access_token: string;
    token_type: string;
    expires_in: number;
}

interface ApiError {
    message?: string;
    detail?: string;
}

interface ChatMessage {
    role: "user" | "assistant";
    content: string;
}

interface ConversationSummary {
    id: number;
    title: string;
    createdAt: string;
    updatedAt: string;
}

interface ConversationMessage {
    id: number;
    role: "USER" | "ASSISTANT";
    content: string;
    createdAt: string;
}

interface ConversationDetail extends ConversationSummary {
    messages: ConversationMessage[];
}

interface InterpretationResult {
    birthProfileId: number;
    ascendantSign: string | null;
    moonSign: string | null;
    sunSign: string | null;
    interpretations: Interpretation[];
}

const PLANET_SYMBOLS: Record<string, string> = {
    Sun: "☉",
    Moon: "☾",
    Mars: "♂",
    Mercury: "☿",
    Jupiter: "♃",
    Venus: "♀",
    Saturn: "♄",
    Rahu: "☊",
    Ketu: "☋",
};

function getHouseOrdinal(house: number): string {
    const remainder = house % 100;

    if (remainder >= 11 && remainder <= 13) return `${house}th`;

    switch (house % 10) {
        case 1: return `${house}st`;
        case 2: return `${house}nd`;
        case 3: return `${house}rd`;
        default: return `${house}th`;
    }
}

function getCategoryIcon(category: string): string {
    const value = category.toLowerCase();

    if (value.includes("career") || value.includes("profession")) return "✧";
    if (value.includes("relationship") || value.includes("love")) return "♡";
    if (value.includes("personality")) return "☉";
    if (value.includes("emotion") || value.includes("mind")) return "☾";
    if (value.includes("finance") || value.includes("wealth")) return "◇";
    if (value.includes("education") || value.includes("learning")) return "⌑";
    if (value.includes("health")) return "❋";

    return "✦";
}

const COUNTRY_TIME_ZONES: Record<string, string> = {
    india: "Asia/Kolkata",
    nepal: "Asia/Kathmandu",
    bangladesh: "Asia/Dhaka",
    pakistan: "Asia/Karachi",
    "sri lanka": "Asia/Colombo",
    bhutan: "Asia/Thimphu",
    "united arab emirates": "Asia/Dubai",
    uae: "Asia/Dubai",
    "saudi arabia": "Asia/Riyadh",
    singapore: "Asia/Singapore",
    malaysia: "Asia/Kuala_Lumpur",
    thailand: "Asia/Bangkok",
    indonesia: "Asia/Jakarta",
    japan: "Asia/Tokyo",
    china: "Asia/Shanghai",
    "south korea": "Asia/Seoul",
    "north korea": "Asia/Pyongyang",
    "hong kong": "Asia/Hong_Kong",
    philippines: "Asia/Manila",
    vietnam: "Asia/Ho_Chi_Minh",
    australia: "Australia/Sydney",
    "new zealand": "Pacific/Auckland",
    "united kingdom": "Europe/London",
    uk: "Europe/London",
    england: "Europe/London",
    ireland: "Europe/Dublin",
    france: "Europe/Paris",
    germany: "Europe/Berlin",
    italy: "Europe/Rome",
    spain: "Europe/Madrid",
    portugal: "Europe/Lisbon",
    netherlands: "Europe/Amsterdam",
    switzerland: "Europe/Zurich",
    austria: "Europe/Vienna",
    belgium: "Europe/Brussels",
    sweden: "Europe/Stockholm",
    norway: "Europe/Oslo",
    denmark: "Europe/Copenhagen",
    finland: "Europe/Helsinki",
    poland: "Europe/Warsaw",
    greece: "Europe/Athens",
    turkey: "Europe/Istanbul",
    russia: "Europe/Moscow",
    "south africa": "Africa/Johannesburg",
    nigeria: "Africa/Lagos",
    kenya: "Africa/Nairobi",
    egypt: "Africa/Cairo",
    morocco: "Africa/Casablanca",
    ghana: "Africa/Accra",
    usa: "America/New_York",
    "united states": "America/New_York",
    "united states of america": "America/New_York",
    canada: "America/Toronto",
    mexico: "America/Mexico_City",
    brazil: "America/Sao_Paulo",
    argentina: "America/Argentina/Buenos_Aires",
    chile: "America/Santiago",
    colombia: "America/Bogota",
    peru: "America/Lima",
    jamaica: "America/Jamaica",
    cuba: "America/Havana",
};

const FALLBACK_TIME_ZONES = [
    "UTC", "Asia/Kolkata", "Asia/Dubai", "Asia/Kathmandu",
    "Asia/Dhaka", "Asia/Karachi", "Asia/Singapore", "Asia/Tokyo",
    "Asia/Shanghai", "Asia/Bangkok", "Europe/London", "Europe/Paris",
    "Europe/Berlin", "Europe/Rome", "Europe/Moscow", "Africa/Cairo",
    "Africa/Johannesburg", "America/New_York", "America/Chicago",
    "America/Denver", "America/Los_Angeles", "America/Toronto",
    "America/Vancouver", "America/Sao_Paulo", "Australia/Sydney",
    "Pacific/Auckland",
];

function getAvailableTimeZones(): string[] {
    try {
        const intlWithTimeZones = Intl as unknown as {
            supportedValuesOf: (key: "timeZone") => string[];
        };

        if (typeof intlWithTimeZones.supportedValuesOf === "function") {
            return [
                "UTC",
                ...intlWithTimeZones.supportedValuesOf("timeZone"),
            ].filter((zone, index, all) => all.indexOf(zone) === index);
        }
    } catch {
        // Use fallback list.
    }

    return FALLBACK_TIME_ZONES;
}

const TIME_ZONE_OPTIONS = getAvailableTimeZones();

function getTimeZoneLabel(timeZone: string): string {
    try {
        const readableName = new Intl.DateTimeFormat("en", {
            timeZone,
            timeZoneName: "long",
        })
            .formatToParts(new Date())
            .find((part) => part.type === "timeZoneName")?.value;

        return readableName ? `${readableName} — ${timeZone}` : timeZone;
    } catch {
        return timeZone;
    }
}

function getSuggestedTimeZone(country: string): string {
    return COUNTRY_TIME_ZONES[country.trim().toLowerCase()] || "";
}

function getLocalToday(): string {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

function getCookie(name: string): string | null {
    const cookie = document.cookie
        .split("; ")
        .find((item) => item.startsWith(`${name}=`));

    return cookie
        ? decodeURIComponent(cookie.substring(name.length + 1))
        : null;
}

async function getErrorMessage(response: Response): Promise<string> {
    try {
        const data: ApiError = await response.json();
        return data.message || data.detail || `Request failed (${response.status})`;
    } catch {
        return `Request failed (${response.status})`;
    }
}

export default function Dashboard() {
    const [accessToken, setAccessToken] = useState<string | null>(null);
    const [authLoading, setAuthLoading] = useState(true);

    const [profiles, setProfiles] = useState<BirthProfile[]>([]);
    const [profilesLoading, setProfilesLoading] = useState(false);

    const [birthChart, setBirthChart] = useState<BirthChart | null>(null);
    const [selectedProfileName, setSelectedProfileName] = useState("");
    const [chartLoading, setChartLoading] = useState(false);
    const [chartError, setChartError] = useState("");

    const [interpretationResult, setInterpretationResult] =
        useState<InterpretationResult | null>(null);
    const [interpretationLoading, setInterpretationLoading] = useState(false);
    const [interpretationError, setInterpretationError] = useState("");
    const [selectedInterpretationProfileName, setSelectedInterpretationProfileName] =
        useState("");

    const [lifePrediction, setLifePrediction] =
        useState<LifePrediction | null>(null);
    const [lifePredictionLoading, setLifePredictionLoading] = useState(false);
    const [lifePredictionError, setLifePredictionError] = useState("");
    const [selectedLifePredictionProfileName, setSelectedLifePredictionProfileName] =
        useState("");

    const [activeProfileId, setActiveProfileId] = useState<number | null>(null);
    const [editingProfileId, setEditingProfileId] = useState<number | null>(null);

    const [birthName, setBirthName] = useState("");
    const [birthDate, setBirthDate] = useState("");
    const [birthTime, setBirthTime] = useState("");
    const [birthTimeKnown, setBirthTimeKnown] = useState(true);
    const [birthplaceCity, setBirthplaceCity] = useState("");
    const [birthplaceCountry, setBirthplaceCountry] = useState("");
    const [latitude, setLatitude] = useState("");
    const [longitude, setLongitude] = useState("");
    const [timeZoneId, setTimeZoneId] = useState("");
    const [timeZoneSearch, setTimeZoneSearch] = useState("");
    const [showTimeZoneOptions, setShowTimeZoneOptions] = useState(false);

    const [message, setMessage] = useState("");
    const [messageType, setMessageType] =
        useState<"success" | "error" | "info">("info");
    const [saving, setSaving] = useState(false);

    const [chatInput, setChatInput] = useState("");
    const [chatMessages, setChatMessages] = useState<ChatMessage[]>([]);
    const [chatConversationId, setChatConversationId] = useState<number | null>(null);
    const [chatLoading, setChatLoading] = useState(false);
    const [chatError, setChatError] = useState("");

    const [chatConversations, setChatConversations] =
        useState<ConversationSummary[]>([]);
    const [chatConversationsLoading, setChatConversationsLoading] =
        useState(false);
    const [chatHistoryError, setChatHistoryError] = useState("");
    const [deletingConversationId, setDeletingConversationId] =
        useState<number | null>(null);

    const anyGenerationLoading =
        chartLoading || interpretationLoading || lifePredictionLoading;

    const filteredTimeZones = TIME_ZONE_OPTIONS.filter((zone) => {
        const search = timeZoneSearch.trim().toLowerCase();

        return (
            !search ||
            zone.toLowerCase().includes(search) ||
            getTimeZoneLabel(zone).toLowerCase().includes(search)
        );
    }).slice(0, 30);

    function clearGeneratedResults() {
        setBirthChart(null);
        setSelectedProfileName("");
        setChartError("");

        setInterpretationResult(null);
        setSelectedInterpretationProfileName("");
        setInterpretationError("");

        setLifePrediction(null);
        setSelectedLifePredictionProfileName("");
        setLifePredictionError("");
    }

    function activateProfile(profile: BirthProfile) {
        if (activeProfileId !== profile.id) {
            clearGeneratedResults();
            setActiveProfileId(profile.id);
        }
    }

    function resetBirthForm() {
        setBirthName("");
        setBirthDate("");
        setBirthTime("");
        setBirthTimeKnown(true);
        setBirthplaceCity("");
        setBirthplaceCountry("");
        setLatitude("");
        setLongitude("");
        setTimeZoneId("");
        setTimeZoneSearch("");
        setShowTimeZoneOptions(false);
        setEditingProfileId(null);
    }

    function editProfile(profile: BirthProfile) {
        setEditingProfileId(profile.id);
        setBirthName(profile.profileName);
        setBirthDate(profile.birthDate);
        setBirthTime(profile.birthTime ? profile.birthTime.slice(0, 5) : "");
        setBirthTimeKnown(profile.birthTimeKnown);
        setBirthplaceCity(profile.birthplaceCity);
        setBirthplaceCountry(profile.birthplaceCountry);
        setLatitude(
            profile.latitude !== null ? String(profile.latitude) : ""
        );
        setLongitude(
            profile.longitude !== null ? String(profile.longitude) : ""
        );
        setTimeZoneId(profile.timeZoneId);
        setTimeZoneSearch(getTimeZoneLabel(profile.timeZoneId));
        setShowTimeZoneOptions(false);
        setMessage("");
        setMessageType("info");

        document.getElementById("birth-profile")?.scrollIntoView({
            behavior: "smooth",
            block: "start",
        });
    }

    useEffect(() => {
        let cancelled = false;

        async function authenticate() {
            try {
                const response = await fetch(`${API_URL}/api/auth/token`, {
                    method: "POST",
                    credentials: "include",
                    headers: { Accept: "application/json" },
                });

                if (!response.ok) {
                    throw new Error(
                        "Your Google session could not be verified. Please sign in again."
                    );
                }

                const data: AuthResponse = await response.json();

                if (!data.access_token) {
                    throw new Error("The server did not return an access token.");
                }

                if (!cancelled) setAccessToken(data.access_token);
            } catch (error) {
                if (!cancelled) {
                    setMessage(
                        error instanceof Error ? error.message : "Authentication failed."
                    );
                    setMessageType("error");
                }
            } finally {
                if (!cancelled) setAuthLoading(false);
            }
        }

        authenticate();

        return () => {
            cancelled = true;
        };
    }, []);

    useEffect(() => {
        if (!accessToken) return;

        let cancelled = false;

        async function loadProfiles() {
            setProfilesLoading(true);

            try {
                const response = await fetch(`${API_URL}/api/birth-profiles`, {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${accessToken}`,
                        Accept: "application/json",
                    },
                });

                if (!response.ok) throw new Error(await getErrorMessage(response));

                const data: BirthProfile[] = await response.json();

                if (!cancelled) setProfiles(data);
            } catch (error) {
                if (!cancelled) {
                    setMessage(
                        error instanceof Error
                            ? error.message
                            : "Could not load your birth profiles."
                    );
                    setMessageType("error");
                }
            } finally {
                if (!cancelled) setProfilesLoading(false);
            }
        }

        loadProfiles();

        return () => {
            cancelled = true;
        };
    }, [accessToken]);

    useEffect(() => {
        if (!accessToken) return;

        let cancelled = false;

        async function loadConversations() {
            setChatConversationsLoading(true);
            setChatHistoryError("");

            try {
                const response = await fetch(
                    `${API_URL}/api/ai/conversations`,
                    {
                        method: "GET",
                        headers: {
                            Authorization: `Bearer ${accessToken}`,
                            Accept: "application/json",
                        },
                    }
                );

                if (!response.ok) {
                    throw new Error(await getErrorMessage(response));
                }

                const data: ConversationSummary[] = await response.json();

                if (!cancelled) {
                    setChatConversations(data);
                }
            } catch (error) {
                if (!cancelled) {
                    setChatHistoryError(
                        error instanceof Error
                            ? error.message
                            : "Could not load conversation history."
                    );
                }
            } finally {
                if (!cancelled) {
                    setChatConversationsLoading(false);
                }
            }
        }

        loadConversations();

        return () => {
            cancelled = true;
        };
    }, [accessToken]);

    async function generateBirthChart(profile: BirthProfile) {
        if (!accessToken) {
            setChartError("Please sign in again.");
            return;
        }

        activateProfile(profile);
        setChartLoading(true);
        setChartError("");
        setBirthChart(null);
        setSelectedProfileName(profile.profileName);

        try {
            const response = await fetch(
                `${API_URL}/api/birth-charts/${profile.id}`,
                {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${accessToken}`,
                        Accept: "application/json",
                    },
                }
            );

            if (!response.ok) throw new Error(await getErrorMessage(response));

            const data: BirthChart = await response.json();
            setBirthChart(data);

            document.getElementById("kundli")?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });
        } catch (error) {
            setChartError(
                error instanceof Error
                    ? error.message
                    : "Unable to generate your birth chart."
            );

            document.getElementById("kundli")?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });
        } finally {
            setChartLoading(false);
        }
    }

    async function generateCompleteLifeReading(profile: BirthProfile) {
        if (!accessToken) {
            setInterpretationError("Please sign in again.");
            setLifePredictionError("Please sign in again.");
            return;
        }

        activateProfile(profile);

        setInterpretationLoading(true);
        setLifePredictionLoading(true);

        setInterpretationError("");
        setLifePredictionError("");

        setInterpretationResult(null);
        setLifePrediction(null);

        setSelectedInterpretationProfileName(profile.profileName);
        setSelectedLifePredictionProfileName(profile.profileName);

        try {
            const headers = {
                Authorization: `Bearer ${accessToken}`,
                Accept: "application/json",
            };

            const [interpretationResponse, lifePredictionResponse] =
                await Promise.all([
                    fetch(
                        `${API_URL}/api/interpretations/${profile.id}`,
                        { method: "GET", headers }
                    ),
                    fetch(
                        `${API_URL}/api/interpretations/life-prediction/${profile.id}`,
                        { method: "GET", headers }
                    ),
                ]);

            if (!interpretationResponse.ok) {
                throw new Error(await getErrorMessage(interpretationResponse));
            }

            if (!lifePredictionResponse.ok) {
                throw new Error(await getErrorMessage(lifePredictionResponse));
            }

            const [interpretationData, lifePredictionData] = await Promise.all([
                interpretationResponse.json() as Promise<InterpretationResult>,
                lifePredictionResponse.json() as Promise<LifePrediction>,
            ]);

            setInterpretationResult(interpretationData);
            setLifePrediction(lifePredictionData);

            document.getElementById("interpretations")?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });
        } catch (error) {
            const errorMessage =
                error instanceof Error
                    ? error.message
                    : "Unable to generate your complete life reading.";

            setInterpretationError(errorMessage);
            setLifePredictionError(errorMessage);

            document.getElementById("interpretations")?.scrollIntoView({
                behavior: "smooth",
                block: "start",
            });
        } finally {
            setInterpretationLoading(false);
            setLifePredictionLoading(false);
        }
    }

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setMessage("");

        if (!accessToken) {
            setMessage("Please sign in again before saving your profile.");
            setMessageType("error");
            return;
        }

        if (
            !birthName.trim() ||
            !birthDate ||
            !birthplaceCity.trim() ||
            !birthplaceCountry.trim() ||
            !timeZoneId.trim()
        ) {
            setMessage("Please complete all required birth details.");
            setMessageType("error");
            return;
        }

        if (birthTimeKnown && !birthTime) {
            setMessage("Please enter your birth time or select unknown birth time.");
            setMessageType("error");
            return;
        }

        if (birthDate > getLocalToday()) {
            setMessage("Date of birth cannot be in the future.");
            setMessageType("error");
            return;
        }

        if (
            (latitude.trim() && !longitude.trim()) ||
            (!latitude.trim() && longitude.trim())
        ) {
            setMessage("Enter both latitude and longitude, or leave both empty.");
            setMessageType("error");
            return;
        }

        let parsedLatitude: number | null = null;
        let parsedLongitude: number | null = null;

        if (latitude.trim() && longitude.trim()) {
            parsedLatitude = Number(latitude);
            parsedLongitude = Number(longitude);

            if (
                !Number.isFinite(parsedLatitude) ||
                !Number.isFinite(parsedLongitude) ||
                parsedLatitude < -90 ||
                parsedLatitude > 90 ||
                parsedLongitude < -180 ||
                parsedLongitude > 180
            ) {
                setMessage("Please enter valid latitude and longitude values.");
                setMessageType("error");
                return;
            }
        }

        try {
            new Intl.DateTimeFormat("en-US", {
                timeZone: timeZoneId.trim(),
            }).format();
        } catch {
            setMessage("Please select a valid birthplace timezone.");
            setMessageType("error");
            return;
        }

        setSaving(true);

        try {
            const csrfResponse = await fetch(`${API_URL}/api/csrf`, {
                method: "GET",
                credentials: "include",
                headers: { Accept: "application/json" },
            });

            if (!csrfResponse.ok) {
                throw new Error("Could not obtain the security token. Please retry.");
            }

            const csrfToken = getCookie("XSRF-TOKEN");

            if (!csrfToken) {
                throw new Error(
                    "CSRF cookie was not found. Check your backend cookie and CORS configuration."
                );
            }

            const requestBody = {
                profileName: birthName.trim(),
                birthDate,
                birthTime: birthTimeKnown ? `${birthTime}:00` : null,
                birthTimeKnown,
                birthplaceCity: birthplaceCity.trim(),
                birthplaceCountry: birthplaceCountry.trim(),
                latitude: parsedLatitude,
                longitude: parsedLongitude,
                timeZoneId: timeZoneId.trim(),
            };

            const isEditing = editingProfileId !== null;
            const url = isEditing
                ? `${API_URL}/api/birth-profiles/${editingProfileId}`
                : `${API_URL}/api/birth-profiles`;

            const response = await fetch(url, {
                method: isEditing ? "PUT" : "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                    Accept: "application/json",
                    Authorization: `Bearer ${accessToken}`,
                    "X-XSRF-TOKEN": csrfToken,
                },
                body: JSON.stringify(requestBody),
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error("Your session has expired. Please sign in again.");
                }

                throw new Error(await getErrorMessage(response));
            }

            const savedProfile: BirthProfile = await response.json();

            if (isEditing) {
                setProfiles((previous) =>
                    previous.map((profile) =>
                        profile.id === savedProfile.id ? savedProfile : profile
                    )
                );

                if (activeProfileId === savedProfile.id) {
                    clearGeneratedResults();
                    setActiveProfileId(null);
                }

                setMessage("Your birth profile has been updated successfully.");
            } else {
                setProfiles((previous) => [savedProfile, ...previous]);
                setMessage("Your birth profile has been saved successfully.");
            }

            setMessageType("success");
            resetBirthForm();
        } catch (error) {
            setMessage(
                error instanceof Error
                    ? error.message
                    : "Something went wrong while saving your profile."
            );
            setMessageType("error");
        } finally {
            setSaving(false);
        }
    }

    async function deleteProfile(id: number) {
        if (!accessToken) return;

        const confirmed = window.confirm(
            "Are you sure you want to delete this birth profile?"
        );

        if (!confirmed) return;

        try {
            const csrfResponse = await fetch(`${API_URL}/api/csrf`, {
                credentials: "include",
            });

            if (!csrfResponse.ok) {
                throw new Error("Could not obtain the security token.");
            }

            const csrfToken = getCookie("XSRF-TOKEN");

            if (!csrfToken) {
                throw new Error("CSRF cookie was not found.");
            }

            const response = await fetch(
                `${API_URL}/api/birth-profiles/${id}`,
                {
                    method: "DELETE",
                    credentials: "include",
                    headers: {
                        Authorization: `Bearer ${accessToken}`,
                        "X-XSRF-TOKEN": csrfToken,
                    },
                }
            );

            if (!response.ok) throw new Error(await getErrorMessage(response));

            setProfiles((previous) =>
                previous.filter((profile) => profile.id !== id)
            );

            if (activeProfileId === id) {
                clearGeneratedResults();
                setActiveProfileId(null);
            }

            if (editingProfileId === id) resetBirthForm();

            setMessage("Birth profile deleted successfully.");
            setMessageType("success");
        } catch (error) {
            setMessage(
                error instanceof Error
                    ? error.message
                    : "Could not delete the profile."
            );
            setMessageType("error");
        }
    }

    async function openConversation(conversationId: number) {
        if (!accessToken || chatLoading || deletingConversationId !== null) return;

        setChatHistoryError("");
        setChatError("");

        try {
            const response = await fetch(
                `${API_URL}/api/ai/conversations/${conversationId}`,
                {
                    method: "GET",
                    headers: {
                        Authorization: `Bearer ${accessToken}`,
                        Accept: "application/json",
                    },
                }
            );

            if (!response.ok) {
                throw new Error(await getErrorMessage(response));
            }

            const data: ConversationDetail = await response.json();

            setChatConversationId(data.id);

            setChatMessages(
                data.messages.map((item) => ({
                    role: item.role === "USER" ? "user" : "assistant",
                    content: item.content,
                }))
            );
        } catch (error) {
            setChatHistoryError(
                error instanceof Error
                    ? error.message
                    : "Could not open this conversation."
            );
        }
    }

    async function deleteConversation(conversationId: number) {
        if (
            !accessToken ||
            chatLoading ||
            deletingConversationId !== null
        ) {
            return;
        }

        const confirmed = window.confirm(
            "Are you sure you want to permanently delete this conversation? This action cannot be undone."
        );

        if (!confirmed) return;

        setDeletingConversationId(conversationId);
        setChatHistoryError("");

        try {
            const csrfResponse = await fetch(`${API_URL}/api/csrf`, {
                method: "GET",
                credentials: "include",
                headers: { Accept: "application/json" },
            });

            if (!csrfResponse.ok) {
                throw new Error("Could not obtain the security token. Please retry.");
            }

            const csrfToken = getCookie("XSRF-TOKEN");

            if (!csrfToken) {
                throw new Error("CSRF cookie was not found. Please refresh and retry.");
            }

            const response = await fetch(
                `${API_URL}/api/ai/conversations/${conversationId}`,
                {
                    method: "DELETE",
                    credentials: "include",
                    headers: {
                        Authorization: `Bearer ${accessToken}`,
                        "X-XSRF-TOKEN": csrfToken,
                    },
                }
            );

            if (!response.ok) {
                throw new Error(await getErrorMessage(response));
            }

            setChatConversations((previous) =>
                previous.filter(
                    (conversation) => conversation.id !== conversationId
                )
            );

            if (chatConversationId === conversationId) {
                setChatConversationId(null);
                setChatMessages([]);
                setChatInput("");
                setChatError("");
            }
        } catch (error) {
            setChatHistoryError(
                error instanceof Error
                    ? error.message
                    : "Could not delete this conversation."
            );
        } finally {
            setDeletingConversationId(null);
        }
    }

    // Gemini streaming chat implementation.
    async function sendChatMessage(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const trimmedMessage = chatInput.trim();
        if (!trimmedMessage || chatLoading) return;

        if (!accessToken) {
            setChatError("Your session has expired. Please sign in again.");
            return;
        }

        setChatError("");
        setChatInput("");

        const assistantMessageIndex = chatMessages.length + 1;

        setChatMessages((previous) => [
            ...previous,
            { role: "user", content: trimmedMessage },
            { role: "assistant", content: "" },
        ]);

        setChatLoading(true);

        try {
            const csrfResponse = await fetch(`${API_URL}/api/csrf`, {
                method: "GET",
                credentials: "include",
                headers: { Accept: "application/json" },
            });

            if (!csrfResponse.ok) {
                throw new Error("Could not obtain the security token. Please retry.");
            }

            const csrfToken = getCookie("XSRF-TOKEN");

            if (!csrfToken) {
                throw new Error("CSRF cookie was not found. Please refresh and retry.");
            }

            const response = await fetch(`${API_URL}/api/ai/chat/stream`, {
                method: "POST",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                    Accept: "text/event-stream",
                    Authorization: `Bearer ${accessToken}`,
                    "X-XSRF-TOKEN": csrfToken,
                },
                body: JSON.stringify({
                    conversationId: chatConversationId,
                    birthProfileId: activeProfileId,
                    message: trimmedMessage,
                }),
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error("Your session has expired. Please sign in again.");
                }

                throw new Error(await getErrorMessage(response));
            }

            if (!response.body) {
                throw new Error("The server did not provide a response stream.");
            }

            const contentType = response.headers.get("content-type") || "";

            if (!contentType.includes("text/event-stream")) {
                throw new Error("The server returned an unexpected response format.");
            }

            const reader = response.body.getReader();
            const decoder = new TextDecoder();

            let buffer = "";
            let receivedDone = false;
            let receivedConversationId = false;

            function appendAssistantText(chunk: string) {
                setChatMessages((previous) =>
                    previous.map((item, index) =>
                        index === assistantMessageIndex
                            ? { ...item, content: item.content + chunk }
                            : item
                    )
                );
            }

            function processSseBlock(block: string) {
                let eventName = "message";
                const dataLines: string[] = [];

                for (const line of block.split(/\r?\n/)) {
                    if (line.startsWith("event:")) {
                        eventName = line.slice(6).trim();
                    } else if (line.startsWith("data:")) {
                        dataLines.push(line.slice(5).replace(/^ /, ""));
                    }
                }

                const data = dataLines.join("\n");

                if (!dataLines.length) return;

                switch (eventName) {
                    case "metadata": {
                        const conversationId = Number(data);

                        if (
                            !Number.isSafeInteger(conversationId) ||
                            conversationId <= 0
                        ) {
                            throw new Error(
                                "The server returned an invalid conversation ID."
                            );
                        }

                        setChatConversationId(conversationId);
                        receivedConversationId = true;
                        break;
                    }

                    case "token":
                        appendAssistantText(data);
                        break;

                    case "done":
                        receivedDone = true;
                        break;

                    case "error":
                        throw new Error(
                            data || "AI response generation failed."
                        );
                }
            }

            while (true) {
                const { value, done } = await reader.read();

                if (done) break;

                buffer += decoder.decode(value, { stream: true });

                const blocks = buffer.split(/\r?\n\r?\n/);
                buffer = blocks.pop() ?? "";

                for (const block of blocks) {
                    processSseBlock(block);
                }
            }

            buffer += decoder.decode();

            if (buffer.trim()) {
                processSseBlock(buffer);
            }

            if (!receivedConversationId) {
                throw new Error("The server did not return a conversation ID.");
            }

            if (!receivedDone) {
                throw new Error("The AI response stream ended unexpectedly.");
            }

        } catch (error) {
            setChatError(
                error instanceof Error
                    ? error.message
                    : "Something went wrong while contacting the AI Astrologer."
            );
        } finally {
            setChatLoading(false);
        }
    }

    if (authLoading) {
        return (
            <main className="dashboard-layout">
                <div className="dashboard-content">
                    <p>Connecting securely to AstroGuide...</p>
                </div>
            </main>
        );
    }

    if (!accessToken) {
        return (
            <main className="dashboard-layout">
                <div className="dashboard-content">
                    <h2>Authentication required</h2>
                    <p>{message || "Please sign in to continue."}</p>
                    <a href="/">Return to AstroGuide and sign in</a>
                </div>
            </main>
        );
    }

    return (
        <div className="dashboard-layout">
            <aside className="dashboard-sidebar">
                <a className="dashboard-brand" href="/">
                    <span>✳</span>
                    Astro<span>Guide</span>
                </a>

                <div className="sidebar-label">YOUR COSMIC SPACE</div>

                <a className="sidebar-link active" href="/dashboard">
                    <span>⌂</span> Overview
                </a>

                <a className="sidebar-link" href="#interpretations">
                    <span>✧</span> My predictions
                </a>

                <a className="sidebar-link" href="#life-predictions">
                    <span>☉</span> Life predictions
                </a>

                <a className="sidebar-link" href="#ai-astrologer">
                    <span>☾</span> AI Astrologer
                </a>

                <a className="sidebar-link" href="#birth-profile">
                    <span>☉</span> Birth profiles
                </a>

                <a className="sidebar-link" href="#kundli">
                    <span>◇</span> My Kundli
                </a>

                <div className="sidebar-bottom">
                    <div className="sidebar-orb">ॐ</div>
                    <p>Your cosmic journey starts with understanding yourself.</p>
                    <span>ASTROGUIDE · VEDIC ASTROLOGY</span>
                </div>
            </aside>

            <main className="dashboard-main">
                <header className="dashboard-topbar">
                    <div className="breadcrumb">
                        Workspace <span>/</span> <strong>Overview</strong>
                    </div>

                    <div className="profile-chip">
                        <span className="profile-avatar">✧</span>
                        <span>My workspace</span>
                    </div>
                </header>

                <div className="dashboard-content">
                    <section className="dashboard-welcome">
                        <div>
                            <div className="dashboard-eyebrow">
                                <span>✦</span> YOUR PERSONAL COSMIC SPACE
                            </div>

                            <h1>
                                Discover the story
                                <br />
                                <em>written in your stars.</em>
                            </h1>

                            <p>
                                Explore your personality, understand your strengths
                                and discover traditional Vedic insights based on
                                your birth chart.
                            </p>
                        </div>

                        <div className="welcome-art" aria-hidden="true">
                            <div className="welcome-orbit welcome-orbit-one" />
                            <div className="welcome-orbit welcome-orbit-two" />
                            <div className="welcome-orbit welcome-orbit-three" />
                            <span className="welcome-om">ॐ</span>
                            <span className="welcome-star welcome-star-one">✦</span>
                            <span className="welcome-star welcome-star-two">✧</span>
                            <span className="welcome-star welcome-star-three">·</span>
                        </div>
                    </section>

                    <section className="dashboard-stats">
                        <article className="stat-card">
                            <span className="stat-icon">☉</span>
                            <div>
                                <span className="stat-label">BIRTH PROFILES</span>
                                <strong>{profiles.length}</strong>
                                <span className="stat-subtitle">Saved profiles</span>
                            </div>
                        </article>

                        <article className="stat-card">
                            <span className="stat-icon">✧</span>
                            <div>
                                <span className="stat-label">YOUR KUNDLI</span>
                                <strong>
                                    {birthChart ? "Generated" : "Not generated"}
                                </strong>
                                <span className="stat-subtitle">
                                    {birthChart ? selectedProfileName : "Your personal birth chart"}
                                </span>
                            </div>
                        </article>

                        <article className="stat-card">
                            <span className="stat-icon">☾</span>
                            <div>
                                <span className="stat-label">YOUR INSIGHTS</span>
                                <strong>
                                    {interpretationResult
                                        ? interpretationResult.interpretations.length
                                        : "—"}
                                </strong>
                                <span className="stat-subtitle">
                                    {interpretationResult
                                        ? "Available readings"
                                        : "Personalized readings"}
                                </span>
                            </div>
                        </article>
                    </section>

                    <section className="dashboard-panel" id="interpretations">
                        <div className="panel-heading">
                            <div>
                                <span className="panel-kicker">YOUR PERSONAL READING</span>
                                <h2>What the stars say about you</h2>
                                <p>
                                    Simple insights based on your personal Vedic chart.
                                    Explore the details only when you want to.
                                </p>
                            </div>
                            <span className="panel-heading-icon">✧</span>
                        </div>

                        {interpretationLoading ? (
                            <div className="kundli-note">
                                <span>✧</span>
                                <p>Preparing your personal reading...</p>
                            </div>
                        ) : interpretationError ? (
                            <div className="form-message" data-type="error" role="alert">
                                {interpretationError}
                            </div>
                        ) : interpretationResult ? (
                            <>
                                <div className="reading-profile">
                                    <span>READING FOR</span>
                                    <strong>{selectedInterpretationProfileName}</strong>
                                    <p>
                                        Your ascendant is{" "}
                                        <strong>
                                            {interpretationResult.ascendantSign || "unavailable"}
                                        </strong>
                                        , with Moon in{" "}
                                        <strong>
                                            {interpretationResult.moonSign || "an unknown sign"}
                                        </strong>
                                        .
                                    </p>
                                </div>

                                <div className="interpretation-list">
                                    {interpretationResult.interpretations.map(
                                        (interpretation, index) => (
                                            <article
                                                className="interpretation-card"
                                                key={`${interpretation.category}-${interpretation.planetName}-${index}`}
                                            >
                                                <div className="prediction-card-heading">
                                                    <span className="prediction-icon">
                                                        {getCategoryIcon(interpretation.category)}
                                                    </span>
                                                    <div>
                                                        <span className="panel-kicker">
                                                            {interpretation.category}
                                                        </span>
                                                        <h3>{interpretation.title}</h3>
                                                    </div>
                                                </div>

                                                <p className="prediction-description">
                                                    {interpretation.description}
                                                </p>

                                                <details className="prediction-details">
                                                    <summary>
                                                        <span>Why am I seeing this?</span>
                                                        <span className="details-chevron">⌄</span>
                                                    </summary>

                                                    <div className="prediction-influences">
                                                        <p>
                                                            These are the astrological
                                                            placements associated with
                                                            this interpretation.
                                                        </p>

                                                        <div className="influence-tags">
                                                            {interpretation.planetName && (
                                                                <span>
                                                                    {PLANET_SYMBOLS[interpretation.planetName] || "✧"}{" "}
                                                                    {interpretation.planetName}
                                                                </span>
                                                            )}

                                                            {interpretation.zodiacSign && (
                                                                <span>{interpretation.zodiacSign}</span>
                                                            )}

                                                            {interpretation.houseNumber != null &&
                                                                interpretation.houseNumber > 0 && (
                                                                    <span>
                                                                        {getHouseOrdinal(interpretation.houseNumber)} House
                                                                    </span>
                                                                )}
                                                        </div>
                                                    </div>
                                                </details>
                                            </article>
                                        )
                                    )}
                                </div>

                                {interpretationResult.interpretations.length === 0 && (
                                    <p>No interpretations were returned.</p>
                                )}

                                <p className="form-footnote">
                                    Based on traditional Vedic astrological interpretations.
                                    These are reflective insights, not scientifically
                                    established predictions or guarantees.
                                </p>
                            </>
                        ) : (
                            <div className="prediction-empty">
                                <div className="prediction-empty-icon">✧</div>
                                <h3>Your personal reading is waiting</h3>
                                <p>
                                    Save your birth details, then generate a complete
                                    life reading from one of your saved profiles.
                                </p>
                                <a href="#birth-profile" className="text-action">
                                    Create your birth profile ↗
                                </a>
                            </div>
                        )}
                    </section>

                    <LifePredictions
                        lifePrediction={lifePrediction}
                        loading={lifePredictionLoading}
                        error={lifePredictionError}
                        selectedProfileName={selectedLifePredictionProfileName}
                        getCategoryIcon={getCategoryIcon}
                    />

                    <section
                        className="dashboard-panel ai-astrologer-panel"
                        id="ai-astrologer"
                    >
                        <div className="ai-astrologer-content">
                            <div className="ai-astrologer-icon">ॐ</div>
                            <div className="ai-chat-main">
                                <span className="panel-kicker">
                                    YOUR PERSONAL JYOTISH COMPANION
                                </span>
                                <h2>Ask your AI Astrologer</h2>
                                <p>
                                    Ask questions about Vedic astrology, your career,
                                    relationships, education or personal growth.
                                </p>

                                <div className="ai-conversation-history">
                                    <div className="ai-conversation-history-header">
                                        <h3>Previous conversations</h3>
                                        <span>{chatConversations.length} saved</span>
                                    </div>

                                    {chatConversationsLoading ? (
                                        <p>Loading conversations...</p>
                                    ) : chatConversations.length === 0 ? (
                                        <p>No previous conversations yet.</p>
                                    ) : (
                                        <div className="ai-conversation-list">
                                            {chatConversations.map((conversation) => (
                                                <div
                                                    className="ai-conversation-row"
                                                    key={conversation.id}
                                                >
                                                    <button
                                                        type="button"
                                                        className={`ai-conversation-item ${
                                                            chatConversationId === conversation.id
                                                                ? "active"
                                                                : ""
                                                        }`}
                                                        onClick={() =>
                                                            openConversation(conversation.id)
                                                        }
                                                        disabled={
                                                            chatLoading ||
                                                            deletingConversationId !== null
                                                        }
                                                    >
                                                        <span>
                                                            {conversation.title || "New Conversation"}
                                                        </span>
                                                        <small>
                                                            {new Date(
                                                                conversation.updatedAt
                                                            ).toLocaleDateString()}
                                                        </small>
                                                    </button>

                                                    <button
                                                        type="button"
                                                        className="ai-conversation-delete"
                                                        aria-label={`Delete ${
                                                            conversation.title || "conversation"
                                                        }`}
                                                        title="Delete conversation"
                                                        onClick={() =>
                                                            deleteConversation(conversation.id)
                                                        }
                                                        disabled={
                                                            chatLoading ||
                                                            deletingConversationId !== null
                                                        }
                                                    >
                                                        {deletingConversationId === conversation.id
                                                            ? "..."
                                                            : "🗑"}
                                                    </button>
                                                </div>
                                            ))}
                                        </div>
                                    )}

                                    {chatHistoryError && (
                                        <div
                                            className="form-message"
                                            data-type="error"
                                            role="alert"
                                        >
                                            {chatHistoryError}
                                        </div>
                                    )}
                                </div>

                                <div className="ai-chat-messages" aria-live="polite">
                                    {chatMessages.length === 0 ? (
                                        <div className="ai-chat-empty">
                                            <span>✧</span>
                                            <strong>Your conversation starts here</strong>
                                            <p>
                                                Ask a question and Astrologer baba will respond.
                                                Your conversation is being saved securely.
                                            </p>
                                        </div>
                                    ) : (
                                        chatMessages.map((chatMessage, index) => (
                                            <article
                                                className={`ai-chat-message ${
                                                    chatMessage.role === "user"
                                                        ? "ai-chat-message-user"
                                                        : "ai-chat-message-assistant"
                                                }`}
                                                key={`${chatMessage.role}-${index}`}
                                            >
                                                <span className="ai-chat-message-label">
                                                    {chatMessage.role === "user"
                                                        ? "YOU"
                                                        : "ASTROGUIDE"}
                                                </span>
                                                <div className="ai-chat-message-content">
                                                    <ReactMarkdown remarkPlugins={[remarkGfm]}>
                                                        {chatMessage.content}
                                                    </ReactMarkdown>

                                                    {chatLoading &&
                                                        chatMessage.role === "assistant" &&
                                                        index === chatMessages.length - 1 && (
                                                            <span className="ai-stream-cursor">▮</span>
                                                        )
                                                    }
                                                </div>
                                            </article>
                                        ))
                                    )}

                                    {chatLoading && (
                                        <div className="ai-chat-thinking" role="status">
                                            <span className="ai-chat-thinking-dots">✧ ✧ ✧</span>
                                            <span>Your astrologer is responding...</span>
                                        </div>
                                    )}
                                </div>

                                {chatError && (
                                    <div className="form-message" data-type="error" role="alert">
                                        {chatError}
                                    </div>
                                )}

                                <div className="ai-suggested-questions">
                                    {[
                                        "What does my Vedic birth chart reveal?",
                                        "How can I understand my career path?",
                                        "What is the significance of my Moon sign?",
                                        "Explain the 7th house in Vedic astrology",
                                    ].map((question) => (
                                        <button
                                            key={question}
                                            type="button"
                                            onClick={() => setChatInput(question)}
                                            disabled={chatLoading}
                                        >
                                            {question}
                                        </button>
                                    ))}
                                </div>

                                <form className="ai-chat-form" onSubmit={sendChatMessage}>
                                    <textarea
                                        className="ai-chat-input"
                                        value={chatInput}
                                        onChange={(event) => setChatInput(event.target.value)}
                                        placeholder="Ask your astrologer anything..."
                                        maxLength={4000}
                                        rows={3}
                                        disabled={chatLoading}
                                        aria-label="Message for AI Astrologer"
                                    />
                                    <div className="ai-chat-form-footer">
                                        <span>{chatInput.length}/4000</span>
                                        <button
                                            className="generate-button ai-chat-send"
                                            type="submit"
                                            disabled={chatLoading || !chatInput.trim()}
                                        >
                                            {chatLoading ? "Generating..." : "Send message"}
                                            <span>↗</span>
                                        </button>
                                    </div>
                                </form>

                                <p className="form-footnote">
                                    Astrological interpretations are traditional and reflective,
                                    not scientifically established predictions or guarantees.
                                </p>
                            </div>
                        </div>
                    </section>

                    <div className="dashboard-columns">
                        <BirthProfileForm
                            editingProfileId={editingProfileId}
                            birthName={birthName}
                            onBirthNameChange={setBirthName}
                            birthDate={birthDate}
                            today={getLocalToday()}
                            onBirthDateChange={setBirthDate}
                            birthTime={birthTime}
                            onBirthTimeChange={setBirthTime}
                            birthTimeKnown={birthTimeKnown}
                            onBirthTimeKnownChange={setBirthTimeKnown}
                            birthplaceCity={birthplaceCity}
                            onBirthplaceCityChange={setBirthplaceCity}
                            birthplaceCountry={birthplaceCountry}
                            onBirthplaceCountryChange={(country) => {
                                setBirthplaceCountry(country);
                                const suggestion = getSuggestedTimeZone(country);
                                setTimeZoneId(suggestion);
                                setTimeZoneSearch(suggestion ? getTimeZoneLabel(suggestion) : "");
                            }}
                            latitude={latitude}
                            onLatitudeChange={setLatitude}
                            longitude={longitude}
                            onLongitudeChange={setLongitude}
                            timeZoneId={timeZoneId}
                            timeZoneSearch={timeZoneSearch}
                            onTimeZoneSearchChange={setTimeZoneSearch}
                            showTimeZoneOptions={showTimeZoneOptions}
                            onShowTimeZoneOptionsChange={setShowTimeZoneOptions}
                            filteredTimeZones={filteredTimeZones}
                            getTimeZoneLabel={getTimeZoneLabel}
                            onSelectTimeZone={(zone) => {
                                setTimeZoneId(zone);
                                if (zone) setTimeZoneSearch(getTimeZoneLabel(zone));
                                setShowTimeZoneOptions(false);
                            }}
                            saving={saving}
                            onSubmit={handleSubmit}
                            onCancelEditing={() => {
                                resetBirthForm();
                                setMessage("Editing cancelled.");
                                setMessageType("info");
                            }}
                            message={message}
                            messageType={messageType}
                        />
                        <KundliResults
                            birthChart={birthChart}
                            selectedProfileName={selectedProfileName}
                            chartLoading={chartLoading}
                            chartError={chartError}
                        />
                    </div>

                    <SavedProfiles
                        profiles={profiles}
                        profilesLoading={profilesLoading}
                        saving={saving}
                        anyGenerationLoading={anyGenerationLoading}
                        chartLoading={chartLoading}
                        activeProfileId={activeProfileId}
                        interpretationLoading={interpretationLoading}
                        lifePredictionLoading={lifePredictionLoading}
                        onEdit={editProfile}
                        onGenerateKundli={generateBirthChart}
                        onGenerateLifeReading={generateCompleteLifeReading}
                        onDelete={deleteProfile}
                    />

                    <section className="coming-section">
                        <div>
                            <span className="panel-kicker">MORE TO DISCOVER</span>
                            <h2>Your cosmic journey continues.</h2>
                            <p>
                                Explore deeper astrological insights and your
                                personal AI astrologer in future AstroGuide milestones.
                            </p>
                        </div>
                        <span className="coming-sparkle">✧</span>
                    </section>

                    <footer className="dashboard-footer">
                        <span>✳ AstroGuide</span>
                        <span>Rooted in tradition. Designed for today.</span>
                        <span>Love Konodioda</span>
                    </footer>
                </div>
            </main>
        </div>
    );
}