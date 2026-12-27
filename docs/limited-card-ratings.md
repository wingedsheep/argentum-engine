# Limited card ratings

How the engine AI decides how good a card is when it drafts, builds a limited deck, or generates a
deck for a game. Everything here lives in the `ai` module; the server only passes cards and set codes
in.

## The scale

Every rating is a number on Draftsim's 0–5 pick scale:

| Rating | Meaning |
|--------|---------|
| ≥ 3.9 | Bomb — the scorer's `BOMB` cutoff; anchors colour choice and gets splashed |
| 3.0–3.8 | Premium removal, strong evasive threats, top uncommons |
| 2.2–2.9 | Solid playables and filler |
| 1.0–2.0 | Marginal — situational, sideboard, or narrow |
| ≤ 1.0 | Unplayable in limited |

The scale is **absolute, not per-set**: the scorer subtracts a fixed quality baseline (`QJ = 2`) when
it weighs colours and treats anything at `BOMB = 3.9` or above as a bomb
(`DraftsimScorer`). A table that is internally consistent but rated low across the board would starve
colour weighting and bomb anchoring, so every table is calibrated to the same distribution: median
around 2.2–2.6, p90 around 3.2–3.6, a handful of cards at or above 3.9, unplayables near 0.7–1.0.

## Where a rating comes from

Three sources, best first.

### 1. Draftsim set tables — `ai/src/main/resources/draftai/`

```
draftai/ratings/<CODE>.json      { nameKey: rating }
draftai/ratings/_manifest.json   the set codes "all sets" covers
draftai/removal/<CODE>.json      { "Card Name": ["removal", "creature-removal"] }
draftai/removal/_overrides.json  hand-checked removal additions per set
draftai/archetypes/<CODE>.json   { nameKey: { archetypes: [{archetype, role}], fixing, splashable } }
```

`DraftsimData` loads them per set and caches them; a pool spanning several sets gets the union
(first set wins for a rating, removal is unioned). Keys are `DraftsimData.nameKey(name)`: the front
face of a `//` name, diacritics stripped, lowercased.

The tables have two provenances, documented on `DraftsimData`:

- **Vendored** — extracted from Draftsim's live draft-app bundle by `just draftsim-refresh`
  (`scripts/draftsim/`; `check` diffs, `write` writes). These reflect Draftsim's own pick data and
  are preferred whenever Draftsim covers a set: when the bundle starts covering a first-party set,
  its vendored table replaces ours.
- **First-party** — written here for sets Draftsim never covered. A card already rated in another
  shipped table keeps that value; every other card is rated by reading its oracle text against its
  own set's limited environment, then the whole table is checked against the calibration above. Each
  key is validated against the set's Scryfall booster pool, and the set gets a removal table too. A
  vendored refresh must never overwrite these.

Archetype tables exist only for sets whose upstream data carries archetype columns. With them the
scorer takes its archetype-aware path (`scoreBooster`); without them, the colour-bias path
(`scoreBoosterFallback`). `scoreBoosterAuto` picks.

### 2. 17Lands win rates — `rules-engine/src/main/resources/ratings/`

Measured game-in-hand win rates for the sets listed in that directory's `_manifest.json`.
`LimitedCardRater` maps a win rate onto the 0–5 scale (0.50 → 2.5, 0.55 → 3.5, 0.62+ → 5.0) and
uses it only when it has at least 50 games behind it.

### 3. The effect heuristic — `LimitedCardRater.heuristicRate`

For a card no table rates, a structural estimate from its `CardDefinition`:

