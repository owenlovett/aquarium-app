# Aquarium Care App — Project Brief

This file is the single source of truth for every AI agent working on this repo (Claude Code and OpenAI Codex / GPT-6 Astra). `CLAUDE.md` only points here. If anything in this file changes, it changes here.

## What this is
A mobile app for home aquarium keepers that guides a new tank through the nitrogen cycle, tracks maintenance, helps troubleshoot problems, and checks livestock compatibility.

Owen owns the project and is its only user for now.

## How to work with Owen
- **Explain as you build.** When you add something non-obvious (a pattern, library, config), briefly say what it does and why you chose it. Owen should understand every design choice.
- Walk Owen through opening, reviewing and merging pull requests until told to stop. Everyday git commands need no explanation.
- Don't create extra planning or notes files. Plans go in this file and session notes go in `HANDOFF.md`.
- Prefer clear, conventional code over clever code.
- Work in small, reviewable steps. Suggest a commit message after each working step.
- Ask before adding a dependency that isn't listed under "Stack", or making a big structural change.
- Leave the project in a runnable state at the end of each task.

## Team and roles
| Who | Role | Owns |
|---|---|---|
| **Owen** | Tech lead | Final decisions, merges every pull request, settles disagreements between agents |
| **Claude Code** | Main implementer | `backend/` (all of it), `docs/api.md`, and the mobile app's non-UI code: Expo and Jest setup, navigation and `_layout` files in `mobile/src/app/`, `mobile/src/api/`, `mobile/src/hooks/`, `mobile/src/state/`, `mobile/src/utils/` |
| **Astra (Codex)** | UI builder + reviewer | `mobile/src/screens/`, `mobile/src/components/`, `mobile/src/theme/`, the screen route files in `mobile/src/app/` (everything except `_layout` files), and tests for all of these; reviews Claude Code's pull requests |

Route files stay thin: each one only renders a screen from `mobile/src/screens/`.

Both agents write to `HANDOFF.md`. Claude Code also reviews Astra's pull requests. An agent may suggest changes in the other's area in a review comment, but does not edit those files without Owen's go-ahead.

## Workflow
1. **Plan** in chat with Owen; decisions land in this file.
2. **Start of session:** read this file, then `HANDOFF.md`. Pull the latest `main`. Check the log against the code and the tests before relying on it.
3. **Branch per task.** Never commit directly to `main`. The only exception is the repo's first commit, which holds the planning files.
   - Claude Code: `feature/<name>` (e.g. `feature/tanks-crud`)
   - Astra: `ui/<name>` (e.g. `ui/tank-list`)
4. **One agent writes at a time.** The other starts after the current branch is merged or explicitly handed off. Reviewing an open pull request without editing files is always allowed.
5. **Small branches.** Aim for about two hours of work per branch. If a task looks longer than four, split it before starting. Don't batch several features into one pull request: Owen reads and understands each one.
6. **API and hooks first.** Before Astra builds screens for a feature, Claude Code documents its endpoints in `docs/api.md` (method, path, request body, response JSON, error cases) and merges the mobile hooks that call them. The hooks' TypeScript types cover data, loading and error states, so they need no separate document. Astra builds against these, not by guessing.
7. **End of session:** add a `HANDOFF.md` entry and commit it on the same branch, even if the task is unfinished. Review-only sessions skip this; their findings go in the pull request comments.
8. **Open a pull request** when the task works and its tests pass. The description says what changed, why, and how to test it.
9. **Cross-review.** The other agent reviews for bugs, security issues (auth, input validation, secrets), missing tests, and readability. Label each comment **must-fix** or **nice-to-have**.
10. **Owen decides and merges.** Fix must-fix items; nice-to-have items are optional. One round of review per PR; don't re-litigate settled points.

### Which file holds what
- `AGENTS.md`: lasting decisions (features, stack, rules)
- `docs/api.md`: the API contract
- `HANDOFF.md`: what just happened and what comes next. If a handoff entry contains a lasting decision, move it here with Owen's OK.

