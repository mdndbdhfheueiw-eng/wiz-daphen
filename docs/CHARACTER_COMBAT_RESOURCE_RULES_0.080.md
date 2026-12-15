# Character combat resource rules (0.080)

- Temporary battle-death revival: deduct exactly 30 willpower only after a successful revival is positively confirmed.
- Willpower regenerates one point per complete six-minute interval. Fractional elapsed time is retained. Each character has an individually stored cap constrained to 90–110.
- Reignite flame inventory is capped at three. It regenerates one charge per complete two-hour interval. Initial inventory is supplied from observed game state (the currently reported stock is three); the store never assumes a refill beyond the cap.
- All resource state is per character. Event IDs are unique, so duplicate OCR frames/retries cannot double-charge one revival or flame use.
- A successful revival event with fewer than 30 willpower is rejected by the local ledger and reported as insufficient; do not dispatch or assume a revive is affordable.
- Time rollback is rejected. Resource refresh preserves partial intervals; when the cap is reached, the next interval starts from the observed refresh time.
- These values are user-provided game rules and remain configurable/confirmable against the live game. The resource ledger does not itself send game input.
