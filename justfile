# Argentum Engine - Task Runner
# https://github.com/casey/just

# List available recipes
default:
    @just --list

# Build the project, excluding deprecated mtgish tests (explicit coverage commands still run them)
[group: 'build']
build:
    scripts/gradle-locked build -x :mtgish-tooling:test

# Run all tests except deprecated mtgish tests
[group: 'build']
test:
    scripts/gradle-locked test -x :mtgish-tooling:test

# Card scenarios now live in the per-era `:mtg-sets:<era>:tests` modules, which `:mtg-sets:scenarioTest`
# fans out to, so both are run here — same coverage as before the split.
# Run the engine's own tests plus every card scenario
[group: 'build']
test-rules:
    scripts/gradle-locked :rules-engine:test :mtg-sets:scenarioTest

# Run only the card scenario suite, or one era of it (e.g. just test-scenarios 2024)
[group: 'build']
test-scenarios ERA="":
    scripts/gradle-locked {{ if ERA == "" { ":mtg-sets:scenarioTest" } else { ":mtg-sets:" + ERA + ":tests:test" } }}

# Run tests for game-server only
[group: 'build']
test-server:
    scripts/gradle-locked :game-server:test

# Run tests for the AI module only (advisors, deckbuild/draft heuristics)
[group: 'build']
test-ai:
    scripts/gradle-locked :ai:test

# Run tests for gym only
[group: 'build']
test-gym:
    scripts/gradle-locked :gym:test

# Card definitions and their scenario tests are split across per-era modules so no single Kotlin
# compilation holds the whole corpus. Nobody has to remember which year a set shipped — ask.
#   just where MRD                 just where "Myr Incubator"
# Locate a set or card: which module holds its cards and its tests
[group: 'build']
where QUERY:
    scripts/where "{{QUERY}}"

# Tests live in several modules now — scripts/test-class finds the file and runs only its module's
# test task, which is also the fast path: just that module's compilation has to be up to date.
# Run a specific test class (e.g., just test-class CreatureStatsTest)
[group: 'build']
test-class CLASS *ARGS:
    scripts/test-class "{{CLASS}}" {{ARGS}}

# The agent loops' pre-PR gate: only the tests the branch's diff can break (CI runs the full suite)
# Run the narrow diff-based gate; --plan prints what it would run
[group: 'build']
loop-gate *ARGS:
    scripts/loop-gate {{ARGS}}

# Re-bless per-set card snapshot goldens after an intentional change (a loop passes --rebless to loop-gate instead) (review the diff: only your cards should move)
[group: 'build']
rebless-cards:
    scripts/gradle-locked :mtg-sets:test --tests "*CardDefinitionSnapshotTest" -DupdateSnapshots=true

# Regenerate docs/sdk-index.md — one line per sealed SDK type (name, fields, first KDoc sentence),
# grouped by family. SdkIndexTest fails when the checked-in index is stale.
[group: 'build']
sdk-index:
    scripts/gradle-locked :mtg-sdk:test --tests "*SdkIndexTest" -DupdateSdkIndex=true --rerun

# Fossil candidates are rarely-used types whose fields fit inside a same-family type, and engine lines
# that lower one SDK type 1:1 into another — heuristics to read, not verdicts. Read it in a set-loop's
# finishing PR; more than about one net new type per loop PR is a review flag.
# THE SDK TAIL — share of each sealed SDK family used by only 1–2 cards, plus fossil candidates
[group: 'build']
sdk-tail:
    scripts/gradle-locked :mtg-sdk:test --tests "*SdkTailReport" -DsdkTail=true --rerun
    @cat mtg-sdk/build/reports/sdk-tail.md

# List every token our cards create that has no set-scoped art, so it renders with generic
# stand-in art. Writes backlog/token-art-gaps.md with a suggested image path and a paste-ready
# TokenPrinting row per gap. Mostly pre-2001 sets, which have no Scryfall token set to sync.
[group: 'build']
token-art-gaps:
    scripts/gradle-locked :mtg-sets:tokenArtGaps

# Refresh mtg-sets/src/main/resources/tokens.json from Scryfall's token sets (t<code>). Hand-authored
# art belongs in a set's `tokenArt` (which wins over synced rows) — this file is regenerated wholesale.
[group: 'build']
token-art-sync:
    scripts/gradle-locked :mtg-sets:syncTokenArt

# Writes mtg-sets/src/main/resources/printing-catalog.jsonl: every paper printing of an implemented
# card the corpus doesn't author, so the deckbuilder's printing picker offers its art. Downloads
# Scryfall's Default Cards bulk (~80 MB, cached a day under ~/.cache/scryfall).
# Refresh the alternate-art printing catalog (Secret Lair, promos, showcase) — re-run after adding cards
[group: 'build']
sync-printing-catalog:
    #!/usr/bin/env bash
    set -euo pipefail
    dump="$HOME/.cache/scryfall/_bulk-default-cards.jsonl.gz"
    mkdir -p "$(dirname "$dump")"
    if [[ ! -f "$dump" || -n "$(find "$dump" -mtime +1)" ]]; then
        uri=$(curl -fsS -H 'User-Agent: argentum-engine/printing-catalog' -H 'Accept: application/json' \
            https://api.scryfall.com/bulk-data/default-cards \
            | python3 -c 'import sys, json; print(json.load(sys.stdin)["jsonl_download_uri"])')
        curl -fsS -H 'User-Agent: argentum-engine/printing-catalog' -o "$dump.tmp" "$uri"
        mv "$dump.tmp" "$dump"
    fi
    scripts/gradle-locked :mtg-sets:syncPrintingCatalogFromDump --args="$dump"

# CLASS options (all in :ai): AdvisorBenchmark   - AI advisor vs random, per-card timing
#                             GameBenchmark      - full AI-vs-AI games, sealed decks
#                             RandomActionBenchmark - raw engine throughput (see benchmark-random)
#                             SimulationThroughputBenchmark - AI-game process/simulate/projection rates
#                                                     and branching factor (see benchmark-throughput)
#                             StateCloneBenchmark   - GameState clone speed (uses -DbenchmarkIterations, not GAMES)
# Run an engine benchmark (e.g., just benchmark, just benchmark GameBenchmark 50)
[group: 'build']
benchmark CLASS="AdvisorBenchmark" GAMES="100":
    ./gradlew :ai:test --tests "*.{{CLASS}}" -Dbenchmark=true -DbenchmarkGames={{GAMES}}

