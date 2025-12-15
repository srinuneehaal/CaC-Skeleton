# CaC Skeleton

Spring Boot skeleton that mirrors the plan/apply design used in `CaC-Ex`. It reads JSON payloads, builds an ordered master plan (create/update/delete), applies it through pluggable appliers, and persists state so drift is detectable on the next run.

## How it is structured
- **ChangedFilesProvider** reads `CHANGED_FILES` or scans `changedfiles/` to discover input specs.
- **FileParsingStrategy** (strategy/factory) converts JSON into `ResourceSpec` objects while deriving `scope` and `category` from the path.
- **PlanService** compares desired specs with the persisted `StateSnapshot` and emits `PlanItem`s (create/update/delete). `PlanOrderingRuleEngine` sorts them using config-driven action/category order.
- **PlanApplyService** reads `plan/masterplan.json`, resolves a `PlanItemApplier` per category (template method), logs the intended action, then updates the state repository.
- **StateRepository** persists state snapshots to `state/state.json` (filesystem stub; swap with Cosmos/DB later).

This keeps the CaC-Ex patterns—strategy factory, rule-driven ordering, pluggable appliers, and state-aware diffing—without the LUSID/Cosmos dependencies.

## Quick start
```powershell
# Build
mvn -q -DskipTests package

# Generate a plan from the sample changed files
mvn -q -DskipTests spring-boot:run -- --plan

# Apply the generated plan (updates state/state.json)
mvn -q -DskipTests spring-boot:run -- --apply

# View the plan diff (HTML)
# Open plan/masterplan.html in your browser
```

### Customize inputs
- Set `CHANGED_FILES` to space-delimited paths (relative or absolute) to override auto-discovery:
  ```powershell
  $env:CHANGED_FILES=\"changedfiles\\dev\\services\\payments.json changedfiles\\dev\\databases\\orders.json\"
  mvn -q -DskipTests spring-boot:run -- --plan
  ```
- Edit `src/main/resources/application.properties` to change directories or ordering rules.

## JSON shapes (trimmed)
- **Changed file (`ResourceFile`)**
```json
{
  "metadata": { "scope": "dev" },
  "resources": [
    { "id": "payments-api", "type": "service", "properties": { "replicas": 3, "image": "payments:1.1.0" } }
  ]
}
```
- **Plan (`plan/masterplan.json`)**: array of plan items with `action`, `category`, `scope`, `id`, `before`, `after`, `source`.
- **State (`state/state.json`)**: versioned snapshot with `resources` holding the last applied specs.

## Extending the skeleton
1. Add a `FileCategory` and create a `FileParsingStrategy` that maps a path to that category.
2. Provide a `PlanItemApplier` for the category; wire real API calls in `apply()`.
3. Adjust ordering in `application.properties` if the new category must run earlier/later.
4. Swap `FileSystemStateRepository` with a database-backed implementation if needed.

## Relation to CaC-Ex
This code mirrors CaC-Ex concepts—plan/apply split, strategy factory for parsing, rule-engine ordering, applier registry, and state persistence—but stays dependency-light so you can bolt on your own SDKs and data stores as you evolve beyond the skeleton.
