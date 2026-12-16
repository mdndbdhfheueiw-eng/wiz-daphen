# WVD Pocket 0.092 — Target template resolver

Resolves all desktop quest target identifiers against the pinned upstream 743-image manifest:
- Common templates first, then preferred zh_CN/en_US and alternate locale.
- Nested keys such as SSC/SSC_quit.
- Position cursor variants and Harken/BHarken fallback template lists.
- Harken floor-marker template references.
- Rejects traversal/invalid keys and reports missing templates instead of guessing.

A catalog integration test loads the actual 62-task quest JSON and checks all 168 target points against the manifest. The resolver only identifies asset paths; target matching and post-action behavior remain separately gated.
