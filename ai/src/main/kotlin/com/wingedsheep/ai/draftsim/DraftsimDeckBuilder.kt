package com.wingedsheep.ai.draftsim

import com.wingedsheep.ai.engine.ActivationMana
import com.wingedsheep.ai.engine.PipDemand
import kotlin.math.ceil
import kotlin.math.max

/** A physical pool card: [card] + a stable [instanceId] (the identity used in all dedup sets). */
data class DraftsimPoolCard(val card: ScorerCard, val instanceId: String)

/** One built deck. [deckInstanceIds] are exactly the pool cards to move into the deck. */
data class DraftsimBuild(
    val name: String,
    val colors: List<String>,
    val score: Double,
    val manaBaseScore: Double,
    val deckInstanceIds: Set<String>,
    val basicsNeeded: Map<String, Int>,
    /** The one colour of [colors] the deck only splashes, if any: its manabase runs a few sources, not a full share. */
    val splashColor: String? = null,
    /** [DraftsimDeckScore.castablePower]: what [DraftsimDeckBuilder] weighs colour choices by beside [score]. */
    val castablePower: Double = 0.0,
)

/**
 * How big a deck the builder is aiming at, and the caps that shape it.
 *
 * Draftsim is natively a *limited* autobuilder — 23 spells + 17 lands, per-CMC caps tuned for a
 * sealed pool. None of the machinery around those numbers is limited-specific though: the archetype
 * ranking, the greedy fill, the hill-climbing refinement and the manabase allocation all just read
 * them. Pulling them into a shape lets the same engine build the 60-card constructed shape for
 * [com.wingedsheep.ai.engine.deck.ConstructedDeckGenerator], instead of the constructed path having
 * to keep a second, worse builder with no card-quality signal in it at all.
 *
 * [CONSTRUCTED] is [LIMITED] scaled by 36/23 and rounded, not a separately tuned table. The ratios
 * — curve shape, removal share, creature share — are what Draftsim actually encodes, and they carry
 * over to a bigger deck; inventing new numbers would just be guessing.
 */
data class DraftsimDeckShape(
    /** Nonland cards in the finished deck. */
    val nonlandCount: Int,
    /** Lands in the finished deck: pool lands first, basics for the remainder. */
    val landCount: Int,
    /** `dl` — swap the weakest spells for creatures until the deck holds at least this many. */
    val creatureFloor: Int,
    /** `M4` — per-CMC-bucket caps; a bucket that isn't listed defaults to 2. */
    val bucketCap: Map<Int, Int>,
    /** Removal taken before anything else (greedy phase 1). */
    val removalFirstPass: Int,
    /** Ceiling on removal across the removal-vs-best-card interleave (greedy phase 2). */
    val removalMax: Int,
) {
    companion object {
        /** Draftsim's own shape, as ported: a 40-card limited deck. */
        val LIMITED = DraftsimDeckShape(
            nonlandCount = 23,
            landCount = 17,
            creatureFloor = 13,
            bucketCap = mapOf(0 to 0, 1 to 3, 2 to 8, 3 to 8, 4 to 6, 5 to 4, 6 to 2),
            removalFirstPass = 6,
            removalMax = 9,
        )

        /** A 60-card constructed deck: [LIMITED]'s caps scaled by 36/23. */
        val CONSTRUCTED = DraftsimDeckShape(
            nonlandCount = 36,
            landCount = 24,
            creatureFloor = 20,
            bucketCap = mapOf(0 to 0, 1 to 5, 2 to 13, 3 to 13, 4 to 9, 5 to 6, 6 to 3),
            removalFirstPass = 9,
            removalMax = 14,
        )

        /** A 100-card singleton Highlander deck: [LIMITED]'s caps scaled by 60/23. */
        val HIGHLANDER = DraftsimDeckShape(
            nonlandCount = 60,
            landCount = 40,
            creatureFloor = 34,
            bucketCap = mapOf(0 to 0, 1 to 8, 2 to 21, 3 to 21, 4 to 16, 5 to 10, 6 to 5),
            removalFirstPass = 16,
            removalMax = 23,
        )
    }
}

/**
 * Auto-deckbuilding, ported from `SPEC_deckbuild.md`: `dW` ranks archetypes (`kf`), builds each with
 * the greedy `vX`, refines with the hill-climbing `ek`, and sorts by the final `Mm` score. Sealed
 * adds one `SX` "good stuff" build. Bound to one pool's [tables]; reuses [DraftsimCardOps] /
 * [DraftsimScorer] (jm) / [DraftsimDeckScorer] (kf, Mm, tk).
 *
 * [shape] defaults to the ported limited 23+17; pass [DraftsimDeckShape.CONSTRUCTED] to build the
 * 60-card shape with the same ranking and refinement.
 */
