# Stonecutter Log Recipe Restriction

## Intent and goals
Prevent logs and wood blocks from being crafted in the stonecutter out of planks, slabs, stairs, or other wood products. A log/wood result may only use the corresponding log-family forms of that tree as input.

## Non-goals and constraints
Keep vanilla recipes unchanged and preserve all unrelated added stonecutter recipes. Follow the existing Paper 1.21+ / Java 21 Maven project conventions; no new dependencies or configuration are needed.

## Approaches
- Remove all custom wood recipes: simple, but removes useful conversions; rejected.
- Restrict only recipes whose output is a log-family block to matching log-family inputs: precise and preserves other recipes; selected.
- Replace the whole recipe generator with an allowlist: broader and unnecessary for this request; rejected.

## Design
In `ImprovedStonecutterMechanic`, classify each wood family’s log, stripped log, wood, and stripped wood forms as log-family inputs/outputs. For outputs in that family, register recipes only from those same-family forms. Keep existing family behavior for all non-log outputs. This includes bamboo block variants according to the existing bamboo family handling.

## Acceptance
No recipe from planks, slabs, stairs, or other non-log wood products yields a log-family output. Log-family forms of the same tree remain mutually convertible. Other generated recipes and vanilla recipes are unchanged.