# Run the random-action engine throughput benchmark on a set (e.g., just benchmark-random 200 BLB)
[group: 'build']
benchmark-random GAMES="100" SET="POR":
    ./gradlew :ai:test --tests "*.RandomActionBenchmark" -Dbenchmark=true -DbenchmarkGames={{GAMES}} -DbenchmarkSet={{SET}}

# Measure what a rollout evaluator can afford: process()/simulate()/projection rates
# and branching factor over real AI games (e.g., just benchmark-throughput 40 BLB).
# Baseline numbers live in docs/ai/baseline-metrics.md.
[group: 'build']
benchmark-throughput GAMES="20" SET="BLB":
    ./gradlew :ai:test --tests "*.SimulationThroughputBenchmark" -Dbenchmark=true -DbenchmarkGames={{GAMES}} -DbenchmarkSet={{SET}}

# Play two AI agents head-to-head over paired-swap games and report a win rate with a confidence
# interval (e.g., just arena v0 blb-advisors 1000). Agents: v0, current, production, blb-advisors,
# ons-advisors, v0-blind. 1000 games is the merge gate; 300 is directional; 100 is a smoke test.
# Results land in benchmarks/arena/, appended pair by pair as they finish — a killed run keeps
# them (`just arena-report DIR`). One game is capped at ARENA_GAME_TIMEOUT_SEC of wall clock
# (default 600, 0 = off); a capped game is a `timeout` draw and is not reproducible from its seed.
# How to read one: docs/ai/measurement.md.
[group: 'ai']
arena A B GAMES="300" SET="BLB" SEED="20260727" ARTIFACT_DIR="":
    scripts/gradle-locked :ai:test --tests "*.ArenaBenchmark" -Dbenchmark=true -Darena=true \
        -DarenaA={{A}} -DarenaB={{B}} -DarenaGames={{GAMES}} -DarenaSet={{SET}} -DarenaSeed={{SEED}} \
        -DarenaGameTimeoutSec=${ARENA_GAME_TIMEOUT_SEC:-600} \
        -Dargentum.ai.apprentice.dir={{ARTIFACT_DIR}}

# Deck strength of the synergy-aware sealed build: from each seeded pool, the Draftsim build with the
# pool's synergy reading vs the same build without it, played LIVE vs LIVE with seats swapped. Pools
# whose two builds come out identical are skipped (they can't differ). e.g. just arena-synergy-decks 200 BLB
[group: 'ai']
arena-synergy-decks GAMES="200" SET="BLB" SEED="20260727":
    scripts/gradle-locked :ai:test --tests "*.SynergyDeckBenchmark" -Dbenchmark=true -DarenaSynergyDecks=true \
        -DarenaGames={{GAMES}} -DarenaSet={{SET}} -DarenaSeed={{SEED}} \
        -DarenaGameTimeoutSec=${ARENA_GAME_TIMEOUT_SEC:-600}

# How many colours the AI's limited builds run: PODS eight-seat AI drafts and PODS*8 sealed pools of
# SET, built by the AI's deckbuilder, read for identity / main / splash colour counts. No games played.
# e.g. just deck-colours 10 FRA
[group: 'ai']
deck-colours PODS="10" SET="FRA" SEED="20261102":
    scripts/gradle-locked :ai:test --tests "*.DeckColourBenchmark" -Dbenchmark=true -DdeckColours=true \
        -DdeckColourPods={{PODS}} -DdeckColourSet={{SET}} -DdeckColourSeed={{SEED}}

# Rebuild the summary of an arena or arena-pod run from its results directory (or results.csv) —
# the way to read a run that was killed or never finished. A partial report says PARTIAL up top.
[group: 'ai']
arena-report DIR:
    scripts/gradle-locked :ai:test --tests "*.ArenaBenchmark" -Dbenchmark=true \
        -DarenaReport="$(cd "{{invocation_directory()}}" && realpath "{{DIR}}")"

# Play AI-vs-AI games with sealed decks from random sets (a different set per seat) and write one
# readable log per game — board, hand, every action, and what was on offer when the AI passed.
# For reading where the AI misplays; logs land in ai/build/game-logs/. AGENT defaults to `live`
# (AiProfile.LIVE, what real players face), so the logs don't resurface misplays it already fixes.
# SEATS > 2 plays a Free-for-All game, e.g. `just ai-game-logs 1 20261013 live 4`. ATTACK picks its
# attack rule (case-insensitive): LEFT (default — the FFA lobby's non-Commander rule, CR 803.1a), RIGHT
# (CR 803.1b), or MULTIPLE / ALL (attack any opponent, CR 802), e.g. `just ai-game-logs 1 20261013 live 4 all`.
[group: 'ai']
ai-game-logs GAMES="24" SEED="20261009" AGENT="live" SEATS="2" ATTACK="LEFT":
    rm -rf ai/build/game-logs
    scripts/gradle-locked :ai:test --tests "*.GameLogBenchmark" -Dbenchmark=true -DgameLog=true \
        -DgameLogGames={{GAMES}} -DgameLogSeed={{SEED}} -DgameLogAgent={{AGENT}} -DgameLogSeats={{SEATS}} \
        -DgameLogAttackMode={{ATTACK}} -DgameLogDir={{justfile_directory()}}/ai/build/game-logs

# DIR comes from `scripts/fetch-ai-games --out DIR` (needs WINGEDSHEEP_ADMIN_PASSWORD). Logs use the
# `ai-game-logs` format with full information and the AI seats marked; a replay current code no
# longer reproduces is cut at the divergence and flagged at the top. See the `ai-game-review` skill.
# Re-simulate the server replays in DIR into readable <gameId>.log files beside them
[group: 'ai']
ai-replay-logs DIR:
    scripts/gradle-locked :game-server:test --tests "*.ReplayLogExport" -Dbenchmark=true -DreplayLog=true \
        -DreplayLogDir="$(cd "{{DIR}}" && pwd)"

# Which cards can't the AI read? Runs the AI's static card readers (target polarity, card intent,
# combat reach, end-of-turn timing, escalate pickers) over every card in the corpus and groups what
# they miss by SDK effect type. Writes ai/build/reports/ai-reading-audit/{report.md,summary.tsv,cards.tsv}.
# How to read it: docs/ai/reading-audit.md.
[group: 'ai']
ai-reading-audit:
    scripts/gradle-locked :ai:test --tests "*.AiReadingAuditBenchmark" -Dbenchmark=true -DaiReadingAudit=true \
        -DaiReadingAuditDir={{justfile_directory()}}/ai/build/reports/ai-reading-audit

