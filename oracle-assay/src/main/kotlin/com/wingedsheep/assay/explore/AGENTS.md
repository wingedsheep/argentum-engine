# `explore/`

Module rules: [`oracle-assay/AGENTS.md`](../../../../../../../AGENTS.md).

## The explorer (`explore/`)

`just assay-explore` is the browser UI. Three rules keep it from becoming a second, drifting
implementation of the thing it displays.

**It is a view, never a second source of truth.** Every number it shows comes out of
`FinenessReport`, `Touchstone` or `Differential` — the same objects the CLI renders as text. If the
explorer needs a number the gates do not produce, the number goes in the *gate* and both read it.
An explorer that computed its own fineness would make two reports that can disagree, and the one
people look at would be the one nobody gates on. The decline rankings are the worked example of the
rule being applied rather than argued about: the keying (`gate/DeclineKey.kt`), the family counts and
the sole-blocked number all live in `FinenessReport`, so `assay report --rank tail` and the page are
one ranking. What stays in `AssayIndex` is the *link table* — which card names, a dozen example
lines, the hand-written split — which is not a number and would make a corpus run's memory grow with
the corpus for a question no gate asks.

**It calls the live grammar; it never precomputes a payload.** The mtgish model explorer this is
modelled on had to embed its data and ship the parser as WebAssembly, because the parser lived in
another repository. Ours is on the classpath. Do not "optimize" a view by baking a snapshot into a
resource — the whole value is that a rule you just edited is one restart away from being re-measured.

**No new production dependency, and no path back to being a loader.** `com.sun.net.httpserver` is in
the JDK; that is why the SDK-only rule still holds, and it is the constraint to check before reaching
for a framework. `ExploreServer` binds loopback only and holds no state a request can mutate.

**Two transports, one explorer — and the split is by transport, not by feature.** `game-server`
mounts the same page and the same routes under `/api/assay/explorer` so the web client's Set
Completion view can frame the live tool as a tab. That is only safe while neither server *decides*
anything: `explore/ExploreApi.kt` owns the sweep, the caches and every route's behaviour, and both
`ExploreServer` and the Spring controller are reduced to moving bytes. If you find yourself writing a
`when` on a route name in a transport, it belongs in `ExploreApi`. The page's request prefix is a
serve-time substitution (`ExploreApi.page(apiBase)` replaces `%%ASSAY_API_BASE%%`) for the same
reason — a hard-coded `/api/` would have forced the second server to proxy or the page to fork.

The embedded tab is **not** gated, and the reason is worth stating so nobody "fixes" it: the explorer
is a read over public card text with no state a request can mutate, so the cost of mounting it is
resources rather than exposure. Those are handled where they arise — the sweep is lazy, so a server
nobody opens the tool on pays nothing; a sweep that cannot run leaves the page usable and says so;
the differential degrades to its "no goldens" message off a bootJar. What this does *not* license is
treating the explorer as production infrastructure: it still wants a 24 MB corpus and a warm index,
which is why the coverage badges read the baked ledger below instead of asking it.

Two supporting pieces have their own reasons:

- **`Phrase.shape`** is read-only structural introspection on the kernel, and it is walked from
  `Grammar.abilityLine` rather than assembled from each family's published rule list. Walking from
  the root can only show rules that are *wired*; a hand-maintained index would also show a family
  written but reached from nothing. It is never consulted by `parseHere` or `unparse`, which is what
  makes it safe to have there at all — a new combinator should override it, and nothing should ever
  branch on it inside `grammar/`.
- **Rule usage numbers come from the print side.** The kernel records no parse provenance, but
  `oneOf` prints through the first canonical alternative that can express a value, so "which rule
  printed this" is exact. Do not replace it with a re-match to attribute a number: that would be a
  second, unverified implementation of the half the round trip depends on.