## Environment
- Windows 11, PowerShell
- Java 25 (Eclipse Temurin), Node.js LTS, Git, GitHub CLI, Docker Desktop (WSL 2). Maven isn't installed; use the Maven Wrapper in `backend/`.
- PostgreSQL runs in Docker via `docker-compose.yml`, on host port **5433** so it can't clash with a Postgres already installed on 5432. Bind it to `127.0.0.1` so other devices on the network can't reach it, and keep its data in a named volume.
- Docker Compose reads `.env` by itself, but Spring Boot does not. Configure the backend to load it explicitly.
- Editors: IntelliJ IDEA (backend), VS Code (mobile)
- Phone testing via Expo Go on Owen's **iPhone** (phone and PC on the same Wi-Fi). The phone reaches the backend at the PC's local network address, not `localhost`, so the API URL is configurable.
- Firewall and networking setup steps go in the README.

## Stack
- **Mobile:** React Native + Expo, TypeScript, Expo Router
- **Backend:** Spring Boot 4.x (latest stable, Java 25), Maven Wrapper, REST API, Spring Data JPA, Flyway migrations. Flyway owns the schema; Hibernate only validates against it.
- **Database:** PostgreSQL 18, the same version in Docker Compose and in tests
- **Reminders:** local scheduled notifications via `expo-notifications`; no push server in v1
- **Auth:** email/password login with a JWT, using Spring Security's built-in JWT support (see "Login and security")
- **Testing:** JUnit Jupiter (the version Spring Boot manages) + Spring Boot Test + Testcontainers (backend), Jest with `jest-expo` (mobile)
- **CI:** GitHub Actions (build + test on every push and pull request)
- **Hosting:** Railway or Render for the backend + database, from milestone 2. Check that the host builds with Java 25.

**Approved dependencies:** everything above, plus the standard Spring Boot starters these need, the PostgreSQL driver, Flyway's PostgreSQL module and `expo-secure-store`.

**Why Testcontainers:** it starts a throwaway PostgreSQL for each test run, so tests work the same on the PC and in CI and never touch development data. Docker must be running.

## Repo layout
```
aquarium-app/
  AGENTS.md          # this file
  CLAUDE.md          # points here
  HANDOFF.md         # session log, both agents write to it
  docker-compose.yml # local Postgres
  .env.example
  README.md
  docs/
    api.md           # API contract (Claude Code writes, Astra builds against)
  backend/           # Spring Boot app
  mobile/            # Expo app
    src/
      app/                             # Expo Router: _layout files Claude Code, screen routes Astra
      api/  hooks/  state/  utils/     # Claude Code
      screens/  components/  theme/    # Astra
  .github/workflows/
```

## Version 1 features

### Rules for all features
- Store every event time (dose, reading, maintenance log) as a timezone-aware date and time, never just a date.
- Users can add, edit and delete doses, readings and maintenance logs. Cycle stage, due dates and estimates are calculated from those entries, not stored, so a correction updates them automatically.
- Deleting a tank asks for confirmation, then deletes everything that belongs to it.
- Keep thresholds in config, not hard-coded, so they can be tuned.

### 1. Cycle tracker (main feature)
- User starts a "cycle" for a new tank (fishless cycle with dosed ammonia). A tank has at most one active cycle.
- Logs each ammonia dose (time and target ppm). Without this the app can't check the dose rule below.
- Logs ammonia, nitrite and nitrate readings (ppm) with date and time.
- A reading needs at least one measurement, and concentrations can't be negative. **A missing value is never treated as zero.**
- A reading belongs to a cycle if it's for the same tank and was taken between the cycle's start and end. No separate link is stored, so the two can't disagree.

**Default thresholds** (chosen to match the API Master Test Kit):

| Setting | Default |
|---|---|
| Full dose | 2 ppm or more |
| Zero (ammonia, nitrite) | below 0.25 ppm; anything higher is "present" |
| Nitrate present | 5 ppm or more |
| Time allowed after a full dose | 26 hours |
| Nitrite has fallen | at or below half its highest value this cycle |

**Stage detection** looks at the latest reading and checks these in order. The first match wins:
1. **Cycled:** ammonia AND nitrite are zero and nitrate is present, in a reading taken after a full dose in the same cycle and no more than 26 hours after it. All three values are required. Two zeros with no recent full dose do not count.
2. **Ammonia stage:** ammonia is present and nitrite has never been detected this cycle.
3. **Nitrate stage:** nitrite was detected and has fallen, and nitrate is present.
4. **Nitrite stage:** nitrite is present.
5. **Unclear:** anything else, including missing values. Say what's missing and ask for another test instead of guessing.