- **Base** — creatures by stat efficiency (power + toughness per mana), Vehicles the same on their
  printed body less 0.15 per point of crew (never below a blank artifact's 1.5), planeswalkers at
  3.0, other spells by type (instant 2.2, sorcery 2.0, …).
- **Keywords** — evasion and combat keywords add value.
- **Effects** — `EffectWalker` walks the script and sums what each effect is worth: removal (exile
  above destroy above bounce), damage by amount, card draw, scry and surveil, tokens, pumps (a
  +1/-1 trade by the side it raises), untapping itself, control magic, counters. A composite is capped, a "may" is discounted; a modal spell is worth its best
  mode(s) plus 0.2 for the choice, and a `ForEach` its body. A punisher — a gate an opponent
  decides between two payoffs of ours (Risk Factor) — is worth its weaker branch, the one they
  take; a tax they can pay off is worth nothing. Damage to a slot only a player fills ("target
  opponent") prices as life loss, a clock rather than removal. Static abilities count too (an Aura's
  or Equipment's bonus by its size, an anthem, a granted keyword, a Pacifism lock; a keyword a
  creature grants itself like a printed one; a static gated on a condition at 0.6 of its worth),
  and a non-land
  card with a mana ability adds a ramp term. Removal that can only aim at a sliver of the table —
  Execute's "white creature", Perish's "destroy all green creatures", Choking Sands' "non-Swamp
  land" — keeps a share of its slot's value by how much it can reach (`RemovalBreadth`: the vanilla
  creatures of every colour and size, plus an artifact, an enchantment and a planeswalker, that its
  target filter or swept group can hit).
- **Following the readers** — any leaf the rater has no case for is priced by what
  `CardIntentAnalyzer` reads it as (`TAG_VALUE` in `LimitedCardRater`: removal, tutor, tapper,
  recursion, …), so teaching a reader an effect moves the rating with no second edit. Where the
  analyzer's reading beats the leaf's own fields, the reading wins: a -N/-N it reads as removal
  scores like N damage (a dynamic -X/-X like unknown-X damage), a gather → move pipeline it reads
  as a wrath or a picked destroy scores like a destroy, and one it reads as card draw ("look at the
  top, put one into your hand") like a card drawn. A this-turn impulse ("exile the top three cards
  of your library. Until end of turn, you may play those cards") scores a little under one: the
  cards must be spent before cleanup.
- **Activation costs and drawbacks** — activated payoffs costing more than four mana retain a
  `4 / mana value` share of their usual value. Self-only blocking restrictions and requirements
  to attack or block alongside another creature reduce the static score, as does a tax on its
  controller's own spells (Geist-Fueled Scarecrow's "creature spells you cast cost {1} more").
  A creature that always sacrifices itself at the end step (Ball Lightning) loses a point: its
  body attacks once and never blocks.
- **Rarity and curve** — small nudges (mythic +0.8, a 2-drop +0.3, a 6-drop −0.2).

It reads what a card *does*, so it tells removal from a vanilla body, but it can't see synergy or
how a format plays. It is the floor, not the goal.

## Who reads what

| Consumer | Ratings used |
|----------|--------------|
| AI draft picks (`EngineAiPlayerController.chooseDraftPick`, Winston, grid) | Draftsim tables for the pack's sets, with fallback ratings and synergy (below) |
| Draftsim deckbuild (`DraftsimDeckBuildAdvisor`, via `buildLimitedDeck`) — every AI limited deck (quick games, draft and sealed lobby pools), the human Auto-build's default engine | Same |
| "Heuristic" Auto-build engine (`HeuristicDeckBuilder`), and the fallback when Draftsim builds nothing | `LimitedCardRater.rate` |
| "Draftsim" Suggest Pick advisor | Draftsim tables only (rarity ladder for unrated cards) |
| "Heuristic" Suggest Pick advisor (`LimitedPickScorer`) | Rarity and oracle-text keywords — no tables |
| Constructed and Commander generators (`ConstructedRatings`) | Every manifest table merged, cube tables excluded; a narrow hoser keeps 60% of its rating. A hoser, a one-damage pinger, or a card that only aims into a graveyard (Coffin Purge) fills no interaction slot |

`LimitedCardRater.rate` chains the three sources: 17Lands, then any manifest table (so a reprint
inherits its rating from wherever it was rated), then the heuristic.

### Fallback ratings

`DraftsimSetTables.withFallbackRatings(cards)` fills every nonland card the set's table leaves
unrated with `LimitedCardRater.rate`. Without it the Draftsim scorer rates an unrated card off a
rarity ladder (mythic 4.5, rare 3.5, uncommon 2.5, common 1.5), so in a set with no table every
common ties with every other common and a weak rare outranks the best common removal. Lands are left
to Draftsim's own land handling.

Once a table has *any* ratings, the scorer and deckbuilder switch to their ratings-aware paths, which
cost several times more per build than the rarity-only path. That is the normal cost for every rated
set.

