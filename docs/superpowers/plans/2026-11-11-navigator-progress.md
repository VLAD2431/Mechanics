# SDD ledger — plan: docs/superpowers/plans/2026-11-11-navigator.md

Pre-flight: no shared interfaces (one implementation task).

- Baseline: `mvn -B -q package` succeeded before product changes; no existing tests.
- Ruling: implement in the existing directory without Git/worktree scripts — this directory is not a Git repository and the user explicitly authorized changes here — no branch/commit isolation is available.
- Test tooling: add test-scoped JUnit 5.12.2 and Mockito 5.18.0 with Surefire 3.5.3; run Maven under installed Java 21 to match the target runtime.
- Task 1: in progress; behavioral tests written before implementation. Mock only server/player/scheduler boundaries; exercise real configuration, formatting, coordinates, and mechanic task.

- RED: seven mechanic tests failed because NavigatorMechanic did not exist. GREEN: all seven passed after implementation.
- Ruling: test existing shared model formats and item factory behavior with characterization tests rather than changing existing production factory logic — these are existing capabilities reused without modification — those four tests do not claim their own pre-implementation RED cycle.
- Test environment diagnosis: Paper Material.isItem accesses RegistryAccess unavailable without a running server. Isolated material resolution at the mock boundary in item factory tests; production behavior unchanged.
- Task 1: complete; Java 21 `mvn -B clean package` => 11 tests, zero failures/errors, BUILD SUCCESS. Existing deprecation warning in PetrifiedHeartMechanic and existing deprecated APIs remain unchanged.
- Final review: independent general reviewer inspected all scoped files; no Critical/Important/Minor findings.
- Final: Ruling: global action-bar arbitration remains out of scope; existing config files use Bukkit in-memory defaults rather than physical migration; live client/resource-pack rendering is not verified — matches design and existing plugin conventions — other action-bar messages may compete, server owners must add overrides to their config, and a live-server smoke test is still needed.
- Finish: preserve current directory and generated JAR; no Git branch integration or workspace deletion applies because this directory is not a Git repository.
