# Wrench Portal Property Design

## Intent
Prevent the wrench from selecting or changing the `axis` property on Nether Portal blocks.

## Scope
- Exclude `Material.NETHER_PORTAL` from wrench property selection and mutation.
- Preserve wrench behavior for every other block and all other portal-adjacent functionality.
- No configuration changes are needed; this is a fixed restriction.

## Approaches
- Exclude Nether Portal from editable properties: narrow, centralized behavior change; selected approach.
- Remove `axis` globally: would also affect other blocks, so it is too broad.
- Special-case only mutation: selection could still display a property the wrench cannot change, so avoid.

## Constraints and verification
Follow existing Paper API and test patterns. Add a regression test for Nether Portal and run `mvn test-compile`.

## Builder discretion
Implement the exclusion in the smallest appropriate shared property-selection path.
