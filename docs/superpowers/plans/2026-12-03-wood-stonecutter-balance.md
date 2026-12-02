# Wooden Stonecutter Balance Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Remove the requested recycling recipes and balance allowed wooden stonecutter outputs.

**Architecture:** Keep the existing family-based registration and log-family restriction. Filter prohibited inputs and buttons, and compute output counts for allowed wooden inputs and outputs.

**Tech Stack:** Java 21, Paper API, Maven, JUnit.

**Spec:** `docs/superpowers/specs/2026-12-03-wood-stonecutter-balance-design.md`

## Global Constraints
- Do not alter vanilla recipes or non-wood families.
- No new dependencies or configuration.
- Run `mvn test-compile` after Java changes.

## Review Focus
- Prohibited wood products produce no stonecutter output: test slabs, stairs, trapdoors, fences, fence gates, doors, and pressure plates as inputs.
- Buttons are absent from both directions: test button input/output filters.
- Requested output amounts are exact: test plank/trunk category values.
- Trunk inputs remain same-family only: test cross-family rejection.
- Log-family fix remains intact: test plank/slab/stair cannot produce logs.

---

### Task 1: Filter and balance wooden stonecutter recipes

**Files:**
- Modify: `src/main/java/VLADMIX90/mechanics/mechanic/ImprovedStonecutterMechanic.java`
- Modify: `src/test/java/VLADMIX90/mechanics/mechanic/ImprovedStonecutterMechanicTest.java`

**Interfaces:**
- Expose package-private static `isAllowedWoodRecipe(String inputName, String outputName)` and `woodOutputAmount(String inputName, String outputName)` for direct tests and registration.
- Categories: slab = 2 from planks / 8 from trunk; stairs, trapdoor, fence, and pressure plate = 1 from planks / 4 from trunk. Fence gate and door recipes are excluded completely. Buttons excluded as either input or output.

- [x] **Step 1: Write tests** for prohibited inputs (slab, stairs, trapdoor, fence, gate, door, pressure plate), buttons in both roles, exact output counts for planks and trunk forms, non-wood unchanged behavior, and same-family log restrictions.
- [x] **Step 2: Run `mvn -Dtest=ImprovedStonecutterMechanicTest test`**; compilation failed because the filter/amount logic was absent.
- [x] **Step 3: Implement recipe filters and output amounts** in `ImprovedStonecutterMechanic`, preserving current behavior for non-wood recipes and same-family trunk filtering.
- [x] **Step 4: Run `mvn test` and `mvn test-compile`**; both passed (`mvn test`: 33 tests, 0 failures/errors).
