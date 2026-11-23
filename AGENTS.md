# Instructions for AI Agents

You are helping **Sattam** (KSU Computer Engineering student) with his part of a 3-person CSC 227 Operating Systems group project. Read `README.md`, `docs/PROJECT_BRIEF.md`, and `INTERFACE_FOR_TEAM.md` before working.

Deadline: **Sunday, 2026-11-29 at 23:59**. The team planned integration and testing for 23-26 Nov and the report for 27-28 Nov, so Sattam's part is urgent.

## Sattam's role: Person 3 — Medium-Term Scheduler + testing

- **Thread 3** (`Runnable`): monitor memory utilization; if > 90%, swap out the ready process with the **largest memory** into the suspend queue; when utilization < 70%, swap suspended processes back in
- Option to **enable or disable** the medium-term scheduler at program startup
- Print each intervention: time, process chosen, memory % before and after, action (swap out / swap in), state before and after. Handout example:
  ```
  [Time 25 ms]
  Medium-Term Scheduler Intervention
  Memory utilization: 92%
  Action: Swap out Process 3
  Process 3: Ready → Suspended
  Memory utilization after intervention: 72%
  ```
- Test `job.txt` files that exercise the scheduler (including memory above 90%)
- Report sections **f** (captioned screenshots using the team's own input file) and **g** (extra features, documented and justified), plus final report formatting

## Team rules (from Person 1)

- Do **not** edit Person 1's files (`PCB`, `State`, `Memory`, `SharedData`, `JobReader`, `LongTermScheduler`). If a new method is needed in `SharedData`, write down exactly what is needed so Sattam can ask Person 1 to add it.
- All Java files go directly in `src/` with **no `package`** declaration.
- `test/TestMain.java` is for testing only and is not submitted.
- Person 2 writes the main thread; it calls `data.syncLongTerm()`, chooses from `getReadySnapshot()`, `dispatch(p)`, `advanceClock()`, `terminate(p)` / `addToReady(p)`.

## Methods Person 1 provides for Thread 3

`getMemoryUtilization()`, `suspend(p)` (Ready → Suspended, frees memory), `resume(p)` (Suspended → Ready if memory fits), `getReadySnapshot()`, `getSuspendSnapshot()`. All are `synchronized` on `SharedData`.

## Known gaps to resolve early (found 2026-11-23)

1. **No clock hook for Thread 3.** Thread 2 synchronizes with the main thread through `syncLongTerm()` / `awaitNextTick()` / `markLongTermDone()`. Nothing equivalent exists for Thread 3, so a free-running Thread 3 would intervene at random real times and log unreliable `[Time X ms]` values. Propose a matching per-tick handshake (for example `syncMediumTerm()` called by the main thread, `awaitNextMediumTick()` / `markMediumTermDone()` for Thread 3) and give Sattam the exact request for Person 1 and Person 2.
2. **Swap thrashing.** `test/job_memory.txt` contains a 2048 MB process. Swapping it out drops memory to 0% (< 70%), so it would be swapped straight back in, forever. Thread 3 needs a guard (for example, do not swap out the only ready process, or do not swap back in if doing so would immediately exceed 90%). Document the chosen rule in report section g.
3. **Running processes are not swappable.** `suspend(p)` only removes processes from the ready queue, so choose the victim from `getReadySnapshot()` only.
4. **Termination.** The main thread ends when `allFinished()` is true. Thread 3 must also exit cleanly then, and suspended processes must eventually be resumed so the simulation can finish.

## Working style

- Support Sattam's learning and authorship: explain the design, have him understand and be able to defend every line, and keep his code readable and documented (the handout requires proper documentation).
- Verify by compiling and running (`javac -d out src/*.java test/*.java`, then run with test job files). Report results honestly.
- Use git: small commits with clear messages. Commit or push only when Sattam asks. Pull first, since teammates push to the same repository.
- Do not submit anything to Blackboard; the team leader submits the ZIP.

## Continuity

Sattam's broader personal-assistant workspace is `C:\Users\satta\OneDrive\Documents\SATTAM's PA` (its `TASKS.md` tracks this project). When a milestone is reached (part finished, integrated, submitted), tell Sattam so that workspace can be updated.
