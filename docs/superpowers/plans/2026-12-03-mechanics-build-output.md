# Mechanics Build Output Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make Maven produce only `target/Mechanics.jar`, without the extra original and classifier-named shaded JARs.

**Architecture:** Configure the existing Maven Shade Plugin to replace the main artifact and use the project's existing `finalName`. No Java changes or new dependencies.

**Tech Stack:** Maven, `maven-shade-plugin` 3.5.3.

**Spec:** `docs/superpowers/specs/2026-12-03-mechanics-build-output-design.md`

## Global Constraints

- Keep the shaded dependencies in the plugin artifact.
- Do not modify Java source or dependency declarations.
- `target/` and JARs remain ignored per `.gitignore`.

## Review Focus

- Repeated package builds should not leave either extra JAR in `target/`; verify by listing JARs after `mvn clean package`.
- The final artifact must be named `Mechanics.jar`; verify the exact file exists.

---

### Task 1: Configure the shaded artifact as the sole output

**Files:**
- Modify: `pom.xml` (existing `maven-shade-plugin` execution)

- [ ] **Step 1: Configure Shade to replace the main artifact**

Set the existing Shade execution's `shadedArtifactAttached` to `false` and `createDependencyReducedPom` to `false` (unless already configured); keep `finalName` as `Mechanics` and do not add a classifier. Configure the plugin not to retain the original artifact (for example, `createDependencyReducedPom` is unrelated; use Shade's supported `shadedArtifactAttached=false` plus `keepDependenciesWith provided` only if needed, and verify whether `target/original-Mechanics.jar` is produced by the plugin version). The implementation must ensure the shaded JAR takes the main artifact path and does not generate `original-Mechanics.jar`.

- [ ] **Step 2: Verify build output**

Run: `mvn clean package`

Expected: successful build; `target/Mechanics.jar` exists; `target/original-Mechanics.jar` and `target/Mechanics-1.0-SNAPSHOT-shaded.jar` do not exist.