# How the engine AI covers specific cards: what its readers understand, its draft pick rating and
# where that comes from (flags a card no table rates, so the AI guesses from the effect heuristic),
# its board value in play, and what it thinks the card is for. Separate names with "|":
#   just ai-card "Serra Angel|Icy Manipulator"
[group: 'ai']
ai-card NAMES:
    scripts/gradle-locked :ai:test --tests "*.AiCardReport" --rerun -q -DaiCard="{{NAMES}}" \
        -DaiCardOut={{justfile_directory()}}/ai/build/reports/ai-card.txt
    @cat {{justfile_directory()}}/ai/build/reports/ai-card.txt

# Re-bless the AI card-reading ratchet's baseline (ai/src/test/resources/ai-reading-baseline.tsv) to
# record a card that brings an effect type the AI can't read yet. Coverage gains need no re-bless in a
# PR: the ai-reading-baseline workflow locks them in on main after merge.
# AiReadingRatchetTest (in :ai:test) fails when it is behind; docs/ai/reading-audit.md, "The ratchet".
[group: 'ai']
ai-reading-baseline:
    scripts/gradle-locked :ai:test --tests "*.AiReadingRatchetTest" --rerun \
        -DaiReadingBaseline={{justfile_directory()}}/ai/src/test/resources/ai-reading-baseline.tsv

# Refresh the vendored Draftsim pick-rating tables (ai/src/main/resources/draftai/) from Draftsim's
# current draft-app bundle. MODE=check diffs without writing; MODE=write regenerates. BUNDLE takes a
# saved index-*.js or HAR instead of fetching https://draftsim.com/draft/. First-party tables are
# never written — see scripts/draftsim/README.md.
[group: 'ai']
draftsim-refresh MODE="check" BUNDLE="":
    #!/usr/bin/env bash
    set -euo pipefail
    work="$(mktemp -d)"
    trap 'rm -rf "$work"' EXIT
    bundle="{{BUNDLE}}"
    if [ -z "$bundle" ]; then
        js="$(curl -fsSL https://draftsim.com/draft/ | grep -oE '/draft-app/dist/assets/index-[A-Za-z0-9_-]+\.js' | head -1)"
        [ -n "$js" ] || { echo "no index-*.js on https://draftsim.com/draft/ -- page layout changed?" >&2; exit 1; }
        bundle="$work/$(basename "$js")"
        curl -fsSL -o "$bundle" "https://draftsim.com$js"
    fi
    python3 -I scripts/draftsim/extract_from_bundle.py "$bundle" "$work/extract"
    case "{{MODE}}" in
        check) python3 -I scripts/draftsim/import_draftsim_sets.py "$work/extract" --check ;;
        write) python3 -I scripts/draftsim/import_draftsim_sets.py "$work/extract" ;;
        *) echo "MODE must be check or write" >&2; exit 2 ;;
    esac

# ECL apprentice promotion ladder. Artifacts are installed outside the repository and selected with
# -Dargentum.ai.apprentice.dir; missing or invalid files safely use the production evaluator.
[group: 'ai']
arena-ecl-smoke ARTIFACT_DIR GAMES="100" SEED="20260801":
    just arena ecl-apprentice production {{GAMES}} ECL {{SEED}} {{ARTIFACT_DIR}}

[group: 'ai']
arena-ecl-directional ARTIFACT_DIR GAMES="300" SEED="20260801":
    just arena ecl-apprentice production {{GAMES}} ECL {{SEED}} {{ARTIFACT_DIR}}

# Fit the dependency-free linear apprentice from a pairwise-example JSON file.
[group: 'ai']
train-ecl-apprentice EXAMPLES OUTPUT:
    python3 scripts/train_ecl_apprentice.py {{EXAMPLES}} {{OUTPUT}}

# Collect clean ECL games. Failed/recovered games are quarantined and never appended.
[group: 'ai']
collect-ecl-training OUTPUT GAMES="100" SEED="20260801" RUN_ID="ecl-{{SEED}}":
    scripts/gradle-locked :ai:test --tests "*.EclTrainingBenchmark" -Dbenchmark=true -DeclCollect=true \
        -DeclCollectGames={{GAMES}} -DeclCollectSeed={{SEED}} -DeclCollectOutput={{OUTPUT}} \
        -DeclCollectBaseDir={{justfile_directory()}} -DeclCollectRunId={{RUN_ID}}

# Play the rollout evaluator against itself at 4 / 8 / 16 / 32 playouts per decision. Same claim as
# arena-budget-scaling one level down: strength must never FALL with more playouts, or the search is
# generating noise. Measured: it rises to ~8 and then plateaus, which is why NORMAL_PLAYOUTS is 16.
# Also how you afford a rollout arena at all — a rollout game is ~50x a v0 game.
# Pick rungs far apart: 4-vs-8 is below this harness's resolution (see docs/ai/measurement.md).
[group: 'ai']
arena-rollout-scaling A="v0-rollout-4" B="v0-rollout-32" GAMES="100" SET="BLB" SEED="20260727":
    just arena {{A}} {{B}} {{GAMES}} {{SET}} {{SEED}}

# Run the 66-puzzle tactical suite (11 categories x 6). Seconds, not minutes: the arena says *that*
# the AI regressed, a puzzle category says *what*. The gate is "the failing set equals
# KNOWN_FAILURES", so an unexpected fix fails the test too. Baseline: docs/ai/baseline-metrics.md.
[group: 'ai']
arena-puzzles:
    scripts/gradle-locked :ai:test --tests "*.PuzzleSuiteTest"

# Same 66 puzzles across AI profiles (v0, production) with a side-by-side per-category table.
[group: 'ai']
arena-puzzles-compare:
    scripts/gradle-locked :ai:test --tests "*.PuzzleComparisonBenchmark" -Dbenchmark=true

# Play one agent against a field of another at a multiplayer table and report a win share with a
# confidence interval (e.g. just arena-pod ffa3 current v0-blind 300). Tables: ffa3, ffa4, 2hg.
# NOTE the null hypothesis is 1/teams — 33% at ffa3, 25% at ffa4, 50% at 2hg — not 50% everywhere.
# Results land in benchmarks/arena/. How to read one: docs/ai/measurement.md.
[group: 'ai']
arena-pod TABLE A B GAMES="300" SET="BLB" SEED="20260727":
    scripts/gradle-locked :ai:test --tests "*.ArenaBenchmark" -Dbenchmark=true -DarenaPod=true \
        -DarenaTable={{TABLE}} -DarenaA={{A}} -DarenaB={{B}} -DarenaGames={{GAMES}} \
        -DarenaSet={{SET}} -DarenaSeed={{SEED}} -DarenaGameTimeoutSec=${ARENA_GAME_TIMEOUT_SEC:-600}

