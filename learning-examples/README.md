# Retained learning examples

These source files are preserved from the original project for learning and comparison. They are deliberately outside the root Maven source tree and are not part of its default build or test run.

The examples cover Grocery Store API calls, Google Maps payloads and specifications, POJOs, Java basics, TestNG concepts, Excel input, file transfer, and OAuth. Some are intentionally repetitive to demonstrate different approaches. They also contain older file-path and mutable-properties patterns; use the root `framework/` tests as the supported implementation.

Before experimenting:

- Copy the relevant `.example` configuration into the path expected by the snippet, then supply local values.
- Keep generated IDs and tokens in ignored local files only.
- Set `GOOGLE_MAPS_API_KEY` for Google Maps snippets; do not put an API key in source.
- OAuth snippets require your own sandbox credentials and a compatible service account.
- The original TestNG suite XML files are kept for reference but are not wired into the root Maven build.

No runtime properties, downloaded responses, or captured request logs from the source repository are included.