### Synergy on top of the ratings

A rating prices a card for a typical deck, so it can't tell Blood Artist beside three sacrifice
outlets from Blood Artist with nothing to sacrifice. The AI reads that from the cards themselves:
`SynergyAxes` says which resources a card **feeds** (creatures dying, tokens, life gain, spells,
+1/+1 counters, the graveyard) and which it **rewards**, and `DeckSynergy` counts how fed each payoff
is — fully at three feeders among the other cards, never by itself.

Creature types work the same way (`CreatureTypeSynergy`). A card **asks for** a type when any filter
in its abilities names it: the "other Goblins" a lord pumps, the "another Elf you control" a trigger
watches, a tribal cost reducer or tutor. Filters under "non-" or scoped to an opponent don't count.
A card **feeds** the types on its type line and the types of the tokens it makes, and a changeling
feeds every type. A tribal payoff is fully fed at five members among the other cards, since a lord
pays per body. A static that *shrinks* a type ("all Goblins get -1/-1") doesn't ask for it: it
**punishes** it, and every member of that type beside it counts against the deck. A hoser that names
a type in an effect ("tap target Wall") still reads as asking for it; such cards are rare.

Broad chosen-type grants (`GrantChosenSubtype` over all creatures you control) are **tribal
enablers**, not changelings: the enchantment is not a creature of every type. Their synergy needs
both a tribal payoff and creatures that do not already feed that payoff. The deck reader scores
the best single tribe, reaching full support at five off-tribe creatures; no payoff or only
already-matching creatures gives no support. The choice prior shortlists types the controller's
payoffs actually reward, weighted by how many creatures would newly connect to them. A simulation
that sees an immediate benefit still outranks the prior. Self-only type choices, including basic
land-type choices, retain their existing reading.

How fed a payoff is counts in proportion to its **strength** (`SynergyStrength`): what it gives back
per feeder, priced with the heuristic's own effect and keyword values, and divided by Goblin King's
+1/+1 and mountainwalk (1.0). A +2/+2 lord is worth more fed than a +1/+0 one, and a "draw a card
whenever a creature dies" more than a one-point drain. So a feeder gains more beside a strong payoff,
and a strong payoff loses more unfed. A payoff nothing prices reads as 1.0. `just ai-card` prints a
payoff's strength and the types it shrinks.

Every other kind of card a payoff wants is read from **its own filter** (`CardAsks`): the
"noncreature spell" Monastery Mentor (and every prowess creature) watches, the "artifact spells"
Etherium Sculptor discounts, the "enchantment you control" an eerie trigger watches, the "creature
with power 3 or greater" Garruk's Packleader wants. The filter comes from triggers on another object
(you cast, enters, dies, attacks), statics that help a group of your permanents, and statics that
make your spells cheaper or faster. `PrintedFilter` matches it against each printed card in the deck
(type, colour, mana value, printed power, keyword, any union of them), so a noncreature payoff counts
artifacts and enchantments as well as instants. Group statics want five matches, everything else
three. The reader skips:

- filters every deck meets: "spell", "creature", landfall's "land";
- filters only a game can answer: "the chosen colour";
- token types such as Treasure or Clue;
- creature types, which the reader above handles.

