# Wooden Stonecutter Balance

## Intent
Balance additional wooden stonecutter recipes and prevent recycling wooden products into other forms.

## Goals
- Wooden slabs, stairs, trapdoors, fences, fence gates, and doors cannot be used as stonecutter inputs.
- Buttons are neither inputs nor outputs of added recipes.
- From one plank: slab yields 2; stairs, trapdoor, fence, and pressure plate yield 1.
- From one allowed trunk form: slab yields 8; stairs, trapdoor, fence, and pressure plate yield 4.
- Do not add wooden fence-gate or door recipes at all, because the requested plank ratio (2 planks to 1 result) cannot be represented by the existing one-item stonecutter mechanic.
- The Russian terms distinguish полублок (slab) from плита (pressure plate); both are separate output categories with their specified balances.
- Existing same-tree log-family input restriction remains.

## Non-goals
Do not alter vanilla recipes or non-wood families.

## Approach
Filter prohibited wooden input/output categories in the existing family generator, and assign recipe output amounts by wooden output category and input category. Keep current family grouping and no new dependencies/configuration.