# Run every agent in ai/src/test/resources/arena/gauntlet.json against every other and print the
# full pairwise matrix plus Bradley-Terry Elo. The matrix is the deliverable — MTG agents are
# frequently non-transitive, and a single rating erases exactly that.
[group: 'ai']
arena-gauntlet GAMES="200" SET="BLB" SEED="20260727":
    scripts/gradle-locked :ai:test --tests "*.ArenaBenchmark" -Dbenchmark=true -DarenaGauntlet=true \
        -DarenaGames={{GAMES}} -DarenaSet={{SET}} -DarenaSeed={{SEED}} \
        -DarenaGameTimeoutSec=${ARENA_GAME_TIMEOUT_SEC:-600}

# Play the same agent against itself at 100 / 1000 / 3000 ms of decision budget. Strength must be
# MONOTONE in the budget; if it isn't, the search is generating noise and the fix is a better leaf
# evaluator (phases 6 and 9), not more samples. Runs four matchups, so budget 4x GAMES.
[group: 'ai']
arena-budget-scaling GAMES="300" SET="BLB" SEED="20260727":
    scripts/gradle-locked :ai:test --tests "*.ArenaBudgetScalingTest" -Dbenchmark=true \
        -DarenaBudgetScaling=true -DarenaGames={{GAMES}} -DarenaSet={{SET}} -DarenaSeed={{SEED}}

# Clean build artifacts
[group: 'build']
clean:
    ./gradlew clean

# Cache retention governs the shared Gradle user home, so Gradle refuses to let a project set it —
# it has to be a machine-level opt-in. Without it nothing ever expires build-cache entries from
# branches merged weeks ago; the local cache had reached 19 GB.
# Install the Gradle cache-retention init script into ~/.gradle/init.d
[group: 'env']
install-gradle-init:
    @mkdir -p ~/.gradle/init.d
    cp gradle/init.d/argentum-cache-retention.init.gradle.kts ~/.gradle/init.d/
    @echo "Installed ~/.gradle/init.d/argentum-cache-retention.init.gradle.kts (applies to every Gradle build on this machine)."

# Skips the current worktree, anything whose sources changed within DAYS, anything a running
# java/gradle process references, and refuses to run at all while a gradle-locked slot is held.
#   just prune-worktrees                 # what would go, 7-day threshold
#   just prune-worktrees 14 --apply      # delete it
# Reclaim disk from build/ + .gradle/ in stale worktrees (DRY RUN unless --apply)
[group: 'env']
prune-worktrees DAYS="7" *ARGS:
    scripts/prune-worktree-builds.sh --days {{DAYS}} {{ARGS}}

# Removes a worktree only when it has been idle for --hours (1), its HEAD is in origin/main or a merged PR, it has no
# uncommitted or untracked change, and no running java/gradle process references it. Branches stay.
#   just remove-merged-worktrees            # what would go, and why the rest stay
#   just remove-merged-worktrees --apply           # remove them (idle 1h+; --hours N to widen)
# Remove worktrees whose work already landed (DRY RUN unless --apply)
[group: 'env']
remove-merged-worktrees *ARGS:
    scripts/remove-merged-worktrees.sh {{ARGS}}

# `org.gradle.daemon.idletimeout` covers only the Gradle daemon; the Kotlin compile daemon is a
# separate 6g JVM that outlives it. Reaps idle, orphaned (worktree deleted) and sick (GC-thrashing)
# daemons; scripts/gradle-locked runs it automatically. Never touches kotlin-lsp.
#   just kill-daemons                    # what would be reaped, 60-minute threshold
#   just kill-daemons 30 --apply         # kill anything idle for 30m+
# Reap idle, orphaned or GC-thrashing Kotlin/Gradle daemons (DRY RUN unless --apply)
[group: 'env']
kill-daemons MIN_AGE="60" *ARGS:
    scripts/kill-stale-daemons.sh --min-age {{MIN_AGE}} {{ARGS}}

# Format and check code, excluding deprecated mtgish tests
[group: 'build']
check:
    scripts/gradle-locked check -x :mtgish-tooling:test

# What every agent loop is doing now, its last result, and its open PR (--all for older loops)
[group: 'ai']
loops *ARGS:
    scripts/loop-status {{ARGS}}

# Live dashboard for a running loop (set code, commander or assay); s = stop after the current job
[group: 'ai']
loop-watch NAME:
    scripts/loop-tui --name "{{NAME}}"

# Waits out subscription usage limits; stop with `touch .claude/loop-runs/<code>.stop`.
# Implement a set: set-loop ecl sonnet|opus|astra|codex:<model-id>|pick; no args shows help
[group: 'ai']
set-loop CODE="" MODEL="" PRIORITY="":
    scripts/set-loop "{{CODE}}" "{{MODEL}}" "{{PRIORITY}}"

# Waits out subscription usage limits; stop with `touch .claude/loop-runs/commander.stop`.
# Make EDHREC's top Commander decks playable, one deck at a time: commander-loop [model] [top]
[group: 'ai']
commander-loop MODEL="" TOP="":
    scripts/commander-loop "{{MODEL}}" "{{TOP}}"

# Guided setup: check tools, pick a set or paste a decklist, pick Claude Code/Codex + model, and go
[group: 'ai']
contribute:
    scripts/contribute

# Waits out subscription usage limits; stop with `touch .claude/loop-runs/cards-<list>.stop`.
# --local: test + commit each unit on one local branch (no PRs) so you open a single PR at the end.
# Implement the missing cards of a card list or decklist: card-loop <list-file> [model] [--local]
[group: 'ai']
[no-cd]
card-loop *ARGS:
    {{justfile_directory()}}/scripts/card-loop {{ARGS}}

# Which cards of a card list or decklist are implemented and which are missing: card-list-status <list-file>
[group: 'build']
[no-cd]
card-list-status *ARGS:
    {{justfile_directory()}}/scripts/card-list-status {{ARGS}}

# Rank the cards EDHREC's top Commander decks run that we lack, in deck-completion order
[group: 'build']
commander-staples *ARGS:
    scripts/commander-staples {{ARGS}}

