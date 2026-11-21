# Wrench Portal Property Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Prevent the wrench from selecting or changing properties of Nether Portal blocks.

**Architecture:** Exclude `Material.NETHER_PORTAL` in the shared editable-property discovery path, so both property selection and mutation reject it. Add a focused regression test using the existing listener test conventions.

**Tech Stack:** Java 21, Paper API 1.21.7, JUnit 5, Mockito, Maven.

**Spec:** `docs/superpowers/specs/2026-11-14-wrench-portal-property-design.md`

## Global Constraints

- Preserve all other block behavior.
- Do not globally remove the `axis` property.
- Run `mvn test-compile` after Java changes.

## Review Focus

- Nether Portal exposes `axis`, but must expose no wrench-editable properties: test `editableProperties` on `Material.NETHER_PORTAL`.
- Other blocks with editable `axis` remain unaffected: ensure the current property rules are not altered globally.

---

### Task 1: Exclude Nether Portal from wrench properties

**Files:**
- Modify: `src/main/java/VLADMIX90/mechanics/listener/MechanicsListener.java`
- Test: `src/test/java/VLADMIX90/mechanics/listener/MechanicsListenerTest.java`

**Interfaces:**
- `editableProperties(BlockData)` remains the shared gate for selection and mutation.

- [ ] **Step 1: Add a regression test** named `excludesNetherPortalProperties`, asserting that `editableProperties(listener, Material.NETHER_PORTAL)` is empty. Update the test fixture to provide portal block data containing `axis=y`.
- [ ] **Step 2: Run the focused test** with `mvn -Dtest=MechanicsListenerTest#excludesNetherPortalProperties test`; verify it fails before the fix.
- [ ] **Step 3: Implement the narrow exclusion** in `editableProperties(BlockData)` so `Material.NETHER_PORTAL` yields an empty list without changing property handling for other materials.
- [ ] **Step 4: Run focused and project verification** with `mvn -Dtest=MechanicsListenerTest test` and `mvn test-compile`; verify both pass.
