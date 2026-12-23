# Upstream target audit and path-aware semantics 0.103

The imported catalogue has 62 tasks and 168 target rows. The audit checks every target token and fails on malformed or unknown entries.

A desktop parity issue was found: the original script recognizes stair targets using the basename (for example `FFXI/stair_zone4`), while the earlier Android classifier only recognized tokens beginning with `stair_`. It also treated slash-qualified template paths as unknown, although the desktop script passes these paths to its template matcher.

0.103 corrects both cases, recognizes the explicit `stay` sentinel, and keeps chest as a template target because desktop applies chest-specific ROI masking during TargetInfo construction. This is still semantic metadata only. It does not implement the image matcher, ROI masking, map movement, or input dispatch.