# Waits out subscription usage limits; stop with `touch .claude/loop-runs/assay.stop`.
# Widen Assay's grammar, one band per PR, over text the engine already expresses: assay-loop [model] [focus]
[group: 'ai']
assay-loop MODEL="" FOCUS="":
    scripts/assay-loop "{{MODEL}}" "{{FOCUS}}"

# Waits out subscription usage limits; stop with `touch .claude/loop-runs/ai-reading.stop`.
# Teach the AI to read the effect types `ai-reading-audit` flags, one group per PR: ai-reading-loop [model] [focus]
[group: 'ai']
ai-reading-loop MODEL="" FOCUS="":
    scripts/ai-reading-loop "{{MODEL}}" "{{FOCUS}}"

# Report implemented vs missing cards for a set (e.g., just card-status --set BLB --list)
[group: 'build']
card-status *ARGS:
    scripts/card-status {{ARGS}}

# DEPRECATED — the coverage* recipes below drive the legacy :mtgish-tooling pipeline, which Argentum
# Assay replaced (see the assay* recipes). Kept runnable for reference; nothing depends on them.
# Build the Kotlin coverage tooling once so the recipes below can call its CLI (fast no-op when
# up to date). The bridge + lenses live in the :mtgish-tooling module (Kotlin port of the mtgish spike).
_coverage-tool:
    @./gradlew -q --console=plain :mtgish-tooling:installDist

# Predict engine coverage via the mtgish bridge — which missing cards are free vs blocked.
# Whole set:   just coverage --set TMP            (implemented / FREE / blocked + leaderboard)
#              just coverage --set TMP --free     (also list the free-to-implement cards)
#              just coverage --set TMP --blocked  (also list blocked cards + reasons)
# One card:    just coverage --card "Shivan Dragon"
# Trust check: just coverage --calibrate POR      (implemented cards must classify coverable)
[group: 'build']
coverage *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling probe {{ARGS}}

# Interactive coverage dashboard (TUI) — navigate every set's implemented / free-to-add / blocked
# breakdown + feature leaderboard, drill into the card list and per-card capability verdict, and
# press `c` for the cross-set "what engine work unlocks the most cards everywhere" ranking.
#   just coverage-dashboard            # lazy — sets analyze as you visit them
#   just coverage-dashboard --scan     # analyze every set up front (fills all +N counts + global total)
#   ↑↓ navigate · → drill in · ← back · tab Kotlin/capabilities · / filter · s sort · f scan-all · q quit
[group: 'build']
coverage-dashboard *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling dashboard {{ARGS}}

# Cross-set capability index, non-interactively — the same ranking as the dashboard's `c` view
# ("what engine work unlocks the most cards everywhere"), printed as a plain table so it can be
# piped, diffed, or pasted into a backlog doc. Use the TUI when you want to DRILL into the cards.
#   just coverage-cross              # every capability, ranked by blocked cards it would unlock
#   just coverage-cross --top 50     # just the head of the ranking
[group: 'build']
coverage-cross *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling dashboard --cross {{ARGS}}

# Generation fidelity — could we AUTO-AUTHOR a card from mtgish? Diffs the bridge's output
# against each card's compiled golden snapshot, tiering AUTO / SCAFFOLD / MISS.
# Whole set:  just coverage-fidelity --set POR
#             just coverage-fidelity --set POR --list SCAFFOLD
# Cross-set:  just coverage-fidelity --all          (generalization table — bridge applied unchanged)
# One card:   just coverage-fidelity --emit "Shivan Dragon"   (prints generated cardDef DSL)
[group: 'build']
coverage-fidelity *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling fidelity {{ARGS}}

# Auto-gen gap: of a set's UNIMPLEMENTED cards, how many could the bridge draft now?
#   just coverage-gaps --set TMP                 # AUTOGEN / SCAFFOLD / BLOCKED + leaderboard
#   just coverage-gaps --set TMP --list AUTOGEN  # list the draftable cards
[group: 'build']
coverage-gaps *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling autogen --gaps {{ARGS}}

# Generate draft .kt files for a set's AUTOGEN-predicted missing cards into a STAGING dir.
# DRAFTS ONLY — they must compile + pass a scenario test + be reviewed before use.
#   just coverage-generate --set TMP             # -> mtgish-tooling/generated/tmp/
[group: 'build']
coverage-generate *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling autogen --write {{ARGS}}

# Replace a set's real card sources with mtgish-generated files, including scaffold files for
# structures the emitter deliberately declines to auto-author. Intended for calibrated set refreshes.
#   just coverage-refresh-set POR                   # all cards (whole renders + scaffolds)
#   just coverage-refresh-set POR --complete-only   # only confidently-whole renders; skip scaffolds
[group: 'build']
coverage-refresh-set SET *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling autogen --write-all --set {{SET}} {{ARGS}}

# Relocate misplaced canonicals: for every card in SET whose earliest real printing is a DIFFERENT
# set, emit the canonical card(...) into that earlier set's cards/ package (with its own metadata),
# so SET can safely carry only Printing(...) rows. New earlier sets still need an MtgSet object +
# MtgSetCatalog entry. DRAFTS — compile + scenario-test + review before relying on them.
#   just coverage-relocate POR
[group: 'build']
coverage-relocate SET: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling autogen --relocate --set {{SET}}

# COMPILE-VERIFICATION GATE — the real proof that AUTO cards are emittable, not just predicted.
# Emits every whole-renderable card of a set into an isolated Gradle source set, COMPILES them,
# serialises each via the same CardExporter the golden snapshots use, then gameplay-tree diffs vs
# golden. PASS = every emitted card compiles and matches golden (0 mismatch); also reports how
# many of the set it auto-emits. Portal: 184/184 emitted & verified, 0 mismatch.
#   just coverage-verify --set POR
[group: 'build']
coverage-verify SET="POR": _coverage-tool
    ./gradlew :mtg-sets:verifyGeneratedCards -Pset={{SET}} --console=plain --rerun-tasks
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling fidelity --gate {{SET}}

# Vendored emitter-regression fixtures — a small committed slice of the mtgish IR + Scryfall metadata
# for the calibrated sets, plus a golden of the emitter's output. The in-suite EmitterGoldenTest
# re-emits from the slice and diffs the golden (hermetic — no IR download, no Gradle compile, runs in
# `just test`), so a bridge/handler change that silently alters a card fails fast with the exact card.
#   just coverage-fixtures POR            # refresh slice + golden from real data (needs IR + cache)
#   just coverage-fixtures --rebless      # re-render golden from committed slices (intentional emitter change)
[group: 'build']
coverage-fixtures *ARGS: _coverage-tool
    @mtgish-tooling/build/install/mtgish-tooling/bin/mtgish-tooling fixtures {{ARGS}}

