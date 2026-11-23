# CSC 227 — Multithreaded Scheduling Simulator

KSU CSC 227 (Operating Systems) group project, First Semester 1448. Java simulation of long-, medium-, and short-term scheduling on a single CPU with 2048 MB of memory.

**Due:** Sunday, 2026-11-29 at 23:59. Full requirements: [docs/PROJECT_BRIEF.md](docs/PROJECT_BRIEF.md).

## Team parts

| Person | Part | Main files |
|---|---|---|
| 1 | PCB, queues, memory, clock, Thread 1 (job reader), Thread 2 (long-term), synchronization, integration | `PCB`, `State`, `Memory`, `SharedData`, `JobReader`, `LongTermScheduler` |
| 2 | Main thread: short-term scheduler (SJF, RR q=5, Priority + aging), Gantt chart, results table | (to be added) |
| 3 | Thread 3: medium-term scheduler (swap out > 90%, swap in < 70%) and test job files | (to be added) |

How the parts connect: [INTERFACE_FOR_TEAM.md](INTERFACE_FOR_TEAM.md).

## Build and run

```
javac -d out src/*.java test/TestMain.java
java -cp out TestMain job.txt
```

`test/TestMain.java` is only for testing Person 1's base and is not part of the submission.

## Working together

- Pull before you start: `git pull`
- Edit only your own files. If you need a change in someone else's file, ask them.
- Commit small, working steps, then `git push`
- Don't commit `out/`, `.class` files, or the final ZIP (see `.gitignore`)
