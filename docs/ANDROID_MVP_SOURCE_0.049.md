# Android MVP 0.049: deterministic combat rule evaluator

Adds stable rule, actor, skill and target IDs; priority; monster/status and ally-HP conditions; resource thresholds/reserves; cooldowns; per-battle use limits; and skip/basic-attack fallback. Unknown/low-confidence battle state pauses. Only verified outcomes update counters. The engine proposes actions only; no OCR or game-input executor is connected. Includes JUnit tests for priority, low-confidence pause, resource fallback, use limits and cooldowns.
