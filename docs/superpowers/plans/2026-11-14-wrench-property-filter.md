# Wrench Property Filter Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Limit wrench property selection to intended block properties, excluding the explicitly unwanted states and double slabs.

**Architecture:** Filter parsed BlockData properties through a small allowlist in `MechanicsListener`, retaining explicit per-side connections for non-redstone `MultipleFacing` blocks. Remove unused redstone-related translations and test the property list with focused listener tests.

**Tech Stack:** Java 21, Paper API, JUnit 5, Maven.

**Spec:** `docs/superpowers/specs/2026-11-14-wrench-property-filter-design.md`

## Global Constraints

- Keep changes within the existing plugin architecture.
- Use Paper API 1.21+ and Java 21.
- After Java changes, run `mvn test-compile` or `mvn compile`.

## Review Focus

- Redstone properties (`power`, `lit`, and related switches) never appear in wrench selection.
- Plant/crop/soil/egg/pickle/foliage/scaffolding/vine states do not appear.
- Slab `type=double` is unavailable while `top`/`bottom` half states remain available where applicable.
- Unrelated properties such as facing, stair shape and non-redstone fence/wall connections remain editable.

---

### Task 1: Restrict wrench-editable block properties

**Files:**
- Modify: `src/main/java/VLADMIX90/mechanics/listener/MechanicsListener.java`
- Modify: `src/main/java/VLADMIX90/mechanics/listener/WrenchTranslations.java`
- Modify: `src/main/resources/config.yml`
- Test: `src/test/java/VLADMIX90/mechanics/listener/MechanicsListenerTest.java`

**Interfaces:**
- Preserve the existing listener API and `editableProperties(BlockData)` behavior for callers; make it return only explicitly supported property names and exclude `double` from `type` options.

- [ ] Add regression tests for excluded redstone, plant/crop, turtle egg, pickle, foliage, scaffolding and vine properties, plus retained facing/half and excluded slab double.
- [ ] Run the focused listener tests and confirm the new assertions fail against current behavior.
- [ ] Implement the allowlist and the `type=double` exclusion; preserve manual face properties on non-redstone fences/walls; remove unused redstone translations.
- [ ] Run focused tests and `mvn test-compile`.