class DraftsimDeckBuilder(
    private val tables: DraftsimSetTables,
    private val shape: DraftsimDeckShape = DraftsimDeckShape.LIMITED,
) {

    private val ops = DraftsimCardOps(tables)
    private val scorer = DraftsimScorer(tables)
    private val deckScorer = DraftsimDeckScorer(tables)
    private val synergy = DraftsimSynergy(ops)

    private val nonlandTarget = shape.nonlandCount
    private val landTarget = shape.landCount

    private companion object {
        const val BOMB = 3.9
        // How many colour hypotheses get a full build. Building is cheap next to a bad pick, and the
        // best-ranked hypothesis is often not the best deck (see [playableScore]).
        const val CANDIDATES_DRAFT = 3
        const val CANDIDATES_SEALED = 6
        // Fixed three-colour shells built on top of those, in sealed only: a constructed (draft-mode)
        // deck off a pool of basics has no business in three colours.
        const val SHELL_CANDIDATES = 3
        // [splashPass]: most cards a splash brings, the rating removal needs to be splashed for, and the
        // fixing toward the splash colour the pool must hold — two lands' worth
        // ([DraftsimCardOps.fixingFor]: a land or a free fixer counts 1, any other nonland fixer half).
        const val SPLASH_MAX_CARDS = 3
        const val SPLASH_REMOVAL = 3.5
        const val SPLASH_MIN_FIXING = 2.0
        // [DraftsimBuild.castablePower] a splashed build must gain over the same pair unsplashed. Played
        // out (2026-11, 46 games), splashes whose modelled gain was a few hundredths lost 63% of the
        // time: a splash's cost in play — the colour-screwed draw, the main-colour basics it takes —
        // runs past what the castability weight charges, so only a clear gain pays for it.
        const val SPLASH_MIN_GAIN = 0.1
        // [wideOnly]: fixing for its colours a build of three or more main colours needs before it's
        // offered — in lands' worth, a nonland fixer counting half ([DraftsimCardOps.fixerWeight]) — and
        // the castable power it must gain over every narrower build. Three colours' bar is the
        // hypothesis ranking's "fully fixed" mark ([DraftsimDeckScorer] FIXERS_NEEDED).
        val WIDE_MIN_FIXING = mapOf(3 to 3.0, 4 to 4.0, 5 to 6.0)
        const val WIDE_MIN_GAIN = 0.1
        // [shortfallSplash]: the lowest mana value a depth splash takes, removal aside. Off three or four
        // sources a splashed two- or three-drop sits in hand on the turn it was drafted for
        // (2026-11-02 game 081b5dc2: three {2}{B} creatures splashed into a blue deck, stuck for ten turns).
        const val SPLASH_MIN_MANA_VALUE = 4.0
        // Final-score points (0–10 scale) per creature below the floor / per spell below the target.
        const val CREATURE_SHORTFALL_PENALTY = 0.2
        const val SPELL_SHORTFALL_PENALTY = 0.3
        // Final-score points per point of [DraftsimBuild.castablePower] — of average spell rating, on
        // the 0–5 scale, after castability. The bundle's quality sub-score saturates on any real deck
        // (its population constants sit far below what a 23-spell deck of these ratings adds up to),
        // so on its own the score can't see a deck's cards get better or its mana get worse.
        const val POWER_WEIGHT = 2.5
        // Most cards [shortfallSplash] adds to a 23-spell deck; scaled to the shape.
        const val SPLASH_CARDS_PER_23 = 4
        // [lightColorCap]: a colour this few cards strictly need gets a splash's sources, not a main
        // colour's — its hungriest card's pips plus this many per 17 lands.
        const val LIGHT_COLOR_CARDS = 2
        const val LIGHT_COLOR_EXTRA_SOURCES_PER_17 = 3
        // [buildManabase]: the fewest sources per 17 lands a colour more than [LIGHT_COLOR_CARDS]
        // cards need gets — the usual limited floor for a deck's second colour.
        const val MAIN_COLOR_SOURCES_PER_17 = 7
        val COLOR_TO_BASIC = mapOf("W" to "Plains", "U" to "Island", "B" to "Swamp", "R" to "Mountain", "G" to "Forest")
        // Ten three-color guild shells for the sealed good-stuff build.
        val THREE_COLOR = DraftsimDeckScorerGuilds.THREE_COLOR
    }

    private fun copyCap(card: ScorerCard) = if (ops.isLegendaryCreature(card)) 2 else 4
    /**
     * [card] is playable in [colors]: its cast cost fits them, and so does every activated ability's
     * mana — off [colors] or the colours the pool's fixing lands bring ([fixed], [activationFixing]).
     * A `{C}` pip, cast or activated, needs [DraftsimMana.COLORLESS] in [fixed]: the pool's own
     * colorless lands, which no basic stands in for.
     * The Wandering Minstrel casts for {G}{U}, but a G/U deck never pays its {3}{W}{U}{B}{R}{G} pump,
     * and that pump is most of what the card is rated for.
     */
    private fun castable(card: ScorerCard, colors: List<String>, fixed: Set<String>) =
        (ops.colorsOf(card).isEmpty() || DraftsimMana.fitsColors(card.manaCost, colors)) &&
            (DraftsimMana.COLORLESS in fixed || DraftsimMana.colorlessPips(card.manaCost) == 0) &&
            card.activationCosts.all { DraftsimMana.activationPayable(it, colors + fixed) }

    /**
     * Mana the pool's lands supply whatever the build's colours — for an activation's colours, and
     * for any `{C}` pip:
     * [ActivationMana.FIXING_SOURCES] or more lands that each fix four or more colours — the lands
     * [buildManabase] always takes. A dual in the build's own pair adds nothing an activation needs.
     * Holds [DraftsimMana.COLORLESS] when the pool has [PipDemand.MIN_COLORLESS_SOURCES] colorless
     * lands, the fewest that make a `{C}` spell worth a slot ([castable]); [buildManabase] plays them.
     */
    private fun activationFixing(poolLands: List<DraftsimPoolCard>): Set<String> {
        val rainbow = poolLands.map { landFixing(it) }.filter { it.size >= 4 }
        val colors = DraftsimMana.COLORS.filter { c -> rainbow.count { c in it } >= ActivationMana.FIXING_SOURCES }.toSet()
        val colorless = poolLands.count { it.card.makesColorless } >= PipDemand.MIN_COLORLESS_SOURCES
        return if (colorless) colors + DraftsimMana.COLORLESS else colors
    }

    /**
     * A land of the pool's own: every non-basic, and a basic no deck may add freely — Wastes, which
     * a Limited deck plays only as opened or drafted, so it is the pool's colorless source rather than
     * one of the basics [buildManabase] hands out.
     */
    private fun isPoolLand(card: ScorerCard) = ops.isLand(card) && (!ops.isBasic(card) || card.makesColorless)
    private fun isRemoval(card: ScorerCard) = card.name.lowercase() in tables.removal

    /** Synthetic basic-land pool cards (`I4`). */
    private fun basics(basicsNeeded: Map<String, Int>): List<DraftsimPoolCard> =
        basicsNeeded.flatMap { (color, n) ->
            val name = COLOR_TO_BASIC[color] ?: "Wastes"
            (0 until n).map { DraftsimPoolCard(BasicLand(name, color), "basic-$color-$it") }
        }

    private class BasicLand(override val name: String, color: String) : ScorerCard {
        override val manaCost = ""
        override val typeLine = "Basic Land"
        override val cmc = 0.0
        override val rarity: String? = "common"
        override val colors = emptyList<String>()
        override val colorIdentity = listOf(color)
    }

    // =========================================================================
    // dW — orchestrator (the entry point)
    // =========================================================================

    /**
     * `dW(pool, mode)` → builds best-first. `mode` ∈ "draft" (top 2) / "sealed" (top 3 + good stuff).
     *
     * When [forced] is non-empty the builder switches to **completion mode** (the deckbuild
     * "Complete Deck" button): every forced pool instance is kept and protected from removal/swap,
     * the build colors are taken from those locked cards, and the rest is filled with the normal
     * greedy + refine machinery so the completed deck is scored and mana-based identically.
     */
    fun buildDecks(pool: List<DraftsimPoolCard>, mode: String, forced: Set<String> = emptySet()): List<DraftsimBuild> {
        if (forced.isNotEmpty()) return listOf(completeBuild(pool, forced))
        val nonlandCards = pool.filter { !ops.isLand(it.card) }.map { it.card }
        // A named archetype is built in its two deepest colours; a third comes only through the splash
        // passes or the three-colour builds below, each with its fixing and gain bar.
        val archColors = scorer.archColorMap(nonlandCards, maxColors = 2)
        // One build per colour set: a named archetype and the plain pair in the same colours would
        // otherwise spend two of the slots on the same deck.
        val ranked = deckScorer.rankArchetypes(pool.map { it.card }, archColors)
            .filterNot { it.name.lowercase().contains("good stuff") }
            .distinctBy { it.colors.toSet() }
        val n = if (mode == "draft") CANDIDATES_DRAFT else CANDIDATES_SEALED
        // Each hypothesis is built with its bomb splash and, when it took one, without: whether the
        // splash is worth its cost is the final score's call ([playableScore] — the castability
        // weight charges the splash and the main colours it takes basics from), not the greedy pass's.
        val builds = ranked.take(n).flatMap { a ->
            val splashed = refine(greedyBuild(pool, a.name, a.colors), pool)
            if (splashed.splashColor == null) return@flatMap listOf(splashed)
            val plain = refine(greedyBuild(pool, a.name, a.colors, allowBombSplash = false), pool)
            if (splashed.castablePower - plain.castablePower >= SPLASH_MIN_GAIN) listOf(splashed, plain) else listOf(plain)
        }.toMutableList()
        if (mode == "sealed") {
            // The best three-colour shells, the good-stuff shell (a single top-16-ratings shell, and
            // rarely the one a wedge set's fixing points at) and the exact colours of each three-colour
            // bomb, which the ranking may leave out — each offered only when the pool fixes it and it
            // clearly beats every pair ([wideOnly]). Played out (2026-11, 291 games vs humans) the AI won
            // 37% with two colours and 33% with three: the castability weight alone let a third colour
            // in on a slim modelled edge, off basics.
            val cards = pool.map { it.card }
            val bombColors = nonlandCards.filter { ops.ratingOrDefault(it) >= BOMB }
                .map { card -> DraftsimMana.COLORS.filter { it in ops.colorsOf(card) } }
            val shells = deckScorer.rankShells(cards).take(SHELL_CANDIDATES).map { it.name to it.colors } +
                bombColors.filter { it.size == 3 }.map { it.joinToString("") to it }
            val threeColour = listOfNotNull(goodStuffBuild(pool)?.let { refine(it, pool) }) +
                shells.distinctBy { it.second.toSet() }
                    .filter { (_, colors) -> fixesWide(cards, colors) }
                    .map { (name, colors) -> refine(greedyBuild(pool, name, colors), pool) }
            builds += wideOnly(threeColour, cards, builds)
            builds += wideBuilds(pool, cards, bombColors, builds)
        }
        val byId = pool.associateBy { it.instanceId }
        // The good-stuff build and a fixed shell can land on the same colours; offer the better one.
        return builds.sortedByDescending { playableScore(it, byId) }.distinctBy { it.colors.toSet() }
    }

    /**
     * Four- and five-colour builds — the best-ranked one and each gold bomb's own colours — kept only
     * when they are clearly the better deck: the pool fixes them ([WIDE_MIN_FIXING]) and
     * they beat every narrower build's [DraftsimBuild.castablePower] by [WIDE_MIN_GAIN]. A four-colour
     * mythic beside a pile of tri-lands, or a deck of Vivid payoffs, can clear that; most pools can't.
     * Played out (2026-11), four-colour builds chosen on a slim modelled edge — with no gain bar —
     * lost to the same pool's narrower build; the bar is a splash's.
     */
    private fun wideBuilds(
        pool: List<DraftsimPoolCard>, cards: List<ScorerCard>, bombColors: List<List<String>>, narrower: List<DraftsimBuild>,
    ): List<DraftsimBuild> {
        if (narrower.isEmpty()) return emptyList()
        val candidates = (deckScorer.rankWide(cards).take(1).map { it.colors } + bombColors.filter { it.size >= 4 })
            .distinctBy { it.toSet() }
            .filter { colors -> fixesWide(cards, colors) }
        return wideOnly(
            candidates.map { colors -> refine(greedyBuild(pool, "${colors.size}-colour ${colors.joinToString("")}", colors), pool) },
            cards, narrower,
        )
    }

    /** [cards] hold [WIDE_MIN_FIXING] for a build in [colors] (fewer than three colours need none). */
    private fun fixesWide(cards: List<ScorerCard>, colors: List<String>): Boolean =
        deckScorer.fixers(cards, colors) >= (WIDE_MIN_FIXING[colors.size] ?: 0.0)

    /**
     * The [candidates] of three or more main colours worth offering beside [narrower]: those whose
     * pool fixes their main colours ([WIDE_MIN_FIXING]) and whose castable power beats every narrower
     * build's by [WIDE_MIN_GAIN] — a splash's bar, since a third main colour costs more than a splash.
     */
    private fun wideOnly(candidates: List<DraftsimBuild>, cards: List<ScorerCard>, narrower: List<DraftsimBuild>): List<DraftsimBuild> {
        val bar = (narrower.maxOfOrNull { it.castablePower } ?: Double.NEGATIVE_INFINITY) + WIDE_MIN_GAIN
        return candidates.filter { build ->
            val main = build.colors.filter { it != build.splashColor }
            fixesWide(cards, main) && build.castablePower >= bar
        }
    }

    /**
     * The order builds are offered in: the final deck score plus [POWER_WEIGHT] per point of
     * [DraftsimBuild.castablePower], less a penalty for each creature short of
     * [DraftsimDeckShape.creatureFloor] and each spell short of the nonland target.
     *
     * Castable power is what weighs a colour choice: a third colour or a splash raises it by the
     * better cards it brings and lowers it by every spell the thinner manabase casts less reliably,
     * so the deck goes wider exactly when the trade pays — more often with fixing in the pool, or
     * with payoffs that count colours.
     *
     * The archetype ranking scores a colour pair on the quality of what it *could* cast and never
     * looks at its shape, so a pair rich in removal and rares but thin on creatures used to win —
     * then hit the creature floor, which had nothing on-colour left to swap in. Picking among
     * finished builds by what they actually hold steers toward the colours that make a real deck.
     */
    private fun playableScore(build: DraftsimBuild, byId: Map<String, DraftsimPoolCard>): Double {
        val nonland = build.deckInstanceIds.mapNotNull { byId[it]?.card }.filter { !ops.isLand(it) }
        val creatureShortfall = max(0, shape.creatureFloor - nonland.count { ops.isCreature(it) })
        val spellShortfall = max(0, nonlandTarget - nonland.size)
        return build.score + POWER_WEIGHT * build.castablePower -
            CREATURE_SHORTFALL_PENALTY * creatureShortfall - SPELL_SHORTFALL_PENALTY * spellShortfall
    }

    // =========================================================================
    // Completion mode — keep the player's locked cards, fill the rest
    // =========================================================================

    /** Build a single deck that keeps every [forced] pool instance, in the locked cards' colors. */
    private fun completeBuild(pool: List<DraftsimPoolCard>, forced: Set<String>): DraftsimBuild {
        val forcedNonland = pool.filter { it.instanceId in forced && !ops.isLand(it.card) }.map { it.card }
        val colors = completionColors(forcedNonland, pool)
        // No bomb splash: completion offers one deck, so there is no unsplashed build to weigh it against.
        return refine(greedyBuild(pool, "Completion", colors, forced, allowBombSplash = false), pool, forced = forced)
    }

    /**
     * The build colors for a completion: **every** color the locked cards strictly require, heaviest-
     * first by colored-pip weight, so [buildManabase] fixes all of them and no locked card is left
     * uncastable (locking a three-color pile yields a three-color manabase). When the locked cards
     * don't pin two colors (mono-color or colorless picks) it's topped up from the pool's overall pip
     * weight so the fill still has a real two-color base to build around.
     *
     * Only **plain** colored pips select colors. Hybrid / Phyrexian pips are flexible — payable from
     * another color or generic mana — so they must not pull their color into the manabase, which would
     * add basics the deck can't use (e.g. a `{2/B}` card in a GU deck must not summon Swamps).
     */
    private fun completionColors(forcedNonland: List<ScorerCard>, pool: List<DraftsimPoolCard>): List<String> {
        fun weigh(cards: List<ScorerCard>): Map<String, Double> {
            val pips = HashMap<String, Double>()
            for (card in cards) {
                DraftsimMana.castRequirement(card.manaCost).plainPips
                    .forEach { (c, v) -> pips[c] = (pips[c] ?: 0.0) + v }
            }
            return pips
        }
        val ordered = weigh(forcedNonland).entries.sortedByDescending { it.value }.map { it.key }.toMutableList()
        if (ordered.size < 2) {
            val poolWeights = weigh(pool.filter { !ops.isLand(it.card) }.map { it.card })
            for (color in poolWeights.entries.sortedByDescending { it.value }.map { it.key }) {
                if (ordered.size >= 2) break
                if (color !in ordered) ordered += color
            }
        }
        return ordered
    }

    // =========================================================================
    // vX — greedy single-archetype build
    // =========================================================================

    private data class Scored(val pc: DraftsimPoolCard, val score: DraftsimCardScore) {
        val total get() = score.total
        val rawRating get() = score.rawRating
    }

    /** Mutable build state threaded through the phases. */
    private inner class BuildState {
        val deck = mutableListOf<Scored>()
        val chosen = HashSet<String>()
        val copies = HashMap<String, Int>()
        val buckets = HashMap<Int, Int>()
        var creatures = 0
        /** Locked (completion) picks — kept unconditionally and never removed/swapped. */
        val forced = HashSet<String>()

        /** Force-include a locked card, bypassing the copy/bucket caps and marking it protected. */
        fun seed(item: Scored) { add(item); forced += item.pc.instanceId }

        fun canAdd(item: Scored): Boolean {
            val card = item.pc.card
            val bucket = ops.cmcBucket(card.cmc)
            return (copies[card.name] ?: 0) < copyCap(card) && (buckets[bucket] ?: 0) < (shape.bucketCap[bucket] ?: 2)
        }

        fun add(item: Scored) {
            val card = item.pc.card
            deck += item; chosen += item.pc.instanceId
            copies[card.name] = (copies[card.name] ?: 0) + 1
            val bucket = ops.cmcBucket(card.cmc); buckets[bucket] = (buckets[bucket] ?: 0) + 1
            if (ops.isCreature(card)) creatures++
        }

        fun remove(item: Scored) {
            val card = item.pc.card
            deck -= item; chosen -= item.pc.instanceId
            copies[card.name] = (copies[card.name] ?: 1) - 1
            val bucket = ops.cmcBucket(card.cmc); buckets[bucket] = (buckets[bucket] ?: 1) - 1
            if (ops.isCreature(card)) creatures--
        }
    }

    private fun greedyBuild(
        pool: List<DraftsimPoolCard>, archName: String, archColors: List<String>, forced: Set<String> = emptySet(),
        allowBombSplash: Boolean = true,
    ): DraftsimBuild {
        val nonlandPC = pool.filter { !ops.isLand(it.card) }
        val poolLands = pool.filter { isPoolLand(it.card) }
        val forcedMap = mapOf(archName to archColors)
        val nonlandCards = nonlandPC.map { it.card }
        val fixed = activationFixing(poolLands)
        val playableLands = poolLands.map { it.card }.filter { ops.landFits(it, archColors) }

        val scored = nonlandPC.map { pc ->
            Scored(pc, scorer.score(pc.card, nonlandCards, forcedMap, removalFlag = true, forcedArch = archName, lands = playableLands))
        }.sortedWith(compareByDescending<Scored> { it.total }.thenByDescending { it.rawRating })

        val removalCards = scored.filter { isRemoval(it.pc.card) && castable(it.pc.card, archColors, fixed) }
        val otherCards = scored.filter { !isRemoval(it.pc.card) && castable(it.pc.card, archColors, fixed) }

        val st = BuildState()

        // Completion: seed the locked cards first so the phases fill around them (and never drop them).
        if (forced.isNotEmpty()) for (item in scored) if (item.pc.instanceId in forced) st.seed(item)

        // Phase 1 — removal first (cap `removalFirstPass`). Seeded (locked) removal is already in the
        // deck: skip it so it isn't double-added, but count it against the cap so completion doesn't
        // over-stack removal.
        var removalTaken = st.deck.count { isRemoval(it.pc.card) }
        for (item in removalCards) {
            if (removalTaken >= shape.removalFirstPass || st.deck.size >= nonlandTarget) break
            if (item.pc.instanceId in st.chosen) continue
            if (st.canAdd(item)) { st.add(item); removalTaken++ }
        }
        // Phase 2 — interleave removal vs. best other until `removalMax` removal or a full deck.
        run {
            val remaining = removalCards.filter { it.pc.instanceId !in st.chosen }
            var wi = 0; var gi = 0
            while (removalTaken < shape.removalMax && st.deck.size < nonlandTarget) {
                while (wi < remaining.size && !st.canAdd(remaining[wi])) wi++
                while (gi < otherCards.size && (otherCards[gi].pc.instanceId in st.chosen || !st.canAdd(otherCards[gi]))) gi++
                val f = remaining.getOrNull(wi)
                val t = otherCards.getOrNull(gi)
                if (f == null) break
                if (t == null || f.total >= t.total) { st.add(f); removalTaken++; wi++ } else break
            }
        }
        // Phase 3 — fill by pure score to 23.
        for (item in scored) {
            if (st.deck.size >= nonlandTarget) break
            if (item.pc.instanceId in st.chosen || !castable(item.pc.card, archColors, fixed)) continue
            if (st.canAdd(item)) st.add(item)
        }
        // Phase 4 — relax bucket caps.
        for (item in scored) {
            if (st.deck.size >= nonlandTarget) break
            if (item.pc.instanceId in st.chosen || !castable(item.pc.card, archColors, fixed)) continue
            if ((st.copies[item.pc.card.name] ?: 0) < copyCap(item.pc.card)) st.add(item)
        }
        // No castability-relaxed phase: a pool too thin in these colours leaves the deck short, the
        // splash passes get first claim on the room ([splashPass], then [shortfallSplash]), and
        // [buildManabase] covers whatever is left with basics. An uncastable card is a dead draw.

        creatureFloor(st, scored, archColors, fixed)
        val bombSplash = if (allowBombSplash) splashPass(st, scored, poolLands, archColors, fixed) else null
        // Completion keeps the colours the player locked; only a fresh build may splash for depth.
        val splashColor = if (forced.isEmpty()) shortfallSplash(st, scored, archColors, bombSplash, fixed) else bombSplash

        val deckColors = if (splashColor != null) archColors + splashColor else archColors
        val chosenCards = st.deck.map { it.pc }
        val mana = buildManabase(chosenCards, poolLands, deckColors, splashColor)
        val includedIds = (chosenCards.map { it.instanceId } + mana.usefulPoolLands.map { it.instanceId }).toSet()
        val fullDeck = chosenCards.map { it.card } + mana.usefulPoolLands.map { it.card } + basics(mana.basicsNeeded).map { it.card }
        val final = deckScorer.scoreDeck(fullDeck)
        return DraftsimBuild(archName, deckColors, final.score, final.manaBaseScore, includedIds, mana.basicsNeeded, splashColor, final.castablePower)
    }

    /**
     * A deck the pool couldn't fill in [archColors] would otherwise make up the gap in basics — 22
     * lands beside 18 spells, which floods (2026-10-31 game 2d31a409). Before that, take the best
     * cards a light splash makes castable — one plain pip of one extra colour, nothing else off-colour,
     * on a card of mana value [SPLASH_MIN_MANA_VALUE] or more or a removal spell — until the deck runs
     * at most one land over the shape's count. A bomb splash already chosen
     * ([bombSplash]) fixes the colour; a three-colour shell takes no fourth. At most
     * [SPLASH_CARDS_PER_23] cards per 23 spells: a pair too thin for that is the wrong pair, and a
     * hypothesis with nothing castable must not turn its "splash" into the whole deck.
     */
    private fun shortfallSplash(
        st: BuildState, scored: List<Scored>, archColors: List<String>, bombSplash: String?, fixed: Set<String>,
    ): String? {
        val need = minOf(nonlandTarget - 1 - st.deck.size, nonlandTarget * SPLASH_CARDS_PER_23 / 23)
        if (need <= 0 || archColors.size >= 3) return bombSplash
        fun candidates(color: String): List<Scored> {
            val copies = HashMap<String, Int>()
            return scored.filter { item ->
                val card = item.pc.card
                item.pc.instanceId !in st.chosen && !ops.isLand(card) && !castable(card, archColors, fixed) &&
                    castable(card, archColors + color, fixed) &&
                    DraftsimMana.offPips(card.manaCost, archColors) == 1 &&
                    (card.cmc >= SPLASH_MIN_MANA_VALUE || isRemoval(card)) &&
                    ((st.copies[card.name] ?: 0) + (copies[card.name] ?: 0) < copyCap(card))
                        .also { ok -> if (ok) copies[card.name] = (copies[card.name] ?: 0) + 1 }
            }.take(need)
        }
        val color = bombSplash ?: COLOR_TO_BASIC.keys.filter { it !in archColors }
            .maxByOrNull { c -> candidates(c).sumOf { it.total } }
            ?: return null
        val picks = candidates(color)
        if (picks.isEmpty()) return bombSplash
        picks.forEach(st::add)
        return color
    }

    /**
     * §1.6 creature floor: swap weakest non-creature non-removal cards for the best *castable*
     * creatures. Only on-colour creatures qualify — otherwise a pool short on creatures in [colors]
     * swaps in the highest-scored off-colour one (a black-green rare in a white-blue deck).
     */
    private fun creatureFloor(st: BuildState, scored: List<Scored>, colors: List<String>, fixed: Set<String>) {
        if (st.creatures >= shape.creatureFloor) return
        val candidates = scored.filter {
            ops.isCreature(it.pc.card) && it.pc.instanceId !in st.chosen && castable(it.pc.card, colors, fixed) &&
                (st.copies[it.pc.card.name] ?: 0) < copyCap(it.pc.card)
        }
        val victims = st.deck.filter { !ops.isCreature(it.pc.card) && !isRemoval(it.pc.card) && it.pc.instanceId !in st.forced }.sortedBy { it.total }
        val k = minOf(shape.creatureFloor - st.creatures, victims.size, candidates.size)
        for (x in 0 until k) { st.remove(victims[x]); st.add(candidates[x]) }
    }

    /**
     * §1.7 splash pass: add up to [SPLASH_MAX_CARDS] cards of one off colour — bombs, and removal
     * rated [SPLASH_REMOVAL] or better — each needing a single pip of it, or swap them for the weakest
     * cards, when the pool holds [SPLASH_MIN_FIXING] worth of fixing for the colour. The bundle also
     * required the set's archetype table to flag the card `splashable`; few sets ship a table, so
     * outside them no deck ever splashed. Whether a splash pays is now weighed against the same pair
     * unsplashed ([buildDecks], [SPLASH_MIN_GAIN]).
     */
    private fun splashPass(
        st: BuildState, scored: List<Scored>, poolLands: List<DraftsimPoolCard>, archColors: List<String>, fixed: Set<String>,
    ): String? {
        // Two colors plus a light splash is the cap: a three-color shell gets no fourth.
        if (archColors.size >= 3) return null
        val d = archColors.toSet()
        var splashColor: String? = null
        var taken = 0
        val poolCards = poolLands.map { it.card } + scored.map { it.pc.card }
        fun poolFixes(color: String) = ops.fixingFor(color, poolCards) >= SPLASH_MIN_FIXING
        val eligible = scored.filter {
            val card = it.pc.card
            val rating = ops.ratingOrDefault(card)
            it.pc.instanceId !in st.chosen && !ops.isLand(card) && !castable(card, archColors, fixed) &&
                (rating >= BOMB || (isRemoval(card) && rating >= SPLASH_REMOVAL)) &&
                ops.colorsOf(card).count { c -> c !in d } == 1 &&
                // Only a single off-color pip splashes: a {2}{B}{B} card off three Swamps is a dead draw.
                DraftsimMana.offPips(card.manaCost, archColors) == 1 &&
                poolFixes(ops.colorsOf(card).first { c -> c !in d }) &&
                castable(card, archColors + ops.colorsOf(card).first { c -> c !in d }, fixed)
        }.sortedByDescending { ops.ratingOrDefault(it.pc.card) }

        for (item in eligible) {
            if (taken >= SPLASH_MAX_CARDS) break
            val k = ops.colorsOf(item.pc.card).first { it !in d }
            if (splashColor != null && k != splashColor) continue
            if (st.deck.size < nonlandTarget) { st.add(item); splashColor = k; taken++ } else {
                val weakest = st.deck.filter { !isRemoval(it.pc.card) && it.pc.instanceId !in st.forced }.minByOrNull { it.total } ?: break
                if (item.rawRating > weakest.rawRating) { st.remove(weakest); st.add(item); splashColor = k; taken++ } else break
            }
        }
        return splashColor
    }

    // =========================================================================
    // Tm — manabase builder
    // =========================================================================

    private data class Manabase(
        val usefulPoolLands: List<DraftsimPoolCard>, val basicsNeeded: Map<String, Int>,
    )

    private fun buildManabase(
        deckCards: List<DraftsimPoolCard>, poolLands: List<DraftsimPoolCard>, forcedColors: List<String>, splashColor: String? = null,
    ): Manabase {
        // A deck the pool couldn't fill with castable spells makes up the shortfall in lands, so it
        // still reaches the shape's total. A fresh build splashes first ([shortfallSplash]), so this
        // runs past one extra land only when the pool has nothing castable left at all.
        val lands = landTarget + max(0, nonlandTarget - deckCards.size)
        // §3.1 allowed set.
        val a: Set<String> = if (forcedColors.isNotEmpty()) forcedColors.toSet() else {
            val pips = HashMap<String, Double>()
            for (pc in deckCards) DraftsimMana.pipCounts(pc.card.manaCost).forEach { (c, v) -> pips[c] = (pips[c] ?: 0.0) + v }
            pips.keys.ifEmpty { deckCards.flatMap { ops.colorsOf(it.card) }.toSet() }.toSet()
        }
        // §3.2 pip demand + emergent colors. Which colors emerge reads the raw pip count; the basic
        // split reads [PipDemand.weight] — double and triple pips and early drops weigh more than
        // their count, so a {1}{G}{G}{G} four-drop isn't left on three Forests.
        val demand = HashMap<String, Double>()
        val weighted = HashMap<String, Double>()
        for (pc in deckCards) DraftsimMana.pipCounts(pc.card.manaCost, a).forEach { (c, v) ->
            demand[c] = (demand[c] ?: 0.0) + v
            weighted[c] = (weighted[c] ?: 0.0) + PipDemand.weight(v, pc.card.cmc)
        }
        val deckColorSet = HashSet(a)
        if (forcedColors.isEmpty()) demand.filterValues { it >= 2 }.keys.forEach { deckColorSet += it }
        // §3.3 useful pool lands (cap 17).
        // Lands that fetch a basic go after the ones that make their mana, and stop at half the lands:
        // they find only the basics the deck runs, so ten of them beside seven basics run dry.
        val fitting = poolLands.filter { ops.landFits(it.card, deckColorSet) }
        val (fetchers, makers) = fitting.partition { it.card.fetchesBasic }
        val coloredLands = (makers + fetchers.take(lands / 2)).take(lands)
        // §3.3b `{C}` pips: no basic pays them, only the pool's colorless lands — Wastes, a
        // colorless utility land — so a deck with a `{C}` card plays as many as
        // [DraftsimMana.colorlessSourcesWanted] asks, and a deck with none plays none.
        val colorlessWanted = DraftsimMana.colorlessSourcesWanted(deckCards.map { it.card })
        val colorlessHeld = coloredLands.count { it.card.makesColorless }
        val colorlessLands = poolLands.filter { it.card.makesColorless && it !in coloredLands }
            .take(max(0, colorlessWanted - colorlessHeld))
        val manaLands = (coloredLands + colorlessLands).take(lands)

        // Basics only ever fix the deck's committed colors ([deckColorSet]) — never an off-color card
        // the deck holds anyway (a hybrid, or a card the player locked). `pipCounts` always counts plain
        // colored pips even when they fall outside the allowed set, so a {W} card in an RU build would
        // otherwise leak White demand and have `splashFloor` fabricate Plains the deck can't use — a
        // manabase whose colors no longer match the build's reported [forcedColors].
        val basicDemand = demand.filterKeys { it in deckColorSet }.ifEmpty { demand }

        // §3.4 allocate basics by weighted pip demand, raised to each color's source floor (what its
        // most demanding card needs, [PipDemand.sourcesNeeded]) where another color has room. A
        // splash colour has no such floor — it would claim a main colour's share of the lands — and
        // gets its few sources from §3.5 instead.
        //
        // A colour more than [LIGHT_COLOR_CARDS] cards need is a main colour however light each of
        // its pips is, and gets at least [MAIN_COLOR_SOURCES_PER_17]: a one-pip card's floor is a
        // splash's six, and a red-green deck with eight one-pip green cards came out on six Forests
        // because the floor only ever looked at the hungriest card.
        val mainColorFloor = ceil(MAIN_COLOR_SOURCES_PER_17 * lands / 17.0).toInt()
        val floors = basicDemand.keys.filter { it != splashColor }.associateWith { color ->
            val needing = deckCards.count { (DraftsimMana.castRequirement(it.card.manaCost).plainPips[color] ?: 0) > 0 }
            val hungriest = deckCards.maxOfOrNull { pc ->
                val pips = DraftsimMana.castRequirement(pc.card.manaCost).plainPips[color] ?: 0
                PipDemand.sourcesNeeded(pips.toDouble(), lands)
            } ?: 0
            if (needing > LIGHT_COLOR_CARDS) max(hungriest, mainColorFloor) else hungriest
        }
        // §3.4b lands that want each other (the Urza lands, Loci) take the slots no colour's floor
        // claims, and only as an assembled set. A splash has already spent that room.
        val claimed = floors.entries.sumOf { (color, floor) -> max(0, floor - manaLands.count { color in landFixing(it) }) }
        val landSets = if (splashColor != null) emptyList() else
            synergy.landSets(poolLands - manaLands.toSet(), manaLands, room = lands - manaLands.size - claimed)
        val usefulLands = manaLands + landSets
        val basicsCount = max(0, lands - usefulLands.size)
        val basics = PipDemand.allocate(
            basicDemand.keys.associateWith { weighted[it] ?: 0.0 }, basicsCount, floors,
        ) { color -> usefulLands.count { land -> color in landFixing(land) } }
        // §3.5 splash floor for demanded colors beyond the top 2.
        splashFloor(basics, basicDemand, weighted, deckCards, usefulLands)
        lightColorCap(basics, basicDemand, deckCards, usefulLands, splashColor)
        // §3.6 trim to 17 total.
        trimLands(basics, usefulLands.size, lands)

        return Manabase(usefulLands, basics.filterValues { it > 0 })
    }

    /** The colors a pool land fixes: its archetype-table fixing, else its colors or identity. */
    private fun landFixing(land: DraftsimPoolCard): List<String> = ops.fixingOf(land.card)

    /**
     * §3.5: each demanded colour beyond the top two gets its hungriest card's pips plus three sources,
     * taken one basic at a time from the colour with the most sources per point of [weighted] demand.
     * Taking them from the biggest basic count instead robbed the main colour: a blue deck with five
     * white cards and a black splash came out on 6 Islands beside 7 Plains (2026-11-02 game 081b5dc2),
     * one {4}{W}{W} card having already raised white to the main colour's floor.
     */
    private fun splashFloor(
        basics: MutableMap<String, Int>,
        demand: Map<String, Double>,
        weighted: Map<String, Double>,
        deckCards: List<DraftsimPoolCard>,
        usefulLands: List<DraftsimPoolCard>,
    ) {
        fun sources(color: String) = (basics[color] ?: 0) + usefulLands.count { land -> color in landFixing(land) }
        val demanded = demand.filterValues { it > 0 }.entries.sortedByDescending { it.value }.map { it.key }
        if (demanded.size <= 2) return
        for (color in demanded.drop(2)) {
            val maxReq = deckCards.maxOfOrNull { DraftsimMana.pipCounts(it.card.manaCost).getOrDefault(color, 0.0) } ?: 0.0
            if (maxReq <= 0) continue
            val target = maxReq + 3
            val landFix = usefulLands.count { land -> color in landFixing(land) }
            val have = landFix + (basics[color] ?: 0)
            var shortfall = (target - have).toInt()
            while (shortfall > 0) {
                val donor = basics.entries.filter { it.key != color && it.value > 0 }
                    .maxByOrNull { sources(it.key) / max(weighted[it.key] ?: 0.0, 1e-9) } ?: break
                basics[donor.key] = donor.value - 1
                basics[color] = (basics[color] ?: 0) + 1
                shortfall--
            }
        }
    }

    /**
     * A colour only [LIGHT_COLOR_CARDS] or fewer cards strictly need (plain pips — a hybrid pip the
     * other colour pays doesn't count) is a splash in all but name: hold its sources to what a splash
     * gets — its hungriest card's pips plus three, counting the pool lands that make it — and hand the
     * rest to the colour that needs them. Without this, a near mono-white BLB deck with Mabel and one
     * Agate Assault ran six Mountains, because each colour's floor is set by its most demanding card
     * whether one card asks or twelve do.
     */
    private fun lightColorCap(
        basics: MutableMap<String, Int>,
        demand: Map<String, Double>,
        deckCards: List<DraftsimPoolCard>,
        usefulLands: List<DraftsimPoolCard>,
        splashColor: String?,
    ) {
        if (basics.count { it.value > 0 } < 2) return
        val needing = demand.keys.associateWith { color ->
            deckCards.filter { (DraftsimMana.castRequirement(it.card.manaCost).plainPips[color] ?: 0) > 0 }
        }
        for (color in demand.keys) {
            if (color == splashColor) continue
            val cards = needing.getValue(color)
            if (cards.isEmpty() || cards.size > LIGHT_COLOR_CARDS) continue
            val main = demand.keys.filter { it != color && needing.getValue(it).size > LIGHT_COLOR_CARDS }
                .maxByOrNull { demand.getValue(it) } ?: continue
            val maxPips = cards.maxOf { DraftsimMana.castRequirement(it.card.manaCost).plainPips[color] ?: 0 }
            val target = maxPips + (LIGHT_COLOR_EXTRA_SOURCES_PER_17 * landTarget + 8) / 17
            val fromLands = usefulLands.count { color in landFixing(it) }
            var excess = fromLands + (basics[color] ?: 0) - target
            while (excess > 0 && (basics[color] ?: 0) > 0) {
                basics[color] = basics.getValue(color) - 1
                basics[main] = (basics[main] ?: 0) + 1
                excess--
            }
        }
    }

    private fun trimLands(basics: MutableMap<String, Int>, usefulCount: Int, lands: Int) {
        var excess = usefulCount + basics.values.sum() - lands
        while (excess > 0) {
            val biggest = basics.entries.filter { it.value > 0 }.maxByOrNull { it.value } ?: break
            basics[biggest.key] = biggest.value - 1
            excess--
        }
    }

    // =========================================================================
    // ek — post-build refinement (hill climbing)
    // =========================================================================

    private fun refine(build: DraftsimBuild, pool: List<DraftsimPoolCard>, iterations: Int = 3, forced: Set<String> = emptySet()): DraftsimBuild {
        val chosen = build.deckInstanceIds.toHashSet()
        val deckNonland = pool.filter { it.instanceId in chosen && !ops.isLand(it.card) }.toMutableList()
        val poolLands = pool.filter { isPoolLand(it.card) }
        val playableLands = poolLands.map { it.card }.filter { ops.landFits(it, build.colors) }
        var best = deckScorer.scoreNonlandSet(deckNonland.map { it.card }, playableLands)
        val fixed = activationFixing(poolLands)
        val mainColors = build.colors.filter { it != build.splashColor }

        repeat(iterations) {
            // A splash keeps the cards it was taken for: refining adds only main-colour cards, or the
            // splash would grow past what its few sources carry.
            val candidates = pool.filter {
                it.instanceId !in chosen && !ops.isLand(it.card) && castable(it.card, mainColors, fixed)
            }
            if (candidates.isEmpty()) return@repeat
            val worstFirst = deckNonland.filter { it.instanceId !in forced }.sortedBy { ops.ratingOrDefault(it.card) }
            val bestFirst = candidates.sortedByDescending { ops.ratingOrDefault(it.card) }
            var improved = false
            outer@ for (out in worstFirst) {
                for (inn in bestFirst) {
                    if (ops.ratingOrDefault(inn.card) < ops.ratingOrDefault(out.card) - 0.5) break
                    val trial = deckNonland.filter { it != out } + inn
                    if (deckScorer.scoreNonlandSet(trial.map { it.card }, playableLands) > best + 0.01) {
                        chosen -= out.instanceId; chosen += inn.instanceId
                        deckNonland -= out; deckNonland += inn
                        best = deckScorer.scoreNonlandSet(deckNonland.map { it.card }, playableLands)
                        improved = true
                        break@outer
                    }
                }
            }
            if (!improved) return@repeat
        }

        val mana = buildManabase(deckNonland, poolLands, build.colors, build.splashColor)
        val deckIds = (deckNonland.map { it.instanceId } + mana.usefulPoolLands.map { it.instanceId }).toSet()
        val fullDeck = deckNonland.map { it.card } + mana.usefulPoolLands.map { it.card } + basics(mana.basicsNeeded).map { it.card }
        val final = deckScorer.scoreDeck(fullDeck)
        return build.copy(
            score = final.score, manaBaseScore = final.manaBaseScore, deckInstanceIds = deckIds,
            basicsNeeded = mana.basicsNeeded, castablePower = final.castablePower,
        )
    }

    // =========================================================================
    // SX — sealed "good stuff" splash build
    // =========================================================================

    /**
     * The three-color splash build, reachable only from `mode = "sealed"`. Its own counts (top-16
     * shell, 15 good-stuff picks, 7 removal) stay at the ported limited numbers: a three-color shell
     * off an all-basics manabase is the wrong shape for constructed, so the constructed path builds
     * in `"draft"` mode and never gets here.
     */
    private fun goodStuffBuild(pool: List<DraftsimPoolCard>): DraftsimBuild? {
        val nonlandPC = pool.filter { !ops.isLand(it.card) }
        val poolLands = pool.filter { isPoolLand(it.card) }
        val fixed = activationFixing(poolLands)

        // 1. best 3-color shell by top-16 raw ratings.
        var bestCombo: Pair<String, String>? = null
        var bestTop: List<DraftsimPoolCard> = emptyList()
        var bestSum = Double.NEGATIVE_INFINITY
        for (combo in THREE_COLOR) {
            val colors = combo.first.map { it.toString() }
            val top = nonlandPC.filter { castable(it.card, colors, fixed) }
                .sortedByDescending { ops.ratingOrDefault(it.card) }.take(16)
            val sum = top.sumOf { ops.ratingOrDefault(it.card) }
            if (sum > bestSum) { bestSum = sum; bestCombo = combo; bestTop = top }
        }
        val combo = bestCombo ?: return null
        if (bestTop.size < 10) return null
        val colors = combo.first.map { it.toString() }
        val name = "${combo.second} Good Stuff"

        // 2. score all nonland as if forced into this shell.
        val forcedMap = mapOf(name to colors)
        val nonlandCards = nonlandPC.map { it.card }
        val playableLands = poolLands.map { it.card }.filter { ops.landFits(it, colors) }
        val scored = nonlandPC.map { pc ->
            Scored(pc, scorer.score(pc.card, nonlandCards, forcedMap, removalFlag = true, forcedArch = name, lands = playableLands))
        }.sortedWith(compareByDescending<Scored> { it.total }.thenByDescending { it.rawRating })

        // 3. greedy fill 23.
        val st = BuildState()
        val topIds = bestTop.map { it.instanceId }.toHashSet()
        var topTaken = 0
        for (item in scored) {
            if (topTaken >= 15 || st.deck.size >= nonlandTarget) break
            if (item.pc.instanceId in topIds && item.pc.instanceId !in st.chosen && castable(item.pc.card, colors, fixed) && st.canAdd(item)) {
                st.add(item); topTaken++
            }
        }
        var removalTaken = 0
        for (item in scored) {
            if (removalTaken >= 7 || st.deck.size >= nonlandTarget) break
            if (isRemoval(item.pc.card) && item.pc.instanceId !in st.chosen && castable(item.pc.card, colors, fixed) && st.canAdd(item)) {
                st.add(item); removalTaken++
            }
        }
        for (item in scored) { if (st.deck.size >= nonlandTarget) break; if (item.pc.instanceId !in st.chosen && castable(item.pc.card, colors, fixed) && st.canAdd(item)) st.add(item) }
        for (item in scored) { if (st.deck.size >= nonlandTarget) break; if (item.pc.instanceId !in st.chosen && castable(item.pc.card, colors, fixed) && (st.copies[item.pc.card.name] ?: 0) < copyCap(item.pc.card)) st.add(item) }

        creatureFloor(st, scored, colors, fixed)

        val chosenCards = st.deck.map { it.pc }
        val mana = buildManabase(chosenCards, poolLands, colors)
        val includedIds = (chosenCards.map { it.instanceId } + mana.usefulPoolLands.map { it.instanceId }).toSet()
        val fullDeck = chosenCards.map { it.card } + mana.usefulPoolLands.map { it.card } + basics(mana.basicsNeeded).map { it.card }
        val final = deckScorer.scoreDeck(fullDeck)
        return DraftsimBuild(name, colors, final.score, final.manaBaseScore, includedIds, mana.basicsNeeded, castablePower = final.castablePower)
    }
}

/** The ten three-color guild shells, shared with the deck scorer's good-stuff ranking. */
internal object DraftsimDeckScorerGuilds {
    val THREE_COLOR = listOf(
        "WUB" to "Esper", "WUR" to "Jeskai", "WUG" to "Bant", "WBR" to "Mardu", "WBG" to "Abzan",
        "WRG" to "Naya", "UBR" to "Grixis", "UBG" to "Sultai", "URG" to "Temur", "BRG" to "Jund",
    )
}
