# Handoff Log

Shared by Claude Code, Astra (Codex) and Owen. Read this at the start of every session, after `AGENTS.md`. Add an entry at the end of every session, except review-only sessions, whose findings go in the pull request comments.

## Rules
- Newest entry goes first, directly under "Log". Don't rewrite old entries; correct them in a new one.
- Keep an entry under about 20 lines. Link to the PR instead of pasting code.
- Only write "tested" for something you ran, and give the command and result. Write "not tested" otherwise.
- Never put passwords, tokens or `.env` values here.
- Update "Current state" every time.
- Past 10 entries, move the oldest to `docs/handoff-archive.md`.

## Current state
- **Milestone:** 1, plumbing then auth
- **Plan:** final. The one review round is finished.
- **Active branch:** `feature/backend-skeleton`, reviewed and ready to merge ([PR 1](https://github.com/owenlovett/aquarium-app/pull/1))
- **Whose turn:** Owen merges the pull request
- **Next task:** after the merge, Claude Code sets up GitHub Actions to run the backend tests, on `feature/ci`
- **Blocked on:** the merge

## Entry template
```
### YYYY-MM-DD | Claude Code or Astra | branch-name | PR #
**Status:** done / in progress / blocked
**Changed:** what now works that didn't before
**Why:** key choices, in plain words
**Tested:** command and result, or "not tested"
**Known issues:** bugs, shortcuts, anything left unfinished
**Next:** the single next step, and who does it
**Questions for Owen:** or "none"
```

## Log

### 2026-12-22 | Claude Code | feature/backend-skeleton | [PR 1](https://github.com/owenlovett/aquarium-app/pull/1)
**Status:** done, ready to merge
**Changed:** fixed three of the four nice-to-have comments from Astra's review. There were no must-fix comments.
**Why:**
- 1: a `.env` in the folder above the repo could override the project's own. We swapped the import order so the current folder wins. Loading only `../.env` would have stopped the app starting from the repo root.
- 2: the database health check now uses the network connection, so first-time setup isn't reported ready too early.
- 3: `.env.example` says to use a password of only letters and numbers, without quotes.
- 4 (skipped): tests for the two `NOT NULL` columns would mostly repeat the migration. Cover missing values in the sign-up tests.

**Tested:** `mvnw package` in `backend/`: 4 tests, 0 failures. With two conflicting `.env` files, the project's own was used. A brand-new database accepted a network connection as soon as `docker compose up -d --wait` returned.
**Known issues:** none new
**Next:** Owen merges, then Claude Code starts `feature/ci`
**Questions for Owen:** none

### 2026-12-22 | Claude Code | feature/backend-skeleton | PR not opened yet
**Status:** done
**Changed:** the public GitHub repo exists. The backend (Spring Boot 4.2.1, Java 25) starts, connects to PostgreSQL 18 in Docker and creates the `users` table through Flyway. The README explains how to run it.
**Why:** the first migration has only `users`, because tanks and the dev user belong to the tanks CRUD task. The database itself rejects duplicate and uppercase emails, so no code path can skip those rules. The backend looks for `.env` in the folder it's started from and in that folder's parent, so it can start from the repo root or from `backend/`.
**Tested:** `.\mvnw.cmd test` in `backend/`: 4 tests, 0 failures, run without a `.env`. Also started the app from both folders against the Docker database: Flyway applied V1, and the server answered on its port (404, no endpoints yet).
**Known issues:** Mockito, which comes with Spring Boot's test starters, prints a Java agent warning during tests. It's harmless on Java 25.
**Next:** Owen opens the pull request and Astra reviews it
**Questions for Owen:** none

### 2026-12-22 | Claude Code | plan review, no branch
**Status:** done
**Changed:** `AGENTS.md` updated after Astra's plan review (24 findings: 12 accepted, 11 changed, 1 rejected). No code yet.
**Why:** cycle stages now have exact rules and thresholds. Stage and due dates are calculated from logged entries, so entries can be edited safely. Login uses a 30-day token that renews when the app opens.
**Must-fix findings rejected:** none outright. We rejected these parts:
- 2: strict 24-hour cutoff. The reminder arrives at 24 hours, so the limit is 26.
- 3: rising/falling trends. Comparing with the nitrite peak is simpler and less noisy.
- 5: matching a reading's stored cycle to its tank. We dropped `cycle_id` from readings, so they can't disagree.
- 8: backend returns due date and status. Only the phone knows the time zone.
- 9: updating `last_done_at` with each log. We dropped the column and use the newest log.
- 13: full rule format now. It waits until milestone 4.
- 14: defining how the two shrimp flags relate. We dropped `shrimp_safe` as a duplicate.
- 16: time estimates. They're guesses.
- 19: written docs for hooks. Their TypeScript types cover it.
- 22: PostgreSQL service in CI. Testcontainers works the same locally and in CI.
- 23: firewall and tunnel details in the plan. They belong in the README.

**Tested:** not applicable
**Known issues:** none
**Next:** Claude Code creates the GitHub repo, then starts `feature/backend-skeleton`
**Questions for Owen:** none

### 2026-12-22 | Planning | no branch
**Status:** done
**Changed:** plan revised after an outside AI review. No code yet.
**Why:** tanks CRUD now comes before JWT auth so the plumbing is proven first. Reminders are local, so there's no push server. Household sharing moved to v1.1 because it adds role checks to every endpoint. Ammonia doses are now logged because the "cycled" check depends on them.
**Tested:** not applicable
**Known issues:** none
**Next:** Claude Code starts `feature/backend-skeleton`
**Questions for Owen:** none
