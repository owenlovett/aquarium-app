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
- **Active branch:** none
- **Whose turn:** Claude Code
- **Next task:** build the Spring Boot skeleton + Docker Postgres + Flyway on `feature/backend-skeleton`.
- **Blocked on:** nothing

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
