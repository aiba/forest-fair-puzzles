# forest-fair-puzzles

A small Clojure/JVM project for solving puzzles. Single namespace:
`forest-fair.core` (`src/forest_fair/core.clj`).

## Dev workflow

```bash
clojure -M:dev     # start an nREPL (cider middleware); writes .nrepl-port
clojure -M:test    # run tests
clojure -M -m forest-fair.core   # run -main
```

clojure-mcp (registered in `.mcp.json`, pre-approved in `.claude/settings.json`)
connects to the running nREPL by reading `.nrepl-port`, so start `clojure -M:dev`
first.

## Non-negotiables

- For Clojure files (`.clj`, `.cljc`), use clojure-mcp editing tools once the
  server is connected — not native edit/write — so edits go through its
  timestamp guard. Native tools are fine for EDN, JSON, and Markdown.
