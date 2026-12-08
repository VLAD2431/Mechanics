# Железный люк: ПКМ только ключом — план

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Обычный ПКМ по железному люку не меняет его состояние, переключение ключом сохраняется.

**Architecture:** Обычные предметы проходят через `MechanicsListener.toggleSpecialBlock`; для железного люка обработчик отменит событие, но не изменит BlockData. Ветка ключа остаётся без изменений.

**Tech Stack:** Java 21, Paper API 1.21.7, JUnit 5, Mockito.

**Spec:** `docs/superpowers/specs/2026-12-08-iron-trapdoor-right-click-design.md`

## Global Constraints
- Не менять поведение ключа и калиток.
- Не добавлять зависимости.
- Не выполнять Git-команды.

## Review Focus
- Обычный предмет + ПКМ по железному люку: событие отменено, BlockData не изменено — тест обработчика.

---

### Task 1: Зафиксировать ПКМ по железному люку

**Files:**
- Modify: `src/main/java/VLADMIX90/mechanics/listener/MechanicsListener.java`
- Test: `src/test/java/VLADMIX90/mechanics/listener/MechanicsListenerTest.java`

- [ ] Написать тест, вызывающий `toggleSpecialBlock` с `PlayerInteractEvent` для обычного предмета и железного люка; проверить `setCancelled(true)` и отсутствие вызова `Block.setBlockData`.
- [ ] Запустить адресный тест и убедиться, что он падает на текущем переключении.
- [ ] Изменить ветку железного люка в `toggleSpecialBlock`: отменять взаимодействие, не менять состояние.
- [ ] Запустить `mvn test` и `mvn test-compile`; убедиться, что оба завершаются успешно.