- **Why 26 hours:** the standard is to clear a full dose in 24 hours. The reminder arrives at 24 hours, so the extra two leave time to run the test.
- **Why the nitrite peak:** comparing with the highest value is less sensitive to one noisy test than comparing with the previous reading.
- **Ending a cycle:** the user taps "Finish cycle" and the server checks rule 1 before marking it completed. The user can also stop a cycle without confirmation. Editing an old entry doesn't reopen a cycle that has ended.
- If ammonia and nitrite are zero but nitrate isn't present, explain why the app can't confirm the cycle (planted tanks can use up nitrate). Never claim that a tank is guaranteed safe for livestock.
- Shows progress and a "test again tomorrow" reminder, sent 24 hours after a full dose. Cancel it when the cycle ends.

### 2. Troubleshooter
- User picks from 5 symptoms: cloudy water, fish gasping at surface, fish deaths, shrimp deaths, algae.
- App says which tests to run, then interprets entered results and suggests likely causes.
- Implement as rules (symptom → tests → result conditions → suggested cause) in a versioned JSON file in the backend, not a database table or long if/else chains.
- Show every cause that matches, and a clear "no clear cause" result when none do. Ask for missing tests instead of guessing.
- Agree the exact rule format with Owen at the start of milestone 4.

### 3. Maintenance tracker
- Per-tank recurring tasks: water change (date + % changed), filter clean, top-off, glass clean, plant trim, fertilizer dose. At most one task of each type per tank.
- Each task has a user-set interval; status is ok / due soon / overdue:
  - The due date is the calendar day of the newest log plus the interval. With no logs yet, count from the day the task was created.
  - **Due soon:** the day before the due date and the due date itself. **Overdue:** any later day.
  - The phone calculates this in `mobile/src/utils/`, because it knows the user's time zone and schedules the reminders. The backend returns the newest log time, creation time and interval, and never a status.
- One-tap "done" logging, except water changes, which ask for the percentage (above 0, up to 100).
- History/timeline view of completed tasks. It doesn't show past overdue status.
- **Nitrate-based suggestion:** estimate how fast nitrate rises between water changes and suggest an interval (e.g. "nitrate reaches 40 ppm in ~9 days, change every 7").
  - Use the most recent period between water changes that has at least two nitrate readings at different times. Never compare readings across a water change.
  - Rate = (last − first) ÷ days between them. Days to target = (40 ppm − first) ÷ rate.
  - Suggested interval = 80% of the days to target, rounded down, at least 1 day. The target and the 80% are config values.
  - If there's too little data, or nitrate is flat or falling, say so instead of suggesting an interval.
- Reminders are local notifications scheduled on the phone. Keep each notification's ID on the phone, and cancel and reschedule when a task or its logs change. If the user denies notification permission, everything else still works.

### 4. Stocking compatibility check
- Users add, change and remove a tank's livestock.
- Curated species table (20–25 common freshwater fish, shrimp, snails for v1; grow it later): category (fish / shrimp / snail), temperature range, pH range, temperament, adult size, minimum tank size, eats shrimp (yes/no).
- Before adding a species, warn on non-overlapping temp/pH, aggression, tank too small, or predation on existing livestock. Check both directions: the new species against the tank, and the tank against the new species.
  - **Aggression:** warn if an aggressive species would share the tank with any other species, or a semi-aggressive species with a peaceful one.
  - **Predation:** warn if a species that eats shrimp would share the tank with shrimp.
- Species data is seeded via a migration; each row records its source, and Owen checks every row before release.

### Later (not in v1)
- v1.1: share a tank with household members (`tank_members` table plus role checks on every tank endpoint).
- Outside testers or a public beta. iPhone builds for other people need a paid Apple Developer account.
- Short-lived access tokens with refresh tokens stored in the database, so one device's access can be cancelled.
- Push notifications from the server.
- Free-text troubleshooter ("my shrimp keep dying") using embeddings and vector search.
- Read a photo of a test tube/strip and estimate the value from its color.

