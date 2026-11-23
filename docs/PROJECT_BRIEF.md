# CSC 227 Project — Multithreaded Scheduling Simulator

Source: Blackboard, CSC227_88370 > Project > `CSC227_ProgrammingProject_1448_1` (4-page PDF), read 2026-11-23. Announcement (2026-09-28) confirms the deadline.

- **Due:** Sunday, 2026-11-29 at 23:59
- **Group:** up to 4 students; the team leader submits one ZIP named `CSC227_Section#_Team#`
- **Language:** Java

## What the program must do

Simulate a single-CPU system with long-, medium-, and short-term schedulers using threads. Time unit = 1 ms; scheduling decisions are evaluated every time unit.

### Process / PCB
Object or simple structure holding at least: process ID, state (ready, running, ...), CPU burst (ms), priority, memory (MB), waiting time, turnaround time. Extra fields allowed.

### Threads (minimum three)
| Thread | Role |
|---|---|
| Thread 1 | Reads `job.txt`, creates PCBs, puts them in the **job queue**, then terminates |
| Thread 2 | Long-term scheduler: continuously moves jobs from job queue to **ready queue** only if enough memory is free |
| Thread 3 | Medium-term scheduler: if memory use > 90%, swap out the **largest-memory** process to a **suspend queue**; swap back in when use < 70%. Can be enabled/disabled at startup |
| Main thread | Runs the CPU scheduling algorithm the user chooses |

### Short-term scheduling algorithms (user chooses one)
1. **SJF** — ties broken by arrival order (handout doesn't say preemptive; treat as non-preemptive unless the team decides otherwise)
2. **Round Robin** — quantum q = 5 ms
3. **Priority (non-preemptive)** — priority 1–30, smaller = higher; ties by arrival order
   - **Starvation:** a process is starved if it waits in the ready queue longer than **N × 5 ms**, where N = number of processes in the ready queue *at the moment it entered*
   - **Aging:** every 4 ms, decrease a starved process's priority number by 1

### Assumptions
- All processes arrive at time 0, in file order
- Main memory = 2048 MB
- Context switch = 0

### Input file `job.txt`
Format `ID:burst;priority;memoryMB`, e.g.
```
1:25:4;500
2:13:3;700
3:20:3;100
```
Note: the handout describes the format as `ID: burst: priority; memory`, but the sample lines show `1:25:4;500` (two colons, then a semicolon). Parser should match the sample.

### Output
- For the selected algorithm: **Gantt chart** (which job, start/end of each CPU allocation); **table** per process (ID, burst, start, termination, waiting, turnaround); **average turnaround** and **average waiting** time
- Priority only: which processes **starved**
- Each medium-term intervention: time, process chosen, memory % before/after, action (swap out/in), state before/after (e.g. `Process 3: Ready → Suspended`)

## Deliverables (single ZIP)
1. Java code with proper documentation
2. PDF report, at least 2 pages, containing:
   - a. Team names and IDs (highlight leader)
   - b. Task distribution table — clear and practical
   - c. Software and hardware tools used
   - d. How much multithreading improves performance; whether synchronization is needed, and which mechanism(s) and why
   - e. Compare SJF, RR, and Priority-with-aging on the **same input file** (avg waiting, avg turnaround, fairness); recommend one for an interactive system, with evidence from your own output
   - f. Captioned screenshots of output using your own input file
   - g. Any extra features documented and justified

## Team division (from Person 1's WhatsApp plan, received 2026-11-23)

| Person | Part | Report sections |
|---|---|---|
| 1 (teammate, **done**) | PCB, Job/Ready/Suspend queues, 2048 MB memory manager, shared clock, Thread 1 (JobReader), Thread 2 (LongTermScheduler), synchronization, integration, final ZIP | a, b, c, d |
| 2 | Short-term scheduler (main thread): algorithm menu, SJF, RR q=5, Priority + starvation + aging, Gantt chart, process table, averages | e |
| 3 | Medium-term scheduler (Thread 3): swap out >90% / in <70%, largest-memory victim, enable/disable at startup, intervention printout, test job files | f, g, final formatting |

Team plan dates: 21-22 Nov finish parts; 23-26 Nov integrate and test; 27-28 Nov report and screenshots; 29 Nov submit.

Team rules from Person 1: read `INTERFACE_FOR_TEAM.md` first; `TestMain` is for testing only, not submission; do not edit Person 1's files (ask them for new methods); put all files directly in `src` with no `package`.

Person 1's code: `src/` and `test/` in this repository (first commit, 2026-11-23). Verified: compiles on Java 23 and `TestMain` runs correctly on `job.txt` and `test/job_memory.txt`.
