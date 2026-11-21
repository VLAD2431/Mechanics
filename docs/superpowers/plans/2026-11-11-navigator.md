# Navigator Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add an item showing block and chunk coordinates while held in either hand, with configurable model and text.

**Architecture:** Reuse MechanicsItems for model configuration and persistent identity. Add one scheduled NavigatorMechanic, register it on enable, and expose the item through the existing give command and completion.

**Tech Stack:** Java 21, Maven, Paper 1.21.7, Adventure, Bukkit YAML configuration.

**Spec:** `docs/superpowers/specs/2026-11-11-navigator-design.md`

## Global Constraints
- Keep Paper 1.21.7 and Java 21.
- Use `items.navigator.custom-model-data` through the existing factory; do not introduce a parallel model system.
- Use block XYZ and chunk XZ; no chunk loading, recipe, custom resource-pack asset, or new permission.
- Existing item model changes apply to newly issued items.
- No Git commits: the working directory is not a Git repository.

## Review Focus
- Negative coordinates: blocks -1 and -16 belong to chunk -1; -17 belongs to chunk -2.
- Either hand activates display, but two navigators must not duplicate messages.
- Stationary players continue receiving updates; putting the item away stops updates and clears once.
- Offline players do not remain in display tracking; unrelated players' action bars are not cleared.
- Namespaced and string models both reuse factory behavior; vanilla compasses do not activate display.

---

### Task 1: Navigator Item and Held-Item Display

**Files:**
- Modify: `src/main/java/VLADMIX90/mechanics/item/MechanicsItems.java`
- Modify: `src/main/java/VLADMIX90/mechanics/Mechanics.java`
- Modify: `src/main/resources/config.yml`
- Create: `src/main/java/VLADMIX90/mechanics/mechanic/NavigatorMechanic.java`
- Create: a focused navigator test under `src/test/`, following available project test conventions; only add test tooling if needed.

**Interfaces:**
- Consumes: `MechanicsItems.create(String id)`, `MechanicsItems.is(ItemStack item, String id)`, and `JavaPlugin.getConfig()`.
- Produces: `MechanicsItems.NAVIGATOR = "navigator"`, `NavigatorMechanic(JavaPlugin plugin)`, and scheduled updates started during plugin enable.

- [x] **Step 1: Establish the existing build and test tooling.** Baseline package succeeded; tests use installed Java 21.
- [x] **Step 2: Write and run failing focused tests.** Seven mechanic tests ran RED with missing NavigatorMechanic, then GREEN. Four factory/command characterization tests cover shared model behavior, identity, give, and completion (see ledger).
- [x] **Step 3: Implement the registered custom item.** Item configuration, give validation, completion, and configurable model added.
- [x] **Step 4: Implement `NavigatorMechanic(JavaPlugin plugin)`.** Both-hand detection, 5-tick updates, floored XYZ, signed chunk coordinates, tracking cleanup, and reloaded message text implemented.
- [x] **Step 5: Run focused tests and package.** Java 21 `mvn -B clean package`: 11 tests, zero failures/errors, BUILD SUCCESS; packaged config inspected.
- [x] **Step 6: Review the scoped changes.** Independent read-only review found no Critical, Important, or Minor issues. Live-server rendering remains unverified.