# Full emitter regression in one target: the fast hermetic golden test, then the compile + gameplay-
# tree GATE for every set currently at 0-mismatch. Add a set to the loop once `coverage-verify <SET>`
# passes it clean.
[group: 'build']
coverage-verify-all: _coverage-tool
    #!/usr/bin/env bash
    set -euo pipefail
    echo "== emitter golden (hermetic, all committed fixtures) =="
    ./gradlew :mtgish-tooling:test --tests "*EmitterGoldenTest" --console=plain
    for s in POR ISD; do
        echo "== coverage-verify $s (compile + gameplay-tree gate) =="
        just coverage-verify "$s"
    done

# Build the Argentum Assay CLI once so the recipes below can call it (fast no-op when up to date).
# Assay is the first-party Oracle-text parser (docs/oracle-assay.md); it depends on :mtg-sdk (and :mtg-sdk-tooling) only.
_assay-tool:
    @scripts/gradle-locked -q --console=plain :oracle-assay:installDist

# Argentum Assay CLI passthrough — parse / explain / gate / report / corpus.
#   just assay parse "Serra Angel"        normalized lines + the SDK model each parses to
#   just assay explain "Wall of Omens"    the same, with a caret on the token a decline died on
#   just assay corpus --refresh           re-download the Scryfall Oracle bulk (~24 MB, cached 7d)
[group: 'build']
assay *ARGS: _assay-tool
    @oracle-assay/build/install/oracle-assay/bin/oracle-assay {{ARGS}}

# TOUCHSTONE GATE — print(parse(normalize(t))) == normalize(t) over every Oracle text in the bulk.
# Fails (exit 1) on ambiguity, print mismatch, or non-invertible normalization. Declines are NOT
# failures: they are the coverage number and the ranked backlog.
#   just assay-gate                 whole corpus
#   just assay-gate --limit 2000    fast smoke run
#   just assay-gate --set POR       one set
[group: 'build']
assay-gate *ARGS: _assay-tool
    @oracle-assay/build/install/oracle-assay/bin/oracle-assay gate {{ARGS}}

# The fineness report — the same numbers as the gate, always exit 0, for reading rather than gating.
# The bottom table ("top declines, ranked by cards blocked") is a continuously-updated SDK gap
# report: a card that cannot be expressed does not parse, and the decline names the gap.
#   just assay-report --top 40
[group: 'build']
assay-report *ARGS: _assay-tool
    @oracle-assay/build/install/oracle-assay/bin/oracle-assay report {{ARGS}}

# DIFFERENTIAL GATE — Assay's reading of a card against the definition a human wrote from the same
# text, using the committed card goldens as the semantic oracle. This is the gate the touchstone
# structurally cannot be: it catches readings that are reversible but mean the wrong thing.
# Fails (exit 1) only on a golden that will not decode. A DIVERGENT row is a finding to classify as
# parser bug / card bug / known fold — read every one.
#   just assay-differential              whole hand-written corpus
#   just assay-differential --set POR    one set's goldens
#   just assay-differential --top 200    show more divergences
[group: 'build']
assay-differential *ARGS: _assay-tool
    @oracle-assay/build/install/oracle-assay/bin/oracle-assay differential {{ARGS}}

# THE EXPLORER — all of the above in a browser, against the grammar on this classpath rather than a
# snapshot of it. Serves on loopback and opens a tab; Ctrl-C to stop. The corpus sweep runs in the
# background, so the live parser and the rule tree are usable before the numbers land.
#   just assay-explore                   http://127.0.0.1:7345
#   just assay-explore --port 0          pick any free port
#   just assay-explore --no-open         don't open a browser
[group: 'dev']
assay-explore *ARGS: _assay-tool
    @oracle-assay/build/install/oracle-assay/bin/oracle-assay explore {{ARGS}}

# THE VERDICT LEDGER — one sorted line per card: read whole, or the decline that stopped it.
# Two readers, and both matter. `game-server` serves it as the "Assay reads this card" badge on the
# Set Completion view (production has no Scryfall cache, so the answer has to be baked); and `git
# diff` reads it as the regression check the corpus totals can't give you — a card that moves out of
# `whole` is a rule that broke, visible per card instead of hidden in a total that went up.
# Re-bless it deliberately, in its own commit, after a grammar change:
#   just assay-bake                      -> game-server/src/main/resources/coverage/assay-verdicts.json
#   just assay-bake --refresh            re-download the Scryfall bulk first
#   just assay-bake --out /tmp/l.json    somewhere else (a smoke run; don't commit it)
[group: 'dev']
assay-bake *ARGS: _assay-tool
    @oracle-assay/build/install/oracle-assay/bin/oracle-assay bake {{ARGS}}

# Verify backlog/sets/*/cards.md headers match actual [x] / [x]+[ ] counts
[group: 'build']
check-backlog:
    scripts/check-card-counts.py --check

# Rewrite backlog/sets/*/cards.md headers to match actual [x] / [x]+[ ] counts
[group: 'build']
fix-backlog:
    scripts/check-card-counts.py --fix

# Verify every backlog [ ] entry is genuinely unimplemented (cross-checks Kotlin sources)
[group: 'build']
check-backlog-implementations:
    scripts/check-backlog-implementations.py --check

# Tick [x] for backlog entries that already have a CardDefinition or Printing
[group: 'build']
fix-backlog-implementations:
    scripts/check-backlog-implementations.py --fix
    scripts/check-card-counts.py --fix

# Validate a single card's printings against Scryfall: canonical must live in the
# card's earliest real-expansion printing; every other scaffolded printing must
# have a reprint row. Strict — if the earliest set isn't scaffolded, that's drift.
[group: 'build']
check-card-printing CARD:
    scripts/check-card-printing.py "{{CARD}}"

