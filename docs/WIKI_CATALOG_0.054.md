# Wiki catalog and offline search 0.054

Adds SQLite v3 tables for source attribution, catalog entries and favorites, plus a search UI and sync importer for these Chinese Wiki community data pages:

- https://wizdaphne.huijiwiki.com/wiki/Data:Equipment.tabx
- https://wizdaphne.huijiwiki.com/wiki/Data:EquipmentEnhanced.tabx
- https://wizdaphne.huijiwiki.com/wiki/Data:EquipmentSkill.tabx
- https://wizdaphne.huijiwiki.com/wiki/Data:Item.tabx

The importer discovers each page's actual table headers at import time (it does not guess unknown columns), then preserves Chinese and Japanese names, raw field JSON, source URL and retrieval timestamp. All imported records default to unverified because the wiki describes much of its data as manually tested/community sourced. They are not eligible for automatic gameplay decisions until separately reviewed. No unrelated or generated substitute images are used; verified image display remains pending.
