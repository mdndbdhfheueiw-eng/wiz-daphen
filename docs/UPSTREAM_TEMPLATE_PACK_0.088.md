# WVD Pocket — upstream vision-template pack

The original 0.088 loader imported upstream WVD vision templates into Android assets with a per-file SHA-256 manifest and GPL-3.0 notice.

The current build refreshes that pack to the latest checked upstream snapshot:
- Source commit: `10788dd0ed2c78e4d2df4931df7cdb4cbfaf30d8`
- PNG templates: 748
- Total source bytes: 17,737,094
- License: GPL-3.0

`UpstreamTemplatePack` parses the manifest, rejects path traversal/duplicate/non-PNG entries, and decodes only listed images after size and SHA-256 verification.

The template pack and resolver are Android-side infrastructure. They do not by themselves provide full OpenCV parity, live scene classification, calibrated floor recognition, target selection, or safe game action dispatch. Those functions must be validated separately.