A card that also rewards something every deck has (Shalai's "other creatures you control") is never
short of fuel.

**Lands** count only toward an ask that names a kind of land (`PrintedFilter.namesLandKind`): Guild
Summit's Gates, Cloudpost's Loci. Every deck holds lands, so counting them toward anything broader
would call it fed everywhere, and what else a land's abilities feed or reward is left out of a deck's
count (`SynergyAxes.inDeck`). An Urza's Tower asks for a Mine *and* a Power Plant: each fills half of
the ask.

A payoff that is also an answer (removal, a Pacifism, a counterspell, a fight) **stands alone**.
Caught in the Brights exiles its creature when a Vehicle attacks, but it is a Pacifism first. Fuel
still makes such a card better, but leaving it unfed costs nothing. `just ai-card` lists a card's
asks and whether it stands alone.

- **Draft picks and the Draftsim deckbuild.** `DraftsimSetTables.withSynergyAxes(cards)` attaches
  the reading, and the scorer adds `DraftsimSynergy.pickAdjustment`: a card gains for the payoffs it
  feeds in the pool (and loses beside one that shrinks its type), a payoff gains a little for the
  fuel already there, and loses for the fuel it lacks — nothing in pack 1, all of it once the pool
  is complete — all weighed by the payoff's strength. Either way it's capped at 0.75, under one rarity step, so a bomb still beats
  a synergy common. The deck scorer's synergy sub-score adds the payoffs the deck keeps fed, so the
  build's swap pass compares whole decks. Cards a set's archetype table already tags keep Draftsim's
  own enabler/payoff counting and count here as fuel only. Without the call every score matches the
  ported bundle; the "Draftsim" Suggest Pick advisor stays that way.
- **`HeuristicDeckBuilder`.** After the creature minimum, `feedPayoffs` swaps cards while the deck's
  worth rises: the cards' ratings less 0.75 per payoff-share left unfed, weighed by strength, and per
  tribe-share a punisher shrinks. Feeding swaps go first; only
  then is a payoff that still lacks fuel cut for a better body.
- **Lands that want each other** (`LandSets`: the Urza lands, Loci) make no colour, so both builders
  play them only in the land slots no colour's source floor needs, only without a splash, and only
  when each has two thirds of *every* kind it asks for: two of each other Urza land, two more Loci.
  A two-colour deck has about three such slots, so it plays three Cloudposts and leaves a stray
  Tower in the sideboard.

`just arena-synergy-decks GAMES SET` measures whether it makes stronger decks: the AI's build of
each seeded pool with synergy against the same pool's build without, played live AI vs live AI.

## Choosing colours

The Draftsim deckbuild builds several candidate decks per pool and offers the best by
`playableScore`. Which colours a pool is built in is decided there:

- **Candidates.** Each top-ranked pair, with its bomb splash and without one. A set's named
  archetypes rank beside the pairs, built in the archetype's two most-tagged colours: some sets'
  archetypes are colourless themes (FRA's "Jace Empowerment" tags cards of all five), and taking
  every colour they touch built three- and four-colour piles with no fixing bar.
- **Three colours** — the "good stuff" shell, the three best-ranked three-colour shells and each
  three-colour bomb's own colours — are offered only when the pool holds three lands' worth of
  fixing for them and their castable power beats every pair's by the splash margin. A third colour
  off basics alone otherwise won on a slim modelled edge: against human players (2026-11, 291 games)
  the AI won 37% with two colours, 33% with three and 24% with four.
- **Four and five colours** are rare by design. The best-ranked four- or five-colour hypothesis and
  each four- or five-colour bomb's colours are built only when the pool fixes them (four lands'
  worth of fixing for four colours, six for five), and offered only when their castable power beats
  every narrower build's by the splash margin. A four-colour mythic beside a pile of tri-lands, or an
  Invasion domain deck on nine sac-lands, clears it; on the 400 measured pools, two decks did.
- **Castable power.** `DraftsimCastability` puts each spell's chance of being cast on curve —
  hypergeometric, from the finished deck's coloured sources — against the same spell's on a main
  colour's nine sources. The ported score's quality term saturates on any real deck, so the build
  is also weighed by `castablePower`: the spells' ratings times those chances, averaged over 23. A
  third colour wins only when its cards beat what its thinner mana costs every other spell.
- **Fixing** is read from the cards (`ManaFixing`): a dual's two colours, every colour for a land or
  spell that searches for any basic land, the named basics for one that searches for those, an
  any-colour rock or dork, our own Treasure from a spell, an activated ability or an enters trigger.
  A "chosen colour" land is a basic of your choice, not a five-colour land, and restricted mana
  doesn't count. A set's archetype-table `fixing` list wins where it exists. Lands that fetch a
  basic count toward a colour only up to the basics of it the deck runs, and fill at most half the
  lands. Everywhere fixing is counted — the castability sources, the three-colour ranking, the
  splash and four/five-colour bars — a nonland fixer counts half a land, since it has to be drawn,
  cast and kept and Treasure fixes once; a free one (mana value 0, like Lotus Petal) counts a whole
  land. In the castability sources it counts only for spells cast after it: a two-mana Prism fixes
  a three-drop, not a two-drop.
- **Colorless mana.** A `{C}` pip (Thought-Knot Seer's `{3}{C}`) is paid only with colorless mana,
  and no basic a Limited deck adds makes any: Wastes is played only as opened or drafted. So a
  `{C}` spell is castable only off a pool holding three colorless lands (Wastes, or any land that
  taps for unrestricted `{C}`, `ManaFixing.makesColorless`) — and so is a card whose activated
  ability asks `{C}` (Eldrazi Displacer's `{2}{C}` blink). A deck playing one runs its hungriest
  `{C}` card's pips plus three of them, the sources a splash gets, and a deck with no `{C}` spell
  runs none. In the castability sources `{C}` is a colour of its own, so the Seer off four Wastes
  keeps about three quarters of its value. The heuristic fallback builder follows the same rules.
  In the draft, Wastes is a real pick (3.0) while the pool's `{C}` spells want more colorless lands
  than it holds, and a spare one (0.5) otherwise — never the "basic land, never draft" the land
  station's basics get.
- **Splashes** need two lands' worth of fixing for the colour in the pool, and the splashed build must gain a tenth of
  a point of castable power over the same pair unsplashed. Smaller modelled gains lost in play.
  A pair too thin to fill 23 spells splashes for depth instead of padding with lands — single-pip
  cards of mana value four or more, or removal, at most four of them: a splashed two- or three-drop
  sits in hand on the turn it was drafted for. The splash's sources come off the colour with the
  most sources for its pip demand, never simply the biggest basic count.
- **Colour-count payoffs** — Vivid, domain, converge (`ManaFixing.rewardsColors`) — gain 0.35
  rating points per colour the deck's spells span past two.

Measured 2026-11 against the previous builder, 400 server-shaped six-booster pools over ten sets
(KTK, TDM, SNC, DMU, INV, ECL, KHM, MOM, WAR, BLB), each pool's two builds played live AI vs live
AI with seats swapped, two seed sets: the new builds won 53.9% ± 2.9 of 1,099 games, and 57.6% ±
5.6 where they went to three colours.

## Seeing a card's rating

The Assay explorer's card page (Set Completion → Assay Explorer tab) has a **How the AI rates it**
panel: the rating on this scale with its source, each set's starting number for the draft scorer, and
the heuristic's terms as a waterfall — shown even when a table outranks it, so a disagreement is
visible. `just ai-card "<name>"` prints the same in the terminal. A set's **AI gaps** tab on Set
Completion shows how much of the set its pick table covers and how many cards have no draft rating at
all. `LimitedCardRater.explain` is the one code path behind all three; `rate` is its answer.

## Adding or refreshing ratings

1. **Draftsim covers the set** — `just draftsim-refresh check`, review the diff, then
   `just draftsim-refresh write`. The scripts never write first-party tables, the removal overrides
   or `archetypes/FDN.json`; if a first-party set is now covered, drop it from `DraftsimData`'s
   first-party list.
2. **It doesn't** — write a first-party table:
   - list the set's booster pool from the Scryfall cache (`~/.cache/scryfall/<code>.json`,
     `draft_names`), basics excluded;
   - carry over ratings the card already has in any manifest table;
   - rate the rest from oracle text, then compare the table's median, p90 and count at or above 3.9
     with the calibration above and adjust;
   - write `ratings/<CODE>.json` (sorted, nameKey keys), `removal/<CODE>.json`, and add the code to
     `_manifest.json`;
   - add the code to `DraftsimData`'s first-party list and to `DraftsimDataTest`'s name-join test.

   The `set-loop` finishing PR does this for every draftable set it completes that has no table yet.

`DraftsimDataTest` fails when a manifest code has an empty table, when a key isn't already
nameKey-normalized, or when our registry's cards for a listed set don't resolve a rating.

Ratings are data, not AI behaviour, so a ratings PR doesn't add an `ai/CHANGELOG.md` line.

## Related

- [`draft-ai-port/SPEC_scoring.md`](draft-ai-port/SPEC_scoring.md) — the Draftsim pick scorer this
  port follows, constant by constant.
- [`draft-ai-port/SPEC_deckbuild.md`](draft-ai-port/SPEC_deckbuild.md) — the Draftsim deckbuilder.
- [`ai/architecture.md`](ai/architecture.md) — the engine AI as a whole.
