# Navigator Design

## Intent and Scope
Add a custom navigator item that displays the player's block coordinates (X, Y, Z) and chunk coordinates (X, Z) in the action bar while held in either the main hand or offhand. The user additionally requires its model to be configurable.

## Approach
Use the existing MechanicsItems factory, persistent item identifier, YAML configuration, and `/mechanics give` command. An independent scheduled mechanic checks online players every 5 ticks and refreshes the display, including while standing still. Stop sending coordinates when neither hand holds the navigator; clear the mechanic's previously displayed message once when the item is put away. Do not clear action bars for players who were not displaying navigator coordinates. Drop offline players from tracking. Existing Bukkit plugin task cancellation handles shutdown.

Alternatives: changing all vanilla compasses would not provide the requested separate item; movement events alone would let the action bar expire while standing still. A scheduled custom item mechanic fits the existing plugin without those limitations.

## Configuration and User Interface
- Item identifier: `navigator`; proposed name: `Навигатор`; proposed base material: COMPASS.
- Model setting: `items.navigator.custom-model-data`, using the existing factory's support for namespaced item models and string CustomModelData. Default `minecraft:compass` needs no new resource-pack asset. Model changes apply to newly issued items, matching existing factory behavior.
- Editable name, material, and lore follow existing item configuration conventions.
- Message setting: `navigator.action-bar`, supporting MiniMessage and legacy ampersand colors, like existing messages.
- Message placeholders: `{x}`, `{y}`, `{z}`, `{chunk-x}`, `{chunk-z}`.
- Default visible text: `XYZ: 123 64 -456 | Чанк: 7 -29`.
- Obtain through `/mechanics give navigator [player]`, with existing permissions and tab completion.

## Constraints and Non-Goals
Keep Paper 1.21.7 and Java 21. Compute chunk coordinates from floored block coordinates using arithmetic right shift by 4, including negative positions. Do not load chunks to obtain their coordinates. Ordinary compasses remain unchanged. No recipe, resource-pack asset, new permissions, or changes to other mechanics. Existing action-bar messages may temporarily compete with navigator updates; global action-bar arbitration is outside this change.

## Decisions
The compass material, default model, refresh cadence, identifier, and message formatting are implementation proposals based on the preceding discussion. The user's follow-up adds configurable model support to the proposed custom-item design. This directory is not a Git repository, so documentation cannot be committed here.