# THE ASSAY-READY WORKLIST — the cards Argentum Assay reads whole that this set has not authored,
# split by where the work lands: author here / author in the earlier set + a row here / row only /
# basic land. The split is the point: `assayReady` counts a card as done when it appears in the
# set's cards + basicLands + printings, so a missing reprint row badges a card exactly like a
# missing canonical does, and a sweep that only authors canonicals leaves half the badge behind.
# Needs a baked ledger (`just assay-bake`). The `assay-ready-sweep` skill drives the whole job.
#   just assay-ready MH2                 the split, as a table
#   just assay-ready MH2 --names         ... and every card name under its bucket
#   just assay-ready MH2 --tail          ... and the Printing rows owed in OTHER sets
#   just assay-ready MH2 --json          machine-readable, for generating agent briefs
[group: 'build']
assay-ready SET *ARGS:
    scripts/assay-ready.py --set {{SET}} {{ARGS}}

# Start the game server (loads .env if present)
[group: 'dev']
server:
    @if [ -f .env ]; then set -a && . ./.env && set +a; fi && ./gradlew :game-server:bootRun --args='--spring.profiles.active=local'

# Accounts need Postgres: a container on port 5433, created on first use and kept between runs. No
# mail is configured, so the login modal offers "Sign in now" instead of emailing a link.
#
# Start the game server with accounts on (login, profile, stats, friends)
[group: 'dev']
server-accounts PORT="8080":
    #!/usr/bin/env bash
    set -euo pipefail
    if [ -f .env ]; then set -a; . ./.env; set +a; fi
    # Named for the PostgreSQL major: a 16 data directory can't be opened by 19, and from 18 on the
    # image's volume is /var/lib/postgresql. An older argentum-accounts-db container (16) is only
    # stopped, to free port 5433; remove it and its argentum_accounts_db volume by hand once you
    # don't need the data.
    db=argentum-accounts-db-19
    if ! docker container inspect "$db" >/dev/null 2>&1; then
      if docker container inspect argentum-accounts-db >/dev/null 2>&1; then docker stop argentum-accounts-db >/dev/null; fi
      docker run -d --name "$db" -e POSTGRES_DB=argentum -e POSTGRES_USER=argentum \
        -e POSTGRES_PASSWORD=argentum -p 5433:5432 -v argentum_accounts_db_19:/var/lib/postgresql \
        postgres:19-alpine >/dev/null
    else
      docker start "$db" >/dev/null
    fi
    until docker exec "$db" pg_isready -U argentum >/dev/null 2>&1; do sleep 1; done
    ACCOUNTS_ENABLED=true ACCOUNTS_AUTOCONFIG_EXCLUDE= \
      ACCOUNTS_DB_URL=jdbc:postgresql://localhost:5433/argentum ACCOUNTS_DB_USER=argentum ACCOUNTS_DB_PASSWORD=argentum \
      MAIL_USERNAME= GAME_DEV_ENDPOINTS_ENABLED=true \
      ./gradlew :game-server:bootRun --args="--spring.profiles.active=local --server.port={{PORT}}"

# Start the game server and web client together
[group: 'dev']
dev:
    #!/usr/bin/env bash
    set -euo pipefail
    just server &
    server_pid=$!
    just client &
    client_pid=$!
    trap 'kill "$server_pid" "$client_pid" 2>/dev/null || true; wait "$server_pid" "$client_pid" 2>/dev/null || true' EXIT INT TERM
    wait "$server_pid" "$client_pid"

