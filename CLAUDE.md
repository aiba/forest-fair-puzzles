# forest-fair-puzzles

A small Clojure/JVM project for solving puzzles. One namespace per puzzle,
e.g. `forest-fair.puzzle1` (`src/forest_fair/puzzle1.clj`).

## Dev workflow

```bash
clojure -M:dev     # start an nREPL (cider middleware); writes .nrepl-port
clojure -M:test    # run tests
clojure -M -m forest-fair.puzzle1   # run a puzzle's -main
```

clojure-mcp (registered in `.mcp.json`, pre-approved in `.claude/settings.json`)
connects to the running nREPL by reading `.nrepl-port`, so start `clojure -M:dev`
first.

## Non-negotiables

- For Clojure files (`.clj`, `.cljc`), use clojure-mcp editing tools once the
  server is connected — not native edit/write — so edits go through its
  timestamp guard. Native tools are fine for EDN, JSON, and Markdown.
