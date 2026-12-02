# Stonecutter Log Recipe Restriction Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Prevent custom stonecutter recipes from producing log/wood blocks out of planks, slabs, stairs, or other wood products.

**Architecture:** Keep the current family-based recipe generator. Restrict only log-family outputs to matching log-family inputs, leaving other outputs on the current path.

**Tech Stack:** Java 21, Paper API, Maven, JUnit already in project.

**Spec:** `docs/superpowers/specs/2026-12-02-stonecutter-log-dupe-design.md`

## Global Constraints
- Preserve vanilla recipes and unrelated custom stonecutter recipes.
- No new dependencies or configuration.
- Compile Java changes with `mvn test-compile`.

## Review Focus
- Planks cannot produce logs: assert in the recipe classification test.
- Slabs/stairs cannot produce logs: assert representative outputs are excluded.
- Same-tree log-family forms remain allowed: assert family classification.
- Wood products still participate in existing non-log conversions: assert they are not globally excluded.
- Bamboo’s existing special family behavior remains consistent: cover bamboo block forms.

---

### Task 1: Restrict log-family recipe inputs

**Files:**
- Modify: `src/main/java/VLADMIX90/mechanics/mechanic/ImprovedStonecutterMechanic.java`
- Create: `src/test/java/VLADMIX90/mechanics/mechanic/ImprovedStonecutterMechanicTest.java`

**Interfaces:**
- Add package-private static predicate `isLogFamily(String name)` and package-private static predicate `isLogFamilyInput(String inputName, String outputName)` to support direct unit tests and the registration filter.
- Use existing family detection for log, stripped-log, wood, stripped-wood, and bamboo-block forms; ensure input and output share the same family.

- [x] **Step 1: Write failing tests** asserting `SPRUCE_LOG`, `STRIPPED_SPRUCE_LOG`, `SPRUCE_WOOD`, and `STRIPPED_SPRUCE_WOOD` are allowed inputs for same-family log-family outputs; `SPRUCE_PLANKS`, `SPRUCE_SLAB`, and `SPRUCE_STAIRS` are rejected; cross-family inputs are rejected; bamboo block variants are handled as same family; and planks remain eligible when output is a non-log variant.
- [x] **Step 2: Run focused tests** with `mvn -Dtest=ImprovedStonecutterMechanicTest test`; tests failed at test compilation because the production predicates were absent.
- [x] **Step 3: Implement the predicates and filter** so recipe registration skips non-log-family inputs only when the output is a log-family block; leave other output eligibility unchanged.
- [x] **Step 4: Run focused and project compilation checks**. `mvn test` passed (28 tests, 0 failures/errors); `mvn test-compile` passed.
