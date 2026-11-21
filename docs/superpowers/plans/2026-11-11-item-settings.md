# Item Settings Implementation Plan

> **For agentic workers:** Use executing-plans for inline execution. Track steps below.

**Goal:** Separate actual item material from model material and configure stacking.
**Architecture:** Extend the existing MechanicsItems factory using Paper metadata components, without changing mechanics or adding dependencies.
**Tech Stack:** Java 21, Paper 1.21.7, JUnit 5, Mockito, Maven.
**Spec:** docs/superpowers/specs/2026-11-11-item-settings-design.md

## Global Constraints
- Preserve material/base-material compatibility and direct namespaced models.
- Apply changes to newly created items only.
- No Git repository is present; no commits or worktrees.

## Review Focus
- Direct namespaced models override model-material.
- Missing model-material preserves existing behavior.
- Missing stackable preserves legacy special-item limits.
- Explicit true removes special-item overrides, not vanilla limits.
- Runtime string model changes retain their source item model.

### Task 1: Factory and configuration
**Files:** MechanicsItems.java, config.yml, NavigatorItemTest.java (under existing src directories).
**Interfaces:** Preserve create(String): ItemStack and setModelState(ItemStack, String): void.
- [x] Add tests for source model selection independent of real material, direct models, absent settings, explicit stacking flags and runtime model retention.
- [x] Run `mvn -B -Dtest=NavigatorItemTest test`; confirm new behavior fails (4 expected failures).
- [x] Set source item model for string custom model data when configured; replace fixed stack limits with configurable defaults. Document and add stackable to all items.
- [x] Run `mvn -B package`; inspect full test results and artifact (19 tests passed, BUILD SUCCESS).
- [x] Review changes against the spec and mark completed steps. Direct model precedence, missing settings, actual material independence and runtime source retention are covered; no live client/resource-pack check was performed.
