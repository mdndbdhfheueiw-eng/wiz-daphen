# WVD Pocket 0.093 — name-first item identity

This patch replaces manual item-ID entry in the farming target editor with a name-first catalog lookup.

## Identity rules
- The key stored in `farm_targets.item_id` is the catalog's internal `wiki_entries.entry_id`, not an asserted game-native ID.
- Canonical Chinese and original-language names are normalized with Unicode NFKC, case folding and punctuation/whitespace removal.
- Only a unique exact normalized name or a previously user-confirmed alias can auto-bind.
- Fuzzy candidates remain ambiguous and require an explicit candidate selection.
- User-confirmed aliases are stored in `wiki_item_aliases`; unconfirmed candidates are never promoted.
- If no candidate is credible, the resolver returns NOT_FOUND and target saving is blocked.
- OCR uses the existing ML Kit Chinese recognizer on a selected screenshot. OCR confidence is not calibrated; OCR text is only a search hint and never triggers game actions.

## Verification boundaries
The imported HuijiWiki tables are community data, not official game data. A catalog identity match does not prove that the game displays the same item, that an external ID is a native game ID, or that a farming route is executable. Real screenshot/inventory validation and the task execution pipeline remain separate work.