## Login and security
- **Staying logged in:** login returns a JWT that lasts 30 days. Each time the app opens, it swaps a valid token for a fresh 30-day one, so the user only logs in again after 30 days away or after logging out.
- **Why not refresh tokens:** they need another table and trickier phone code, which isn't worth it for one user. The tradeoff is that a single stolen token can't be cancelled. Changing the JWT secret cancels all of them at once.
- Keep the token in `expo-secure-store`. Logging out deletes it. An expired or invalid token sends the user to login.
- Emails are lowercased and unique. Hash passwords with Spring Security's password encoder.
- The backend checks the token's signature and expiry, and takes the user from the token. Never accept an `owner_id` from the phone.
- Every endpoint for a tank, or anything inside a tank, checks that the user owns it. Tests use two users and prove that user B can't read, edit or delete user A's data.
- The seeded dev user and the way it skips login exist only in the development profile. Seed it outside the main Flyway migrations, or it would be created in production too.
- The deployed backend uses HTTPS. The database password and JWT secret never go in the mobile app, where anyone could read them.

## Core data model (starting point)
- `users` (id, email unique, password_hash, created_at)
- `tanks` (id, owner_id, name, volume_gallons, tank_type [community/shrimp/planted], created_at)
- `cycles` (id, tank_id, started_at, ended_at nullable, status [active/completed/stopped]) — one active cycle per tank
- `ammonia_doses` (id, cycle_id, dosed_at, target_ppm)
- `water_readings` (id, tank_id, taken_at, ammonia, nitrite, nitrate, ph, temp_f, gh, kh, tds) — all params nullable, at least one required
- `maintenance_tasks` (id, tank_id, type, interval_days, created_at) — unique (tank_id, type)
- `maintenance_logs` (id, task_id, done_at, notes, percent_changed) — percent_changed required for water changes, otherwise null
- `species` (id, common_name, scientific_name, category [fish/shrimp/snail], temp_min_f, temp_max_f, ph_min, ph_max, temperament [peaceful/semi-aggressive/aggressive], adult_size_in, min_tank_gallons, eats_shrimp, source)
- `tank_livestock` (id, tank_id, species_id, quantity, added_at) — unique (tank_id, species_id)

**Constraints:** enforce the notes above in the database where practical. Also: volumes, intervals, doses and quantities are positive; concentrations aren't negative; each minimum is no greater than its maximum. Deleting a tank cascades to everything under it.

## Build order
Finish one milestone before starting the next. Each milestone is several small branches.

| Milestone | Claude Code | Astra | Done when |
|---|---|---|---|
| **1. Plumbing, then auth** | In order: GitHub repo; Spring Boot skeleton + Docker Postgres + Flyway; GitHub Actions running tests; tanks CRUD + `docs/api.md`; Expo app shell with navigation and Jest, then API client and tank hooks; then JWT auth with ownership checks, and login, token storage and renewal on the phone | Tank list and add/edit/delete tank screens, then login/register | Owen logs in on his phone, creates a tank, and it's still there after a restart |
| **2. Cycle tracker** | Cycles (start, finish, stop), doses and readings endpoints; stage detection with a unit test per rule and boundary; hooks; "test again" reminder; first deploy to Railway or Render | Cycle progress screen; forms to log and edit doses and readings | A simulated full cycle reaches "cycled" on the deployed backend |
| **3. Maintenance** | Tasks and logs endpoints; due-date status and nitrate estimate with tests; hooks; local reminders | Maintenance dashboard, task setup form, water change percentage prompt, history with edit/delete | A task goes overdue, the phone reminds, "done" resets it |
| **4. Troubleshooter + stocking** | Rules file and evaluation, species seed data, livestock endpoints, compatibility check, tests, hooks | Troubleshooter flow, livestock screen with stocking warnings, polish | Both features work on Owen's phone; README has screenshots |

**Auth comes after tanks CRUD.** Until then, one seeded dev user owns every tank, so `owner_id` exists from the first migration and adding auth doesn't change the schema. Don't deploy publicly before auth works.

**If the scope needs cutting,** ship milestones 1–3 and move milestone 4 to v1.1.

## Ground rules
- Never commit secrets. Use environment variables / `.env` (gitignored) for the DB password and JWT secret; provide `.env.example`.
- Every business rule (cycle stages, due dates, nitrate estimate, troubleshooter rules, compatibility) gets unit tests, including its boundaries and missing data.
- Keep the README current: what the app does, screenshots, how to run it, key design decisions.
