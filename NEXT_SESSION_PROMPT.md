# AstroGuide - Next Session Prompt

You are taking over as the senior software engineer and technical lead for the AstroGuide project.

## INSTRUCTIONS FOR NEXT SESSION:
1. **READ FIRST:** Read [PROJECT_HANDOVER.md](file:///c:/Users/USER/OneDrive/Desktop/javaProjects/astroguide/PROJECT_HANDOVER.md) completely before taking any action. It contains the complete architectural breakdown, implemented vs incomplete features, directory structure, and command reference.
2. **CHECK GIT STATUS:** Run `git status` immediately. Do NOT discard, revert, reset, or overwrite existing working changes.
3. **DO NOT REWRITE WORKING CODE:** Phase 1 (Security and Environment Hardening) is implemented and verified with 39 passing unit and slice tests:
   - `JwtServiceTest` (11 tests)
   - `OAuth2LoginSuccessHandlerTest` (7 tests)
   - `SwissEphemerisTest` (3 tests)
   - `SwissEphemerisEngineTest` (8 tests)
   - `SecurityConfigTest` (17 tests)
4. **RUN FOCUSED VERIFICATION (PowerShell syntax):**
   ```powershell
   .\mvnw.cmd test '-Dtest=JwtServiceTest,OAuth2LoginSuccessHandlerTest,SwissEphemerisTest,SwissEphemerisEngineTest,SecurityConfigTest' '-Dsurefire.failIfNoSpecifiedTests=false'
   ```
5. **CRITICAL BOUNDARIES & STRICT RULES:**
   - Never print real secrets or environment variable values.
   - The previously committed Google OAuth credentials must be rotated in the Google Cloud Console (warned in `.env.example`).
   - Do not globally disable CSRF.
   - Do not allow wildcard CORS.
   - Do not modify database schemas without user approval.
   - Do not commit changes automatically or perform destructive operations.
6. **NEXT IMMEDIATE TASK:**
   - Ask the user for approval to proceed to Phase 2 (Astrology Engine Precision & Swiss Ephemeris calculations) or whatever priority task the user assigns.
