# Android MVP 0.050: persistent combat rule profiles

Adds schema v2 migration without dropping prior local observations, plus rule_profiles, combat_rules and rule_execution_history tables. CombatRuleStore persists and loads enabled rules using stable actor/skill/target IDs, conditions, priority, resource reserves, cooldowns, usage caps and fallback. No rule is auto-created or auto-enabled. This is storage infrastructure; a visual rule editor, OCR feed and game executor remain unimplemented.
