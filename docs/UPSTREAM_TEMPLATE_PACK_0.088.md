# WVD Pocket 0.088 — Upstream vision-template pack

The build imports all 743 PNG templates from upstream WVD commit 2b4ac9e3472fa969788914af7f439b68aed54f9c (17,642,812 source bytes). The import is pinned, reproducible and recorded in an asset manifest with SHA-256 per image. The upstream GPL-3.0 license is copied into APK assets and the third-party notice.

UpstreamTemplatePack parses the manifest, rejects path traversal/duplicate/non-PNG entries, and decodes only listed images after size and SHA-256 verification.

This ports the original visual assets into the Android package and supplies a verified loader. It does not yet implement OpenCV-equivalent template matching, ROI calibration, screen-state recognition, or route action dispatch.