# This worktree's server (dev endpoints on) and client on their own ports, for a manual UI check
# alongside other checkouts. Occupied ports fail rather than silently showing another checkout's app.
[group: 'dev']
ui-dev SERVER_PORT CLIENT_PORT:
    #!/usr/bin/env bash
    set -euo pipefail
    GAME_DEV_ENDPOINTS_ENABLED=true scripts/gradle-locked :game-server:bootRun \
      --args='--spring.profiles.active=local --server.port={{SERVER_PORT}}' &
    server_pid=$!
    (cd web-client && GAME_SERVER_URL=http://localhost:{{SERVER_PORT}} npm run dev -- --port {{CLIENT_PORT}} --strictPort) &
    client_pid=$!
    trap 'kill "$server_pid" "$client_pid" 2>/dev/null || true; wait "$server_pid" "$client_pid" 2>/dev/null || true' EXIT INT TERM
    wait "$server_pid" "$client_pid"

# Start the game server with Onslaught set enabled
[group: 'dev']
server-ons:
    @if [ -f .env ]; then set -a && . ./.env && set +a; fi && GAME_SETS_ONSLAUGHT_ENABLED=true ./gradlew :game-server:bootRun --args='--spring.profiles.active=local'

# Start the gym HTTP server on port 8081 (for RL / MCTS training loops)
[group: 'dev']
gym-server:
    ./gradlew :gym-server:bootRun

# Run gym-server tests
[group: 'build']
test-gym-server:
    scripts/gradle-locked :gym-server:test

# Run gym-trainer tests (MCTS + self-play)
[group: 'build']
test-gym-trainer:
    scripts/gradle-locked :gym-trainer:test

# Start the web client in dev mode
[group: 'dev']
client:
    cd web-client && npm run dev

# Install web client dependencies
[group: 'dev']
client-install:
    cd web-client && npm install

# Build the web client for production
[group: 'dev']
client-build:
    cd web-client && npm run build

# Type check the web client
[group: 'dev']
client-typecheck:
    cd web-client && npm run typecheck

# Recompile the card search language (:mtg-search) to JavaScript into web-client/src/generated/mtg-search.
# The web-client runs that copy, so commit it with any change to mtg-search; `:mtg-search:test` fails when stale.
[group: 'build']
search-js:
    scripts/gradle-locked :mtg-search:syncWebClientSearch

# Initialize local environment (copy .env.example to .env)
[group: 'env']
init:
    @if [ -f .env ]; then echo ".env already exists, skipping"; else cp .env.example .env && echo "Created .env from .env.example"; fi

# Start local Docker services (Redis)
[group: 'env']
docker-up:
    docker compose -f docker-compose.local.yml up -d

# Stop local Docker services
[group: 'env']
docker-down:
    docker compose -f docker-compose.local.yml down

# View Docker logs
[group: 'env']
docker-logs:
    docker compose -f docker-compose.local.yml logs -f

# Clear Redis data
[group: 'env']
redis-clear:
    docker exec $(docker ps -q -f ancestor=redis:8-alpine) redis-cli FLUSHALL

# Start Ollama natively (GPU-accelerated, recommended for macOS)
[group: 'ai']
ollama-up:
    @echo "Starting Ollama natively (with GPU)..."
    @if ! command -v ollama &>/dev/null; then echo "Ollama not installed. Run: brew install ollama"; exit 1; fi
    ollama serve &
    @sleep 1
    @echo "Ollama running at http://localhost:11434"

# Stop native Ollama
[group: 'ai']
ollama-down:
    @pkill ollama || echo "Ollama is not running"

# Start Ollama via Docker (CPU only — no GPU on macOS Docker)
[group: 'ai']
ollama-docker-up:
    docker compose -f docker-compose.local.yml --profile ai up -d ollama

# Stop Ollama Docker container
[group: 'ai']
ollama-docker-down:
    docker compose -f docker-compose.local.yml --profile ai stop ollama

# Pull a model into Ollama (e.g., just ollama-pull qwen3:14b)
[group: 'ai']
ollama-pull MODEL:
    ollama pull {{MODEL}}

# List models available in Ollama
[group: 'ai']
ollama-models:
    ollama list

# Run all E2E browser tests
[group: 'e2e']
e2e:
    cd e2e-scenarios && npm run test

# Run E2E tests with Playwright UI
[group: 'e2e']
e2e-ui:
    cd e2e-scenarios && npm run test:ui

# Run E2E tests with visible browser
[group: 'e2e']
e2e-headed:
    cd e2e-scenarios && npm run test:headed

# Run only general E2E tests (combat, tournaments)
[group: 'e2e']
e2e-general:
    cd e2e-scenarios && npm run test:general

# Run only Portal set E2E tests
[group: 'e2e']
e2e-portal:
    cd e2e-scenarios && npm run test:portal

# Run only Onslaught set E2E tests
[group: 'e2e']
e2e-onslaught:
    cd e2e-scenarios && npm run test:onslaught

# Run E2E card tests (excludes tournament tests)
[group: 'e2e']
e2e-cards:
    cd e2e-scenarios && npx playwright test --grep-invert /Tournament/

# Run E2E tests and open HTML report with screenshots
[group: 'e2e']
e2e-report:
    cd e2e-scenarios && npx playwright test --reporter=html && npx playwright show-report

# Install E2E test dependencies
[group: 'e2e']
e2e-install:
    cd e2e-scenarios && npm install

# Install Playwright browser binaries (one-time, after e2e-install)
[group: 'e2e']
e2e-install-browsers:
    cd e2e-scenarios && npx playwright install chromium

# Run a specific E2E test by path or grep pattern (e.g., just e2e-test sparksmith)
[group: 'e2e']
e2e-test PATTERN:
    cd e2e-scenarios && npx playwright test {{PATTERN}}

# Run E2E tests under the Playwright Inspector (step through, inspect selectors)
[group: 'e2e']
e2e-debug PATTERN="":
    cd e2e-scenarios && npx playwright test {{PATTERN}} --debug

# Open Playwright codegen against the local client to record selectors and actions
[group: 'e2e']
e2e-codegen URL="http://localhost:5173":
    cd e2e-scenarios && npx playwright codegen {{URL}}

# Open a trace file produced by a failed run (e.g., just e2e-trace test-results/.../trace.zip)
[group: 'e2e']
e2e-trace TRACE:
    cd e2e-scenarios && npx playwright show-trace {{TRACE}}

# Watch an AI vs AI match in a headed browser. Params (all optional):
#   MODEL1, MODEL2   — LLM model ids; pass "" "" for built-in engine AIs (no LLM calls)
#   SETS             — set code or comma-separated list, e.g. "BLB" or "ONS,LGN,SCG"
#   SKIP_LLM_DECK    — "true" (fast Draftsim deck build) or "false" (LLM deck build)
#   PROFILE          — "true" enables React render profiler; report prints at the end
# Examples:
#   just watch-ai-match                                      # default BLB match with LLMs
#   just watch-ai-match "" ""                                # engine-vs-engine BLB
#   just watch-ai-match "" "" "KTK"                          # engine-vs-engine Khans
#   just watch-ai-match "" "" "ONS,LGN,SCG"                  # engine-vs-engine Onslaught block
#   just watch-ai-match "" "" "BLB" "true" "true"            # engine-vs-engine BLB with profiler
[group: 'e2e']
[doc("AI vs AI match in a headed browser — params: MODEL1 MODEL2 SETS SKIP_LLM_DECK PROFILE (pass \"\" \"\" for engine-vs-engine)")]
watch-ai-match MODEL1="z-ai/glm-5.1" MODEL2="qwen/qwen3.6-plus" SETS="BLB" SKIP_LLM_DECK="true" PROFILE="false":
    cd e2e-scenarios && AI_MATCH=true AI_MODEL_P1={{MODEL1}} AI_MODEL_P2={{MODEL2}} AI_SKIP_LLM_DECK={{SKIP_LLM_DECK}} AI_SET_CODES={{SETS}} PROFILE={{PROFILE}} SKIP_WEB_SERVER=true npx playwright test tests/general/ai-match --headed

# Watch an engine-vs-engine AI match using two fixed pre-built decks. Sealed pool +
# deckbuilding are skipped entirely. Each deck JSON is a `{ "Card Name": count }` object;
# paths are resolved relative to the current working directory.
# Examples:
#   just watch-ai-match-decks e2e-scenarios/decks/uw-tempo.json e2e-scenarios/decks/standard-monou.json
#   just watch-ai-match-decks decks/p1.json decks/p2.json "" ""                   # built-in engine AIs (no LLMs)
#   just watch-ai-match-decks decks/p1.json decks/p2.json "anthropic/claude-..." ""
[group: 'e2e']
[doc("AI vs AI match with two fixed deck JSONs — params: DECK1 DECK2 [MODEL1 MODEL2 PROFILE]")]
watch-ai-match-decks DECK1 DECK2 MODEL1="" MODEL2="" PROFILE="false":
    #!/usr/bin/env bash
    set -euo pipefail
    # Resolve deck paths against the caller's cwd before chdir into e2e-scenarios so
    # relative paths like `e2e-scenarios/decks/uw-tempo.json` keep working.
    DECK1_ABS="$(cd "$(dirname "{{DECK1}}")" && pwd)/$(basename "{{DECK1}}")"
    DECK2_ABS="$(cd "$(dirname "{{DECK2}}")" && pwd)/$(basename "{{DECK2}}")"
    cd e2e-scenarios
    AI_MATCH=true AI_DECK_P1="$DECK1_ABS" AI_DECK_P2="$DECK2_ABS" AI_MODEL_P1="{{MODEL1}}" AI_MODEL_P2="{{MODEL2}}" PROFILE="{{PROFILE}}" SKIP_WEB_SERVER=true npx playwright test tests/general/ai-match --headed
