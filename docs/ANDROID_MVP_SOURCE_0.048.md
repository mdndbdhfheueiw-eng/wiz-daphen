# Android MVP 0.048: immutable no-ash safety gate

Adds a fail-closed policy gate and unit tests. Revival is blocked unless absence of ash risk is explicitly proven, state is VERIFIED_SAFE, and the specific action is approved. Temple revival also requires willpower > 60. Unknown/low-confidence states, plot-changing quests, purchases and destructive inventory actions are blocked absent approval. The dispatcher has no game-input implementation and returns NOT_IMPLEMENTED even when policy checks pass.
