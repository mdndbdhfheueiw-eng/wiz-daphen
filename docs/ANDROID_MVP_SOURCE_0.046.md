# Android MVP 0.046: local learning data foundation

Adds private SQLite tables for game sessions, observations, safety events and strategy candidates. Collection is opt-in and defaults off. Observation writes are rejected while disabled. Candidate strategies are never auto-promoted. No OCR/game-event producer is connected yet; no fake samples are created. No revive/temple action implementation exists.
