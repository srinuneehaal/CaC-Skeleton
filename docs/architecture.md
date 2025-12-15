# Skeleton architecture

This skeleton mirrors the CaC-Ex patterns with a minimal surface:

- **Strategy + factory**: `FileParsingStrategy` + `FileParsingStrategyFactory` route changed files to parsers. `GenericResourceParsingStrategy` derives scope/category from the path and maps JSON to `ResourceFile`.
- **Rule-driven ordering**: `PlanOrderingRuleEngine` sorts `PlanItem`s using config-driven action/category order.
- **Plan vs apply**: `PlanService` builds `MasterPlan` (create/update/delete). `PlanApplyService` resolves a `PlanItemApplier` per `FileCategory` and updates state after each apply.
- **State repository abstraction**: `StateRepository` is file-backed (`FileSystemStateRepository`) but can be replaced with Cosmos/SQL/etc. while keeping the plan/apply code unchanged.
- **Runner**: `PlanRunner` wires the CLI flags (`--plan`, `--apply`) into the plan/apply cycle to match CaC-Ex ergonomics.

Swap in real SDK calls inside the appliers and replace the repository to evolve this skeleton into a full implementation.
