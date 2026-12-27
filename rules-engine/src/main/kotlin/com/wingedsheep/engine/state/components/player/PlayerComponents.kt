package com.wingedsheep.engine.state.components.player

import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.FlashGrantScope
import com.wingedsheep.sdk.scripting.effects.CombatDeclaration
import com.wingedsheep.sdk.scripting.effects.HijackScope
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.ConvertEmptyingMana
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.engine.mechanics.mana.consume
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Mana pool for a player.
 */
@Serializable
data class ManaPoolComponent(
    val white: Int = 0,
    val blue: Int = 0,
    val black: Int = 0,
    val red: Int = 0,
    val green: Int = 0,
    val colorless: Int = 0,
    val restrictedMana: List<RestrictedManaEntry> = emptyList(),
    /**
     * Provenance of the unrestricted mana currently floating in the pool, tracked so payoffs can
     * ask "which kind of source produced the mana spent to cast this?".
     *
     * [manaBySubtype] maps each producing-source subtype to how many floating mana units carry it
     * (a Treasure token adds to `Subtype.TREASURE`, a Cave land to `Subtype.CAVE`, …); [manaBySource]
     * maps each producing source's entity id to how many floating units it produced. Both are
     * snapshotted at production ([ManaProvenanceTracker]) — a Treasure sacrificed to pay its own
     * `{T}, Sacrifice` cost is gone by the time the mana is spent, so the tag can't be re-derived
     * later. Both are fungible counts (no color/position); when mana is spent for a spell,
     * [CastPaymentProcessor] consumes from them proportional to the unrestricted mana taken from the
     * pool and records what was consumed on the spell (`SpentManaProvenance`). A single unit from a
     * multi-subtype source contributes to each of its subtypes, so a subtype count can exceed the
     * total floating mana. Both maps clear whenever the pool empties.
     *
     * Generalizes the legacy Treasure-only counter: `manaBySubtype[Subtype.TREASURE]` is the old
     * `treasureMana`. Powers Alchemist's Talent level 3, Bat Colony, and the LCI mana-source lands.
     */
    val manaBySubtype: Map<com.wingedsheep.sdk.core.Subtype, Int> = emptyMap(),
    val manaBySource: Map<EntityId, Int> = emptyMap(),
    /**
     * Producing-source card type → floating units carrying it (Inga and Esika: "mana from
     * creatures"). Same snapshot-at-production, proportional-consumption rules as [manaBySubtype].
     */
    val manaByCardType: Map<com.wingedsheep.sdk.core.CardType, Int> = emptyMap(),
    /**
     * Floating units per color (and [snowColorless]) produced by a snow source — the mana a `{S}`
     * pip demands (CR 107.4h). Exact, not proportional: see
     * [com.wingedsheep.engine.mechanics.mana.ManaPool.snowMana] for the invariant and spend order.
     */
    val snowMana: Map<Color, Int> = emptyMap(),
    /** Exact source snapshots, grouped with each unrestricted unit’s actual color. */
    val manaUnits: List<com.wingedsheep.engine.mechanics.mana.ManaUnit> = emptyList(),
    val snowColorless: Int = 0
) : Component {
    /**
     * Add mana of a specific color.
     */
    fun add(color: Color, amount: Int = 1): ManaPoolComponent = when (color) {
        Color.WHITE -> copy(white = white + amount)
        Color.BLUE -> copy(blue = blue + amount)
        Color.BLACK -> copy(black = black + amount)
        Color.RED -> copy(red = red + amount)
        Color.GREEN -> copy(green = green + amount)
    }

    /**
     * Add colorless mana.
     */
    fun addColorless(amount: Int): ManaPoolComponent =
        copy(colorless = colorless + amount)

    /** Add mana of [color], or colorless mana when [color] is null. */
    fun addOf(color: Color?, amount: Int): ManaPoolComponent =
        if (color == null) addColorless(amount) else add(color, amount)

    /**
     * Get mana of a specific color.
     */
    fun getAmount(color: Color): Int = when (color) {
        Color.WHITE -> white
        Color.BLUE -> blue
        Color.BLACK -> black
        Color.RED -> red
        Color.GREEN -> green
    }

    /**
     * Remove mana of a specific color.
     */
    fun spend(color: Color, amount: Int = 1): ManaPoolComponent? {
        val current = getAmount(color)
        if (current < amount) return null
        val spent = when (color) {
            Color.WHITE -> copy(white = white - amount)
            Color.BLUE -> copy(blue = blue - amount)
            Color.BLACK -> copy(black = black - amount)
            Color.RED -> copy(red = red - amount)
            Color.GREEN -> copy(green = green - amount)
        }
        // Non-snow units go first, so the snow mark only shrinks once no plain unit is left.
        val snow = snowMana[color] ?: 0
        val left = current - amount
        val snowSpent = (snow - left).coerceAtLeast(0)
        val tagged = spent.copy(manaUnits = manaUnits.consume(color, amount - snowSpent, snowSpent))
        return if (snowSpent == 0) tagged
        else tagged.copy(snowMana = if (left > 0) snowMana + (color to left) else snowMana - color)
    }

    /**
     * Spend colorless mana.
     */
    fun spendColorless(amount: Int): ManaPoolComponent? =
        if (colorless >= amount) copy(colorless = colorless - amount,
            snowColorless = minOf(snowColorless, colorless - amount),
            manaUnits = manaUnits.consume(null,
                amount - (snowColorless - (colorless - amount)).coerceAtLeast(0),
                (snowColorless - (colorless - amount)).coerceAtLeast(0))) else null

    /** Floating units that came from a snow source. */
    val snowTotal: Int get() = snowColorless + snowMana.values.sum()

    /**
     * Mark [amount] of the floating units of [color] (null = colorless) as snow mana — produced by
     * a snow source (CR 107.4h). The mana must already be in the pool; the mark is capped at it.
     */
    fun markSnow(color: Color?, amount: Int): ManaPoolComponent {
        if (amount <= 0) return this
        return if (color == null) copy(snowColorless = minOf(colorless, snowColorless + amount))
        else copy(snowMana = snowMana + (color to minOf(getAmount(color), (snowMana[color] ?: 0) + amount)))
    }

    /**
     * Total mana available.
     */
    val total: Int get() = white + blue + black + red + green + colorless + restrictedMana.size

    /**
     * Add mana provenance tags for [amount] units produced by the source [tag] describes.
     * Increments the per-source counter and each per-subtype / per-card-type counter. See [ManaProvenanceTracker].
     */
    fun withProvenance(tag: ManaSourceTag, amount: Int): ManaPoolComponent {
        if (amount <= 0) return this
        val newBySource = manaBySource + (tag.sourceId to ((manaBySource[tag.sourceId] ?: 0) + amount))
        val newBySubtype = if (tag.subtypes.isEmpty()) manaBySubtype else buildMap {
            putAll(manaBySubtype)
            tag.subtypes.forEach { put(it, (get(it) ?: 0) + amount) }
        }
        val newByCardType = if (tag.cardTypes.isEmpty()) manaByCardType else buildMap {
            putAll(manaByCardType)
            tag.cardTypes.forEach { put(it, (get(it) ?: 0) + amount) }
        }
        return copy(manaBySubtype = newBySubtype, manaBySource = newBySource, manaByCardType = newByCardType)
    }

    /**
     * Tag the last [amount] restricted entries — the ones a mana effect just appended — with the
     * producing source, so restricted mana answers provenance questions like unrestricted mana does.
     */
    fun withRestrictedProvenance(tag: ManaSourceTag, amount: Int): ManaPoolComponent {
        if (amount <= 0 || restrictedMana.isEmpty()) return this
        val firstTagged = (restrictedMana.size - amount).coerceAtLeast(0)
        return copy(restrictedMana = restrictedMana.mapIndexed { i, entry ->
            if (i >= firstTagged) entry.copy(source = tag) else entry
        })
    }

    /**
     * Check if pool is empty. Includes the provenance tags so a stale tag without backing mana
     * still triggers the end-of-step pool reset.
     */
    val isEmpty: Boolean get() = total == 0 && manaBySubtype.isEmpty() && manaBySource.isEmpty() && manaByCardType.isEmpty() && manaUnits.isEmpty()

    /**
     * Add restricted mana to the pool.
     * Each unit of restricted mana is tracked individually with its restriction.
     */
    fun addRestricted(
        color: Color?,
        amount: Int,
        restriction: ManaRestriction,
        riders: Set<ManaSpellRider> = emptySet(),
        expiry: ManaExpiry = ManaExpiry.END_OF_TURN
    ): ManaPoolComponent {
        val entries = (1..amount).map { RestrictedManaEntry(color, restriction, riders, expiry) }
        return copy(restrictedMana = restrictedMana + entries)
    }

    /**
     * Remove every restricted-mana entry whose expiry matches [expiry]. Used to discard
     * combat-duration mana ([ManaExpiry.END_OF_COMBAT], firebending) when combat ends,
     * without disturbing ordinary mana that persists to end of turn.
     */
    fun clearExpired(expiry: ManaExpiry): ManaPoolComponent =
        copy(restrictedMana = restrictedMana.filterNot { it.expiry == expiry })

    /**
     * Convert every restricted-mana entry whose expiry matches [expiry] into mana of [color] instead
     * of discarding it (Ozai, the Phoenix King: firebending mana that would be lost as combat ends
     * "becomes red instead", CR 614.1a). Only the colour and the expiry change: the entry keeps its
     * spend restriction and riders (Omnath, Locus of All ruling) and now lasts as ordinary mana until
     * the next mana-loss point. Ordinary mana and other-expiry restricted entries are untouched; a
     * pool with no matching entries is unchanged.
     */
    fun convertExpired(expiry: ManaExpiry, color: Color?): ManaPoolComponent {
        if (restrictedMana.none { it.expiry == expiry }) return this
        val (converting, kept) = restrictedMana.partition { it.expiry == expiry }
        return copy(restrictedMana = kept).withConverted(converting, color)
    }

    /**
     * Add [entries] back recoloured to [color] (null: colorless) as ordinary (end-of-turn) mana. An entry that carries
     * a real restriction or a rider stays a restricted entry — only its colour changes; one that was
     * only stored restricted to carry an expiry (`AnySpend`, no riders — firebending) becomes plain
     * mana of [color].
     */
    private fun withConverted(entries: List<RestrictedManaEntry>, color: Color?): ManaPoolComponent {
        val (plain, restricted) = entries.partition { it.restriction == ManaRestriction.AnySpend && it.riders.isEmpty() }
        val recoloured = restricted.map { it.copy(color = color, expiry = ManaExpiry.END_OF_TURN) }
        return copy(restrictedMana = restrictedMana + recoloured,
            manaUnits = manaUnits + plain.mapNotNull { entry -> entry.source?.let {
                com.wingedsheep.engine.mechanics.mana.ManaUnit(color, it)
            } }).let { if (plain.isNotEmpty()) it.addOf(color, plain.size).markSnow(color,
                plain.count { entry -> entry.source?.isSnow == true }) else it }
    }

    /**
     * End "until end of turn, you don't lose this mana" (CR 514.2 — cleanup ends until-end-of-turn
     * effects): every [ManaExpiry.KEPT_UNTIL_END_OF_TURN] entry becomes ordinary mana, so the cleanup
     * step's own emptying takes it. A pool with no such entries is unchanged.
     */
    fun expireTurnKeptMana(): ManaPoolComponent {
        if (restrictedMana.none { it.expiry == ManaExpiry.KEPT_UNTIL_END_OF_TURN }) return this
        return copy(restrictedMana = restrictedMana.map {
            if (it.expiry == ManaExpiry.KEPT_UNTIL_END_OF_TURN) it.copy(expiry = ManaExpiry.END_OF_TURN) else it
        })
    }

    /**
     * Empty the mana pool.
     */
    fun empty(): ManaPoolComponent = ManaPoolComponent()

    /**
     * Add every unit of [other] to this pool, unchanged: colour, restriction, riders, expiry, snow
     * mark and provenance all travel with the mana ("you add the mana lost this way" — Drain Power).
     * Per-activation spending obligations belong to the player who activated, so they don't.
     */
    fun plus(other: ManaPoolComponent): ManaPoolComponent = ManaPoolComponent(
        white = white + other.white,
        blue = blue + other.blue,
        black = black + other.black,
        red = red + other.red,
        green = green + other.green,
        colorless = colorless + other.colorless,
        restrictedMana = restrictedMana + other.restrictedMana.map { it.copy(obligationIds = emptySet()) },
        manaBySubtype = sumCounts(manaBySubtype, other.manaBySubtype),
        manaBySource = sumCounts(manaBySource, other.manaBySource),
        manaByCardType = sumCounts(manaByCardType, other.manaByCardType),
        snowMana = sumCounts(snowMana, other.snowMana),
        manaUnits = manaUnits + other.manaUnits,
        snowColorless = snowColorless + other.snowColorless
    )

    /** Every colored unit as [color] instead; colorless mana, restrictions, snow and provenance stay. */
    fun withColoredManaAs(color: Color): ManaPoolComponent = copy(
        white = 0, blue = 0, black = 0, red = 0, green = 0,
        snowMana = emptyMap(),
        manaUnits = manaUnits.map { if (it.color == null) it else it.copy(color = color) },
        restrictedMana = restrictedMana.map { if (it.color == null) it else it.copy(color = color) },
    ).add(color, white + blue + black + red + green).markSnow(color, snowMana.values.sum())

    private fun <K> sumCounts(a: Map<K, Int>, b: Map<K, Int>): Map<K, Int> =
        if (b.isEmpty()) a else a + b.mapValues { (k, v) -> (a[k] ?: 0) + v }

    /**
     * Empty the pool as a step or phase ends (CR 500.5 / 703.4q), the engine's turn-based
     * mana-loss action. This is the single emptying primitive for every mana-loss point, applying
     * the per-player mana-loss statics:
     *  - [convertTo] non-null ([com.wingedsheep.sdk.scripting.ConvertEmptyingMana] — Ozai, the Phoenix
     *    King to red; Omnath, Locus of All to black; Kruphix, God of Horizons to colorless): the
     *    would-be-lost mana becomes its [ConvertEmptyingMana.color] instead of emptying (CR 614.1a). Plain and colorless mana becomes that many plain mana of
     *    [convertTo]; a restricted entry is recoloured but keeps its restriction and riders (Omnath's
     *    ruling), so conversion never frees mana from a spending restriction.
     *  - [retain] non-empty (The Last Agni Kai, [RetainUnspentManaComponent]): mana of those colours —
     *    plain counters and same-colour ordinary restricted entries — survives; everything else empties.
     *  - neither: the ordinary mana empties.
     * [convertTo] takes precedence over [retain] (the conversion fully replaces the loss).
     *
     * **Firebending and turn-duration mana are preserved.** Restricted entries with
     * [ManaExpiry.END_OF_COMBAT] "last until end of combat", not until the end of each step — so they
     * survive every step/phase-end emptying within combat and are handled instead by
     * `CombatManager.endCombat`. [ManaExpiry.KEPT_UNTIL_END_OF_TURN] entries ("until end of turn, you
     * don't lose this mana as steps and phases end" — Brazen Collector) likewise survive; end-of-turn
     * cleanup downgrades them via [expireTurnKeptMana] before its own emptying. Only ordinary
     * ([ManaExpiry.END_OF_TURN]) mana is subject to this action.
     */
    fun emptyAtBoundary(convertTo: ConvertEmptyingMana?, retain: Set<Color>): ManaPoolComponent {
        val preserved = restrictedMana.filter { it.expiry != ManaExpiry.END_OF_TURN }
        val lostRestricted = restrictedMana.filter { it.expiry == ManaExpiry.END_OF_TURN }
        return when {
            convertTo != null -> {
                // Provenance tags are markers on already-counted colour mana, not extra mana; the
                // pool-level tags don't carry over a mana-loss boundary.
                val color = convertTo.color
                val lostPlain = white + blue + black + red + green + colorless
                ManaPoolComponent(restrictedMana = preserved,
                    manaUnits = manaUnits.map { it.copy(color = color) })
                    .withConverted(lostRestricted, color)
                    .let { if (lostPlain > 0) it.addOf(color, lostPlain).markSnow(color, snowTotal) else it }
            }
            retain.isNotEmpty() -> ManaPoolComponent(
                white = if (Color.WHITE in retain) white else 0,
                blue = if (Color.BLUE in retain) blue else 0,
                black = if (Color.BLACK in retain) black else 0,
                red = if (Color.RED in retain) red else 0,
                green = if (Color.GREEN in retain) green else 0,
                colorless = 0,
                restrictedMana = preserved + lostRestricted.filter { it.color != null && it.color in retain },
                // Provenance tags do not survive a mana-loss boundary, but snow is a property of
                // the retained mana itself (it came from a snow source), so it stays.
                manaUnits = manaUnits.filter { it.color in retain },
                snowMana = snowMana.filterKeys { it in retain }
            )
            else -> ManaPoolComponent(restrictedMana = preserved)
        }
    }
}

/**
 * "Until end of turn, you don't lose unspent mana of [colors] as steps and phases end."
 *
 * Turn-scoped, single-player, colour-filtered mana retention conferred directly on a player by
 * [com.wingedsheep.sdk.scripting.effects.RetainUnspentManaEffect] (The Last Agni Kai). The
 * one-shot, source-independent cousin of the permanent-static
 * [com.wingedsheep.sdk.scripting.PreventManaPoolEmptying] (Upwelling): rather than stopping all
 * emptying for everyone while a permanent is in play, it spares only this player's [colors] mana.
 *
 * Read by [com.wingedsheep.engine.core.CleanupPhaseManager.emptyManaPools] at every step/phase-end
 * mana emptying (CR 500.5): the player's pool is emptied via [ManaPoolComponent.emptyAtBoundary]
 * keeping [colors]. The component persists across the turn's boundaries and is removed at end-of-turn
 * cleanup if its [removeOn] is [PlayerEffectRemoval.EndOfTurn] (the default), so the kept mana is
 * finally lost on the following turn once the retention has ended.
 *
 * @property colors Mana colours kept as steps and phases end this turn.
 * @property removeOn When this component is removed.
 */
@Serializable
data class RetainUnspentManaComponent(
    val colors: Set<Color> = emptySet(),
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * A single unit of mana with a spending restriction.
 * @param color The color of the mana, or null for colorless.
 * @param restriction The restriction on how this mana can be spent.
 * @param riders Side-effects applied to a spell when this mana is spent on it
 *   (e.g. [ManaSpellRider.MakesSpellUncounterable] for Cavern of Souls).
 * @param expiry When this mana leaves the pool. [ManaExpiry.END_OF_TURN] is ordinary mana;
 *   [ManaExpiry.END_OF_COMBAT] is firebending-style mana cleared by `CombatManager.endCombat`;
 *   [ManaExpiry.KEPT_UNTIL_END_OF_TURN] survives step/phase ends until end-of-turn cleanup.
 */
@Serializable
data class RestrictedManaEntry(
    val color: Color?,
    val restriction: ManaRestriction,
    val riders: Set<ManaSpellRider> = emptySet(),
    val expiry: ManaExpiry = ManaExpiry.END_OF_TURN,
    /** The source that produced this unit, snapshotted at production; null when untracked. */
    val source: ManaSourceTag? = null,
    /** Outstanding per-activation spending identities; spending one unit discharges its siblings. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val obligationIds: Set<String> = emptySet(),
)

/**
 * What produced a unit of mana, snapshotted when it was made: the source's id, subtypes, card
 * types and whether it was snow. See [com.wingedsheep.engine.handlers.effects.mana.ManaProvenanceTracker].
 */
@Serializable
data class ManaSourceTag(
    val sourceId: EntityId,
    val subtypes: Set<com.wingedsheep.sdk.core.Subtype> = emptySet(),
    val cardTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    /** The source was a snow permanent, so this mana pays `{S}` and counts as "{S} spent" (CR 107.4h). */
    val isSnow: Boolean = false,
    /**
     * The source's supertypes (basic, legendary, snow, …), so a "spend only mana produced by basic
     * lands" restriction reads the whole type line the source had when it made the mana.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val supertypes: Set<com.wingedsheep.sdk.core.Supertype> = emptySet(),
)

/**
 * Tracks how many turns this player has taken so far in the game.
 *
 * Per CR 500.1 each turn consists of five phases, and CR 500.11 / 614.10a make a
 * skipped turn "proceed past as though it didn't exist" — so this counter is
 * incremented inside [com.wingedsheep.engine.core.TurnManager.startTurn], which
 * only runs for turns the player actually takes. Skipped turns don't fire it.
 * Initialized to 0 in GameInitializer; the value is 1 once they're partway
 * through their first taken turn.
 *
 * Used by cards like Starting Town: "this land enters tapped unless it's your
 * first, second, or third turn of the game." Eval-side condition is
 * `ControllerTurnsTakenAtMost(3)`.
 */
@Serializable
data class PlayerTurnsTakenComponent(
    val count: Int = 0
) : Component {
    fun increment(): PlayerTurnsTakenComponent = copy(count = count + 1)
}

/**
 * Tracks land drops for the turn.
 *
 * [playedThisTurn] counts land plays directly rather than deriving them from
 * `maxPerTurn - remaining`: an effect-granted extra drop (Explore) raises [remaining] alone, so
 * the derived count would come up short — Fastbond's "if it wasn't the first land" would miss.
 */
@Serializable
data class LandDropsComponent(
    val remaining: Int = 1,
    val maxPerTurn: Int = 1,
    val playedThisTurn: Int = 0
) : Component {
    /**
     * Use a land drop.
     */
    fun use(): LandDropsComponent = copy(remaining = remaining - 1, playedThisTurn = playedThisTurn + 1)

    /**
     * Reset for a new turn.
     */
    fun reset(): LandDropsComponent = copy(remaining = maxPerTurn, playedThisTurn = 0)

    /**
     * Check if a land can be played.
     */
    val canPlayLand: Boolean get() = remaining > 0
}

/**
 * Tracks mulligan state for a player during game setup.
 *
 * Per CR 103.4 (London Mulligan): A player may mulligan any number of times.
 * After taking a mulligan, the player shuffles their hand into their library
 * and draws a new hand of 7 cards. After all players have kept, each player
 * who took mulligans puts that many cards from their hand on the bottom of
 * their library in any order.
 */
@Serializable
data class MulliganStateComponent(
    /** Number of mulligans taken so far */
    val mulligansTaken: Int = 0,
    val startingHandSize: Int = STARTING_HAND_SIZE,
    val extraHands: Int = 0,
    /** Whether the player has decided to keep their current hand */
    val hasKept: Boolean = false,
    /**
     * Whether the Leyline phase has already been initiated for this player.
     *
     * The leyline phase runs once per player after all mulligans and bottoming complete:
     * the engine populates [pendingLeylineCardIds] with the leyline cards currently in this
     * player's opening hand and walks each one through a yes/no decision. Setting this flag
     * prevents the phase from being re-initiated if the player draws another leyline card
     * into hand later (per CR 103.6, the opening-hand window closes once the first turn begins).
     */
    val leylinePhaseStarted: Boolean = false,
    /**
     * Card entity IDs in this player's opening hand that still need a leyline yes/no decision.
     * Drained as the player resolves each prompt (yes = card moved to battlefield, no = card
     * stays in hand). The leyline phase for this player is "complete" once the list is empty.
     */
    val pendingLeylineCardIds: List<EntityId> = emptyList(),
    /**
     * Whether this player's *first* mulligan is free (CR 800.6). In a multiplayer game (a game
     * that began with more than two players) the first mulligan a player takes doesn't count
     * toward the number of cards they put on the bottom or the number of mulligans they may take;
     * subsequent mulligans count as normal. Set once at game setup from the table size and carried
     * through bottoming — see [GameInitializer]. False for two-player games (London Mulligan as-is).
     */
    val freeMulligan: Boolean = false,
    /**
     * The game was set up without a mulligan phase (`GameConfig.skipMulligans` — training and
     * self-play drivers that can't answer one). A restarted game (CR 728) skips it too.
     */
    val skipped: Boolean = false,
    /** This hand has already paid its London mulligan before a pre-keep action. */
    val bottomedBeforeDecision: Boolean = false,
) : Component {
    companion object {
        const val STARTING_HAND_SIZE = 7
    }

    /**
     * The number of cards this player must put on the bottom after keeping. With [freeMulligan]
     * (CR 800.6) the first mulligan is discounted, so an N-mulligan keep bottoms N−1 cards.
     */
    val cardsToBottom: Int get() = if (bottomedBeforeDecision) 0 else countedMulligans
    private val countedMulligans: Int get() = if (freeMulligan) maxOf(0, mulligansTaken - 1) else mulligansTaken

    /**
     * Check if the player can still mulligan. A player can mulligan until keeping would force
     * them to bottom their whole hand — so the cap is on [countedMulligans], not the raw mulligan
     * count. With [freeMulligan] the free first mulligan grants one extra mulligan before that cap.
     */
    val canMulligan: Boolean get() = !hasKept && countedMulligans < startingHandSize

    /**
     * Record a mulligan taken.
     */
    fun takeMulligan(): MulliganStateComponent = copy(extraHands = 0, mulligansTaken = mulligansTaken + 1, bottomedBeforeDecision = false)

    /**
     * Record that the player keeps their hand.
     */
    fun keep(): MulliganStateComponent = copy(hasKept = true, extraHands = 0)

    /**
     * Whether this player still has leyline cards awaiting a yes/no choice.
     */
    val hasPendingLeylineChoices: Boolean get() = pendingLeylineCardIds.isNotEmpty()
}

/**
 * One queued extra phase (CR 500.8) inserted into the active player's turn after the postcombat
 * main phase. Combat phases and main phases are tracked as distinct kinds so a card can ask for
 * exactly what it prints — "an additional combat phase" (Aurelia / Fear of Missing Out) versus
 * "an additional combat phase followed by an additional main phase" (Aggravated Assault).
 */
@Serializable
enum class ExtraPhaseKind {
    COMBAT,
    MAIN,

    /**
     * A full beginning phase — untap, upkeep and draw steps (CR 501.1) — inserted into the current
     * turn (Shadow of the Second Sun). It is not a new turn: "until your next turn" effects don't
     * end, and the turn proceeds to whatever follows the inserted phase, never a precombat main.
     */
    BEGINNING
}

/**
 * One entry in the additional-phase queue ([AdditionalPhasesComponent]): a phase [kind] plus, for a
 * COMBAT phase, an optional [attackerRestriction] filter constraining which creatures may be declared
 * as attackers during *that* inserted phase (Bumi, Unleashed: "Only land creatures can attack during
 * that combat phase"). Carried on the queue entry — rather than a side channel — so a restricted and
 * an unrestricted combat phase can be queued together without any lockstep bookkeeping. MAIN entries
 * never carry a restriction (`null`).
 *
 * @param kind Which phase this entry inserts.
 * @param attackerRestriction For a COMBAT entry, the "only these can attack" filter, or `null` for
 *   the ordinary "any creature can attack" combat phase.
 * @param createdBy The source of the effect that created this phase, and [createdAt] the game
 *   timestamp it resolved at. Together they identify one *creation*: CR 500.8 runs the most recently
 *   created phase first, while phases one effect creates together ("an additional combat phase
 *   followed by an additional main phase") keep the order that effect gave them.
 * @param beginningTrigger For a COMBAT entry, the "At the beginning of that combat, …" delayed
 *   trigger (Moraug, Fury of Akoum), already baked by its creating effect. It rides on the entry
 *   rather than in [com.wingedsheep.engine.state.GameState.delayedTriggers] so it can only ever fire
 *   at *this* phase: the TurnManager installs it as the phase begins, and the beginning-of-combat
 *   step that follows fires and consumes it. A skipped phase drops it with the entry.
 */
@Serializable
data class QueuedPhase(
    val kind: ExtraPhaseKind,
    val attackerRestriction: GameObjectFilter? = null,
    val createdBy: EntityId? = null,
    val createdAt: Long = 0,
    val beginningTrigger: com.wingedsheep.engine.event.DelayedTriggeredAbility? = null
) {
    fun sameCreationAs(other: QueuedPhase): Boolean =
        createdBy == other.createdBy && createdAt == other.createdAt
}

/**
 * Component tracking the queue of additional phases to be inserted into the current turn, in the
 * order they should occur (CR 500.8: "after this phase"). When the phase in progress ends — the
 * beginning, precombat main, combat or postcombat main phase, natural or inserted — the game drains
 * the queue one entry at a time, redirecting to a fresh combat phase ([ExtraPhaseKind.COMBAT]),
 * postcombat main phase ([ExtraPhaseKind.MAIN]) or beginning phase ([ExtraPhaseKind.BEGINNING]).
 * Every entry is drained at the end of the phase that created it (or of the inserted phase queued
 * ahead of it), so each lands directly after the phase it names; [InsertedPhasesResumeComponent]
 * remembers where the natural turn picks up again.
 *
 * Built atomically: [com.wingedsheep.sdk.scripting.effects.AddCombatPhaseEffect] queues a COMBAT
 * entry, [com.wingedsheep.sdk.scripting.effects.AddMainPhaseEffect] a MAIN entry and
 * [com.wingedsheep.sdk.scripting.effects.AddBeginningPhaseEffect] a BEGINNING entry. The most
 * recently created phases go to the front of the queue (CR 500.8), but entries one effect creates
 * together stay in that effect's order ([QueuedPhase.sameCreationAs]). Composing combat and main
 * (Aggravated Assault, All-Out Assault) yields `[COMBAT, MAIN]`; the combat atom alone
 * (Great Train Heist, Raph & Leo, Éomer, Fear of Missing Out) yields `[COMBAT]` and adds no main.
 * A COMBAT entry may carry an attacker restriction (Bumi, Unleashed) — see [QueuedPhase].
 *
 * @param phases Remaining extra phases to insert, head first.
 */
@Serializable
data class AdditionalPhasesComponent(
    val phases: List<QueuedPhase> = emptyList()
) : Component

/**
 * Placed on the active player when the first phase of a chain of inserted phases begins
 * ([AdditionalPhasesComponent]), recording [anchor] — the last step of the natural phase those
 * phases were added after (CR 500.8). While it is set the game is inside an inserted phase; when the
 * last queued phase ends, the turn continues exactly as if [anchor] had just ended: an extra combat
 * added during the precombat main phase is followed by the natural combat phase, one added during
 * combat by the natural postcombat main phase, one added during the postcombat main phase by the end
 * step. Consumed by that resume, and swept at end-of-turn cleanup.
 */
@Serializable
data class InsertedPhasesResumeComponent(val anchor: Step) : Component

/**
 * Extra phases added after a main phase of the turn that hasn't ended yet (World at War: "After the
 * second main phase this turn, there's an additional combat phase followed by an additional main
 * phase" — [com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor.MainPhaseOfTurn]). Each entry
 * waits here, keyed by the main phase it follows, until the TurnManager ends that main phase
 * ([MainPhasesEndedThisTurnComponent]) and moves it into [AdditionalPhasesComponent], so it lands
 * directly after that phase (CR 500.8). Entries are kept most recently created first, like the
 * queue they join. Swept at end-of-turn cleanup — a turn that never reaches the main phase adds none.
 *
 * @param entries The held phases, head first.
 */
@Serializable
data class AnchoredAdditionalPhasesComponent(
    val entries: List<AnchoredPhase> = emptyList()
) : Component

/** One held extra phase: [phase] goes into the queue as the [mainPhaseOrdinal]th main phase of the turn ends. */
@Serializable
data class AnchoredPhase(val mainPhaseOrdinal: Int, val phase: QueuedPhase)

/**
 * How many main phases (precombat or postcombat, natural or inserted — CR 505.1a) have ended on the
 * active player's turn; a skipped one doesn't count. Read to place
 * [AnchoredAdditionalPhasesComponent] entries ("after the second main phase this turn") and to tell
 * an effect that resolves too late that its anchor has passed. Swept at end-of-turn cleanup.
 */
@Serializable
data class MainPhasesEndedThisTurnComponent(val count: Int) : Component

/**
 * Marker placed on the active player once a combat phase has ended this turn (natural or inserted).
 * The board-free answer to "is this the first combat phase of the turn" and "have attackers been
 * declared this turn yet": an inserted combat phase that comes *before* the natural one (Grim
 * Reaper's Sprint cast precombat) is the turn's first, and the natural one after it is not. Swept at
 * end-of-turn cleanup.
 */
@Serializable
data object CombatPhaseEndedThisTurnComponent : Component

/**
 * Marker placed on the active player while the game is inside an *inserted* extra combat phase
 * (see [AdditionalPhasesComponent]). Its only reader is [attackerRestriction]'s enforcement
 * (AdditionalCombatPhaseAttackerRule); the TurnManager's drain-and-resume decides what follows the
 * phase — so a combat-only extra phase never grants an unwanted main phase. The
 * trailing main phase is added only when an explicit [ExtraPhaseKind.MAIN] is queued. Consumed when
 * the queue is exhausted (the turn resumes at [InsertedPhasesResumeComponent.anchor]) or when a
 * queued main phase begins.
 *
 * [attackerRestriction] carries the restriction of the phase currently in progress (copied from the
 * drained [QueuedPhase]): while set, only creatures matching it may be declared as attackers this
 * phase (Bumi, Unleashed). Because the whole marker is removed when the phase ends, the restriction
 * is automatically scoped to exactly this inserted combat phase — the natural combat phase (which
 * never sets this marker) and later phases are unaffected. `null` for an unrestricted extra combat.
 */
@Serializable
data class InAdditionalCombatPhaseComponent(
    val attackerRestriction: GameObjectFilter? = null
) : Component

/**
 * Component tracking additional upkeep steps to be inserted into the current turn
 * (Obeka, Splitter of Seconds). Per CR 500.10, adding a step after a phase creates the
 * beginning phase that normally contains that step directly after the specified phase, with
 * its other steps (untap and draw) skipped. Per CR 500.8, these extra phases occur after the
 * current phase, and after any extra combat phases added to the same point (CR 500.8: the most
 * recently created phase occurs first — combat phases are created before the upkeep phases here,
 * so combat happens first).
 *
 * The TurnManager drains this at the postcombat-main → end transition, *after* the
 * additional-combat-phase check, redirecting into a fresh beginning phase whose only step is the
 * upkeep step. The count is decremented each time an additional upkeep step begins.
 *
 * @param count Number of additional upkeep steps (beginning phases) remaining to insert
 */
@Serializable
data class AdditionalUpkeepStepsComponent(
    val count: Int = 1
) : Component

/**
 * Marker placed on the active player while the game is inside an inserted additional upkeep step
 * (see [AdditionalUpkeepStepsComponent]). It tells the TurnManager that advancing out of this
 * upkeep step must skip the draw step and return to the postcombat main phase (CR 500.10), rather
 * than following the normal upkeep → draw progression. Consumed when that redirect happens.
 */
@Serializable
data object InAdditionalUpkeepStepComponent : Component

/**
 * Component tracking additional upkeep steps to be inserted directly after the current upkeep step
 * (Paradox Haze: "an additional upkeep step after this step"). Per CR 500.9 each is a bare upkeep
 * step in the same beginning phase — no new phase — so the TurnManager drains this when advancing
 * out of an upkeep step, re-entering a fresh upkeep step instead of moving on, decrementing the
 * count each time. Always added to the active player's own turn.
 *
 * @param count Number of additional upkeep steps remaining to insert
 */
@Serializable
data class AdditionalUpkeepStepsAfterStepComponent(
    val count: Int = 1
) : Component

/**
 * Marker placed on the active player when an upkeep step of their turn ends. It distinguishes every
 * later upkeep step of the turn — added after the step (Paradox Haze) or after a later phase
 * (Obeka) — from the first, which is what
 * [com.wingedsheep.sdk.scripting.conditions.IsFirstUpkeepStepOfTurn] reads. Cleared at end-of-turn
 * cleanup.
 */
@Serializable
data object UpkeepStepEndedThisTurnComponent : Component

/**
 * Marker placed on the active player when a cleanup step's turn-based actions are done (CR 514.1,
 * 514.2) — at once, after the hand-size discard's answer, or at the end of an "end the turn"
 * process. Only the settle boundary turns events into triggers, so it is the
 * [com.wingedsheep.engine.core.Settler] that finishes the step: if a state-based action was
 * performed or a triggered ability was put on the stack, the active player receives priority in
 * this cleanup step and another cleanup step follows once everyone passes (CR 514.3a); otherwise
 * the turn passes. Lives only until that settle; one found outside a cleanup step is dropped.
 */
@Serializable
data object CleanupCheckPendingComponent : Component

/**
 * Informational marker placed on the active player while the game is inside an *inserted* beginning
 * phase ([ExtraPhaseKind.BEGINNING]). Nothing decides on it: the TurnManager's drain-and-resume
 * already keeps the inserted draw step from falling through into a precombat main phase. Cleared
 * when the next phase is drained or the chain resumes, and swept at end-of-turn cleanup.
 */
@Serializable
data object InAdditionalBeginningPhaseComponent : Component

/**
 * Component tracking additional end steps to be inserted into the current turn (Y'shtola Rhul).
 * Per CR 500.9, adding a step after a step inserts it directly after that step; if several are
 * created after the same step the most recently created occurs first. Each is a full end step
 * (CR 513) — the active player gets priority and "at the beginning of the end step" abilities
 * trigger again.
 *
 * The TurnManager drains this when advancing out of the end step, redirecting back into a fresh
 * end step instead of proceeding to the cleanup step, decrementing the count each time. Always
 * added to the active player's own turn (CR 500.10a).
 *
 * @param count Number of additional end steps remaining to insert
 */
@Serializable
data class AdditionalEndStepsComponent(
    val count: Int = 1
) : Component

/**
 * Marker placed on the active player once at least one [AdditionalEndStepsComponent] end step has
 * begun this turn. It distinguishes an *extra* end step from the turn's first (natural) end step,
 * which is what [com.wingedsheep.sdk.scripting.conditions.IsFirstEndStepOfTurn] reads to keep
 * "there is an additional end step after this step" riders from looping. Cleared at end-of-turn
 * cleanup so the next turn's first end step is "first" again.
 */
@Serializable
data object InAdditionalEndStepComponent : Component

/**
 * Marker component indicating that a player should skip all combat phases
 * during their next turn. Applied by effects like False Peace.
 *
 * This component is consumed (removed) at the start of the combat phase
 * when the turn is skipped.
 */
@Serializable
data object SkipCombatPhasesComponent : Component

/**
 * This player's permanents matching any of [permanents] don't untap during their next untap step —
 * Exhaustion, Mana Vapors, Icebreaker Kraken. One filter per resolved effect: a second effect adds
 * its own filter rather than replacing the first, since both apply to the same step.
 *
 * Read by `BeginningPhaseManager.performUntapStep` against the projected permanents the player
 * controls *at that step*, and consumed (removed) once the step is processed. [objects] holds the
 * permanents a locked-at-resolution effect fixed (Sleep), as rules objects: each stays tapped at that
 * step if it is still the same object (not flickered into a new one, CR 400.7) and this player still
 * controls it.
 */
@Serializable
data class SkipUntapComponent(
    val permanents: List<GameObjectFilter> = emptyList(),
    val objects: Set<com.wingedsheep.engine.state.ObjectRef> = emptySet()
) : Component

/** Permanents to return to hand as this player next untaps. A zone change breaks the reference. */
@Serializable
data class ReturnDuringUntapComponent(val objects: Set<ObjectRef>) : Component

/**
 * This player skips their next [steps] untap steps entirely — Shisato, Whispering Hunter. Stacks
 * per CR 614.10a: each skip effect is satisfied by one skipped occurrence.
 *
 * Read by `BeginningPhaseManager.performUntapStep`, which leaves the marked player out of every
 * untap-step action (phasing, untapping, their own [SkipUntapComponent]), and decremented by
 * `TurnManager` once the step is over (`finishUntapStep`, or `advanceStep`'s untap branch). Because the skipped step never happened,
 * a [SkipUntapComponent] and any "until your next untap step" effect wait for the next real one.
 */
@Serializable
data class SkipNextUntapStepComponent(val steps: Int = 1) : Component

/**
 * This player skips their next [phases] combat phases — Stonehorn Dignitary's "target opponent
 * skips their next combat phase". Only a combat phase of a turn this player (or their shared-turn
 * team, CR 805.8) is active in counts, natural or inserted (Relentless Assault), and only one that
 * would otherwise happen: a combat phase another effect already skips (Fatespinner) doesn't use
 * one up (CR 614.10a). Stacks per CR 614.10a — two such effects skip the next two combat phases.
 *
 * `TurnManager` consumes one as such a combat phase would begin. A skipped natural combat phase is
 * then marked by [SkippingCombatPhaseComponent] until it is over, so each of its steps is proceeded
 * past as though it didn't exist (CR 500.11): no priority, no "at the beginning of combat" trigger.
 */
@Serializable
data class SkipNextCombatPhaseComponent(val phases: Int = 1) : Component

/**
 * Transient marker on the active player while the natural combat phase that consumed a
 * [SkipNextCombatPhaseComponent] is being proceeded past. `TurnManager.skipsTurnPart` treats every
 * combat step as skipped while it stands; it is removed as the postcombat main phase begins, and
 * end-of-turn cleanup drops a stray one.
 */
@Serializable
data object SkippingCombatPhaseComponent : Component

/**
 * The player skips every occurrence of [parts] this turn (Fatespinner).
 * [nextCombatPhases] counts one-shot skips of combat phases that expire at this turn's cleanup
 * (Moment of Silence). Each such skip consumes one natural or additional combat phase.
 * `TurnManager.advanceStepFromEndedStep` reads it *before* emitting the step's `StepChangedEvent`,
 * which is what makes the skip faithful to CR 500.11 — no priority, and no "at the beginning of"
 * trigger for a step that never happened.
 */
@Serializable
data class SkippedTurnPartsComponent(
    val parts: Set<TurnPart> = emptySet(),
    val nextCombatPhases: Int = 0
) : Component

/**
 * This player skips their next [steps] draw steps, stacking per CR 614.10a.
 * Applied by effects like Elfhame Sanctuary ("you skip your draw step this turn").
 *
 * One skip is consumed the next time that player's draw step would
 * occur — the same turn when applied during that turn's upkeep, or the player's next
 * turn otherwise. When consumed, the draw step performs no draw.
 */
@Serializable
data class SkipDrawStepComponent(val steps: Int = 1) : Component

/**
 * Component marking that a player has lost the game.
 *
 * This is added when a player loses due to various game rules:
 * - 704.5a: Life total 0 or less
 * - 704.5b: 10 or more poison counters
 * - 704.5c: Attempted to draw from empty library
 * - Concession
 *
 * The checkGameEnd SBA uses this to determine when the game ends.
 */
@Serializable
data class PlayerLostComponent(
    val reason: LossReason
) : Component

/**
 * Marks that a player attempted to draw a card from a library with no cards in it since state-based
 * actions were last checked (CR 121.4). The draw itself does **not** end the player's game: the loss
 * is the state-based action of CR 704.5b, applied by
 * [com.wingedsheep.engine.mechanics.sba.player.EmptyLibraryDrawLossCheck], which consumes this
 * marker. Deferring it is what lets an effect that makes the drawing player win later in the same
 * resolution take effect first — Fblthp, Impossibly Lost's "draw two cards. If your library has no
 * cards in it, you win the game" (CR 104.2b) wins even when the second draw found an empty library.
 */
@Serializable
data object AttemptedDrawFromEmptyLibraryComponent : Component

/**
 * Marks that a player who lost the game has already had the "leaving the game"
 * processing (CR 800.4a–c) applied — their owned objects removed, their stack objects
 * cleared, and control effects involving them ended.
 *
 * A player carries [PlayerLostComponent] the instant they lose, but the leave-the-game
 * cleanup is a separate step run once by [com.wingedsheep.engine.mechanics.sba.player.PlayerLeavesGameCheck].
 * This marker is the idempotency guard so the SBA loop applies that cleanup exactly once.
 */
@Serializable
data object PlayerLeftGameComponent : Component

/**
 * Reason why a player lost the game.
 */
@Serializable
enum class LossReason {
    LIFE_ZERO,
    POISON_COUNTERS,
    EMPTY_LIBRARY,
    CONCESSION,
    CARD_EFFECT,
    /** Commander format: 21+ combat damage from a single commander (CR 903.10a). */
    COMMANDER_DAMAGE,
    /** Two-Headed Giant: this player's team lost, so they lose with it (CR 810.8a). */
    TEAM_DEFEATED,
}

/**
 * Component indicating that a player has shroud.
 * Applied by spells like Gilded Light ("You gain shroud until end of turn").
 *
 * When present on a player entity, that player cannot be the target of
 * spells or abilities.
 *
 * @param removeOn When this component should be removed:
 *   - [PlayerEffectRemoval.EndOfTurn] — removed during end-of-turn cleanup (e.g., Gilded Light)
 *   - [PlayerEffectRemoval.Permanent] — stays until explicitly removed
 */
@Serializable
data class PlayerShroudComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * Marks a player as having hexproof — the player can't be the target of
 * spells or abilities opponents control.
 *
 * Unlike shroud, hexproof allows the player to still target themselves.
 *
 * @param removeOn When this component should be removed:
 *   - [PlayerEffectRemoval.EndOfTurn] — removed during end-of-turn cleanup (e.g., Dawn's Truce)
 *   - [PlayerEffectRemoval.Permanent] — stays until explicitly removed
 */
@Serializable
data class PlayerHexproofComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * "Hexproof from [quality]" on a player (CR 702.11d) — Veil of Summer's "You … gain hexproof from
 * blue and from black until end of turn". The player can't be the target of spells or abilities
 * their opponents control whose source matches any granted scope; unlike full hexproof
 * ([PlayerHexproofComponent]) every other source may still target them. Read by
 * [com.wingedsheep.engine.mechanics.targeting.PlayerProtectionRules.hasHexproofFromSource].
 *
 * Each grant keeps its own [Grant.removeOn], so an end-of-turn grant layered over a lasting one
 * still expires on time.
 */
@Serializable
data class PlayerHexproofFromComponent(
    val grants: List<Grant> = emptyList()
) : Component {
    @Serializable
    data class Grant(
        val scope: com.wingedsheep.sdk.scripting.ProtectionScope,
        val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
    )
}

/**
 * Marks a player as having protection from each quality in [grants] (CR 702.16).
 *
 * Player-level protection (The One Ring's "you gain protection from everything until
 * your next turn"). Unlike hexproof/shroud, protection from a quality also prevents
 * damage from sources of that quality (CR 702.16e, the "D" of DEBT), not just targeting.
 * For a player only the **D**amage and **T**argeting parts of DEBT apply — players can't
 * be blocked, enchanted (outside Auras), or equipped in the common case.
 *
 * Multiple grants stack additively — each grant appends to [grants]; the player is
 * protected from a source if it matches **any** scope. Each grant keeps its own duration,
 * so an end-of-turn grant layered on an until-your-next-turn one expires alone; the
 * component goes once its last grant does.
 *
 * @property grants Each quality the player is protected from (e.g.
 *   [com.wingedsheep.sdk.scripting.ProtectionScope.Everything]) with when it ends.
 */
@Serializable
data class PlayerProtectionComponent(
    val grants: List<Grant> = emptyList()
) : Component {
    @Serializable
    data class Grant(
        val scope: com.wingedsheep.sdk.scripting.ProtectionScope,
        val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.UntilYourNextTurn,
        val fromPlayer: EntityId? = null,
    )

    /** Every quality the player is currently protected from. */
    val scopes: List<com.wingedsheep.sdk.scripting.ProtectionScope> get() = grants.filter { it.fromPlayer == null }.map { it.scope }

    /** This component with the grants that end at [removal] dropped, or null when none remain. */
    fun expire(removal: PlayerEffectRemoval): PlayerProtectionComponent? =
        grants.filter { it.removeOn != removal }.takeIf { it.isNotEmpty() }?.let(::PlayerProtectionComponent)

    companion object {
        /** Grants sharing one duration. */
        fun of(
            scopes: List<com.wingedsheep.sdk.scripting.ProtectionScope>,
            removeOn: PlayerEffectRemoval = PlayerEffectRemoval.UntilYourNextTurn
        ): PlayerProtectionComponent = PlayerProtectionComponent(scopes.map { Grant(it, removeOn) })
    }
}

/**
 * Marks a player as unable to play cards from their **hand** (CR 601 casting and CR 305 land
 * plays are both blocked, but only for cards in the hand zone).
 *
 * Applied by Memory Vessel's "they can't play cards from their hand" clause, which it pairs
 * with an impulse-style grant so a player effectively swaps their hand for the top cards of
 * their library for a turn. Cards in other zones (exile via a may-play permission, graveyard
 * via Muldrotha) stay playable — the restriction is hand-scoped.
 *
 * Read at legal-action enumeration (CastSpellEnumerator, PlayLandEnumerator) and re-checked
 * authoritatively in the cast/play handlers. Defaults to the
 * [PlayerEffectRemoval.UntilYourNextTurn] lifecycle, expired in the same post-untap hook as
 * [PlayerProtectionComponent] and floating `UntilYourNextTurn` effects.
 *
 * @param removeOn When this component is removed.
 * @param expiresForPlayerId For a [PlayerEffectRemoval.UntilYourNextTurn] lifecycle, whose
 *   "next turn" closes the window. Null → the component's own owner (the normal case). Memory
 *   Vessel sets this to the *activating* player so every affected player's restriction lifts on
 *   the activating player's next turn, not on each player's own next turn (which would lift an
 *   opponent's restriction at the start of their own turn — one turn too early).
 */
@Serializable
data class PlayerCantPlayFromHandComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.UntilYourNextTurn,
    val expiresForPlayerId: EntityId? = null
) : Component

/**
 * Marks a player as unable to cast spells from any zone **other than their hand** — the inverse
 * of [PlayerCantPlayFromHandComponent]. Ordinary hand casts still resolve; casts from graveyard
 * (flashback/escape), exile (foretell/plot/may-play), library top, or the command zone are all
 * illegal while this component is present.
 *
 * Applied by Avatar's Wrath's "your opponents can't cast spells from anywhere other than their
 * hands" clause (via [com.wingedsheep.sdk.scripting.effects.CantCastSpellsFromNonHandZonesEffect]).
 * Read at legal-action enumeration (the non-hand [com.wingedsheep.engine.legalactions.enumerators.CastFromZoneEnumerator])
 * and re-checked authoritatively in [com.wingedsheep.engine.handlers.actions.spell.CastSpellHandler].
 * Defaults to the [PlayerEffectRemoval.UntilYourNextTurn] lifecycle, expired in the same post-untap
 * hook as [PlayerCantPlayFromHandComponent] and floating `UntilYourNextTurn` effects.
 *
 * @param removeOn When this component is removed.
 * @param expiresForPlayerId For a [PlayerEffectRemoval.UntilYourNextTurn] lifecycle, whose "next
 *   turn" closes the window. Null → the component's own owner. Avatar's Wrath sets this to the
 *   *casting* player so every affected opponent's restriction lifts on the caster's next turn
 *   (not on each opponent's own next turn, which would end it a full turn early).
 */
@Serializable
data class CantCastFromNonHandZonesComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.UntilYourNextTurn,
    val expiresForPlayerId: EntityId? = null
) : Component

/**
 * Marks a player as having the city's blessing (CR 702.131 / 700.5).
 *
 * Granted by Ascend triggers when their controller controls 10+ permanents on
 * resolution. Per CR 702.131c, the city's blessing is **permanent for the rest of
 * the game** — it is never removed once granted, even if the granting permanent
 * leaves play or the controller loses all their permanents.
 *
 * That's why this component has no `removeOn` field: cleanup never touches it.
 */
@Serializable
data object PlayerCitysBlessingComponent : Component

/**
 * Marks a player as having an enduring story (The Hobbit, CR 702.195b).
 *
 * Written by the **storied** state-based action once its controller controls three or more permanents
 * that are artifacts, Sagas, and/or legendary. Like [PlayerCitysBlessingComponent] — and for the same
 * reason, CR 702.195a's "for the rest of the game" — the designation is never removed once granted,
 * so this component has no `removeOn` field and cleanup never touches it.
 */
@Serializable
data object PlayerEnduringStoryComponent : Component

/**
 * Marks a player as having no maximum hand size for the rest of the game (or until a player's next
 * turn).
 *
 * Conferred by resolution effects like Wisdom of Ages ("You have no maximum hand size for the
 * rest of the game"). Distinct from the battlefield-only
 * [com.wingedsheep.sdk.scripting.NoMaximumHandSize] static ability (Reliquary Tower, Thought
 * Vessel), which only applies while its permanent is in play. Like the city's blessing, this is
 * permanent for the rest of the game by default — cleanup never removes it.
 *
 * [timestamp] is the [com.wingedsheep.engine.state.GameState.timestamp] of the effect that
 * conferred it: maximum-hand-size effects apply in timestamp order (CR 613.11), so a later
 * "your maximum hand size is N" static still sets a limit (see
 * [com.wingedsheep.engine.core.MaximumHandSize.effective]).
 *
 * A temporary grant ("you have no maximum hand size until your next turn" — Deep Space Scan)
 * carries [removeOn] = [PlayerEffectRemoval.UntilYourNextTurn] and [expiresForPlayerId], the
 * effect's controller whose next turn ends it; cleanup drops it after that player's untap step.
 * A rest-of-game grant never gets downgraded by a later temporary one.
 */
@Serializable
data class PlayerNoMaximumHandSizeComponent(
    val timestamp: Long,
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.Permanent,
    val expiresForPlayerId: EntityId? = null
) : Component

/**
 * Reduces a player's maximum hand size by [amount] for the rest of the game (Inspired Idea,
 * "Your maximum hand size is reduced by three for the rest of the game").
 *
 * Conferred by the [com.wingedsheep.sdk.scripting.effects.ReduceMaximumHandSizeEffect] resolution
 * effect. [amount] accumulates: each application adds to the running total (two Inspired Ideas
 * reduce the maximum by six), because "for the rest of the game" makes every reduction independent
 * and permanent. Like the city's blessing and [PlayerNoMaximumHandSizeComponent] this is never
 * removed once granted, so it has no `removeOn` field.
 *
 * [com.wingedsheep.engine.core.MaximumHandSize.effective] subtracts [amount] from the computed
 * maximum (floored at 0). A player with no maximum hand size ([PlayerNoMaximumHandSizeComponent] or
 * a [com.wingedsheep.sdk.scripting.NoMaximumHandSize] permanent) has nothing to reduce, so the
 * reduction is inert while that holds.
 */
@Serializable
data class PlayerMaximumHandSizeReductionComponent(
    val amount: Int
) : Component

/**
 * Tracks a player's emblem named **The Ring** (CR 701.54c).
 *
 * Presence of this component means the player has the Ring emblem. [temptCount] is how many times
 * the Ring has tempted that player, gating the emblem's four cumulative abilities:
 * - `>= 1` your Ring-bearer is legendary and can't be blocked by creatures with greater power
 * - `>= 2` whenever your Ring-bearer attacks, draw a card then discard a card
 * - `>= 3` whenever your Ring-bearer becomes blocked, the blocker's controller sacrifices it at end of combat
 * - `>= 4` whenever your Ring-bearer deals combat damage to a player, each opponent loses 3 life
 *
 * Like the city's blessing, the Ring emblem is never removed once gained. The Ring-bearer
 * designation itself lives on the creature ([com.wingedsheep.engine.state.components.identity.RingBearerComponent]).
 */
@Serializable
data class TheRingComponent(
    val temptCount: Int = 0
) : Component

/**
 * A player's progress through the dungeons (CR 309): the dungeon card they own in the command zone
 * with its venture marker, and every dungeon they have completed this game.
 *
 * Absent until the player first ventures. All writes go through
 * [com.wingedsheep.engine.mechanics.dungeon.DungeonService].
 *
 * @property current The dungeon in the command zone and the room the marker is on, or `null` when
 *   the player owns no dungeon in the command zone (none yet, or the last one was completed).
 * @property completed Names of the dungeons completed, in order (CR 309.7). The same dungeon can
 *   appear more than once.
 */
@Serializable
data class DungeonProgressComponent(
    val current: DungeonMarker? = null,
    val completed: List<String> = emptyList()
) : Component

/**
 * How many times this player has ventured into the dungeon (CR 701.49) during the current turn —
 * the tally a [com.wingedsheep.sdk.scripting.RestrictVenturesPerTurn] cap reads. Counted by
 * [com.wingedsheep.engine.mechanics.dungeon.DungeonService] once per venture; removed for every
 * player at each turn change.
 */
@Serializable
data class VenturesThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Where a player's venture marker is (CR 309.4): on room [room] of the dungeon named [dungeon], whose
 * card in the command zone is the entity [dungeonEntityId] — the source of its room abilities.
 */
@Serializable
data class DungeonMarker(
    val dungeonEntityId: EntityId,
    val dungeon: String,
    val room: Int
)

/**
 * Tracks a player's **speed** (Aetherdrift, CR 702.179).
 *
 * *Presence* of this component means the player has speed at all; its absence is CR 702.179b's "no
 * speed". The distinction matters for one thing only — whether the CR 704.5aa state-based action
 * fires (it sets speed to 1 for a player who has *no* speed) and whether the inherent speed trigger
 * exists (only for a player with 1 or more speed, CR 702.179d). Everything that *reads* speed treats
 * "no speed" as 0 (CR 702.179f), which is what [com.wingedsheep.engine.state.GameState.speed] does,
 * so callers never need a has-speed guard.
 *
 * [speed] is always in `1..`[com.wingedsheep.sdk.core.Speed.MAX] — the component is never created
 * with 0, and every increase is clamped by
 * [com.wingedsheep.engine.mechanics.speed.SpeedService].
 *
 * Like the city's blessing and The Ring emblem, speed is never removed once gained: it survives the
 * granting permanent leaving play, so there is no `removeOn` field and cleanup never touches it. The
 * "only once each turn" cap on the inherent trigger is *not* tracked here — that rides on the
 * generic [com.wingedsheep.engine.state.components.battlefield.TriggeredAbilityFiredThisTurnComponent]
 * stamped on the player entity, which cleanup already resets.
 */
@Serializable
data class PlayerSpeedComponent(
    val speed: Int
) : Component

/**
 * Describes when a player-level effect component should be removed.
 */
@Serializable
enum class PlayerEffectRemoval {
    /** Removed at end of turn during cleanup (e.g., Gilded Light) */
    EndOfTurn,
    /**
     * Removed after the untap step of the owning player's next turn — the
     * player-component analogue of [com.wingedsheep.sdk.scripting.Duration.UntilYourNextTurn]
     * (The One Ring). Cleared in the same post-untap hook as floating
     * `UntilYourNextTurn` effects.
     */
    UntilYourNextTurn,
    /**
     * Removed at the cleanup of the effect controller's next turn — the player-component analogue
     * of [com.wingedsheep.sdk.scripting.Duration.EndOfYourNextTurn] (Single Combat). Pair it with a
     * turn-number floor and the controller, as [SpellCastRestriction] does; only
     * [CantCastSpellsComponent] honours it so far.
     */
    EndOfYourNextTurn,
    /**
     * Applies only during the holding player's next turn, then is removed at that turn's cleanup —
     * the player-component analogue of
     * [com.wingedsheep.sdk.scripting.Duration.DuringAffectedPlayersNextTurn] (Sphinx's Decree).
     * Pair it with a turn-number floor, as [SpellCastRestriction] does: dormant before the first
     * turn of the holder numbered at or after the floor. Only [CantCastSpellsComponent] honours it.
     */
    DuringYourNextTurn,
    /** Never removed automatically — must be explicitly cleared */
    Permanent
}

/**
 * Spells matching any of [filters] that the player owning this component casts
 * can't be countered, for the duration described by [removeOn].
 *
 * Player-scoped counterpart to the permanent-static
 * [com.wingedsheep.sdk.scripting.GrantCantBeCountered]: same protection, but the source
 * is a player rather than a battlefield permanent, so the protection survives the granter
 * leaving the battlefield (Domri, Anarch of Bolas's +1).
 *
 * Multiple grants stack additively — each call appends to [grants]; a spell is uncounterable
 * if any entry covers it. The whole component is removed in one shot when the duration elapses.
 *
 * @property grants The live grants.
 * @property removeOn When this component is removed.
 */
@Serializable
data class SpellsCantBeCounteredComponent(
    val grants: List<CounterImmunityGrant> = emptyList(),
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * One "spells matching [spellFilter] can't be countered" grant. [counteredBy], when set, narrows
 * it to counters from spells matching that filter ("… by blue or black spells" — Autumn's Veil);
 * null stops every counter.
 */
@Serializable
data class CounterImmunityGrant(
    val spellFilter: GameObjectFilter,
    val counteredBy: GameObjectFilter? = null
)

/**
 * Spells matching any of [filters] that the player owning this component casts may be cast as
 * though they had flash (CR 702.8a), for the duration described by [removeOn].
 *
 * Player-scoped, duration-bounded counterpart to the permanent-static
 * [com.wingedsheep.sdk.scripting.GrantFlashToSpellType]. Both are consulted by
 * [com.wingedsheep.engine.legalactions.utils.CastPermissionUtils.hasGrantedFlash]; this
 * component lets the grant survive its source (a sorcery/instant such as Borne Upon a Wind)
 * leaving the stack, since the static-on-permanent variant would die with its source.
 *
 * Multiple grants stack additively — each [com.wingedsheep.sdk.scripting.effects.GrantFlashToSpellsEffect]
 * resolution appends a [FlashGrant]; a spell gains flash if it matches any entry. Each grant keeps
 * its own lifetime, so an end-of-turn grant (Borne Upon a Wind) and an until-your-next-turn one
 * (Teferi, Time Raveler's +1) expire independently; the component goes when its last grant does.
 *
 * @property grants The live grants.
 */
@Serializable
data class FlashGrantsComponent(
    val grants: List<FlashGrant> = emptyList()
) : Component {
    /** Every live grant's filter, regardless of lifetime. */
    val filters: List<GameObjectFilter> get() = grants.map { it.filter }
}

/**
 * One flash permission in a [FlashGrantsComponent].
 *
 * @property filter Matched against the card being cast (read in any zone).
 * @property removeOn When this grant lapses.
 * @property expiresForPlayerId For [PlayerEffectRemoval.UntilYourNextTurn], whose "next turn" ends
 *   the grant. Null → the grant's holder (the normal case: "you may cast …").
 * @property nextSpellOnly A one-shot "the next [filter] spell you cast this turn" grant (Quicken):
 *   [com.wingedsheep.engine.handlers.actions.spell.CastTriggers] removes it once the holder casts a
 *   matching spell, whether or not that spell needed flash. With
 *   [FlashGrantScope.CARDS_PLAYED] a matching land play spends it too (`PlayLandHandler`).
 * @property scope Whether the grant covers spells cast or every card played, lands included
 *   (Scout's Warning).
 */
@Serializable
data class FlashGrant(
    val filter: GameObjectFilter,
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn,
    val expiresForPlayerId: EntityId? = null,
    val nextSpellOnly: Boolean = false,
    val scope: FlashGrantScope = FlashGrantScope.SPELLS_CAST
)

/** Independent casting bans; cleanup removes only entries whose duration has ended. */
@Serializable
data class CantCastSpellsComponent(
    val restrictions: List<SpellCastRestriction> = listOf(SpellCastRestriction())
) : Component

/**
 * A resolved ban retains the granting context for source- and controller-relative filters.
 *
 * @property expiresAfterTurn For [PlayerEffectRemoval.EndOfYourNextTurn]: the ban ends at the
 *   cleanup of the first turn of [controllerId] numbered at or after this floor (the
 *   `Duration.EndOfYourNextTurn` mechanism). For [PlayerEffectRemoval.DuringYourNextTurn]: the ban
 *   binds only on a turn of its holder numbered at or after this floor, and ends at that turn's
 *   cleanup. Null for every other removal.
 * @property activeFromSpellCount The ban only binds once the player has cast this many spells this
 *   turn ([GameState.playerSpellsCastThisTurn]) — "You can cast only one more spell this turn"
 *   records the count at resolution plus one. Null binds at once.
 */
@Serializable
data class SpellCastRestriction(
    val spellFilter: GameObjectFilter = GameObjectFilter.Any,
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn,
    val sourceId: EntityId? = null,
    val controllerId: EntityId? = null,
    val expiresAfterTurn: Int? = null,
    val activeFromSpellCount: Int? = null,
    val includesLandPlays: Boolean = false
) {
    fun bindsNow(state: GameState, playerId: EntityId): Boolean =
        (activeFromSpellCount == null || (state.playerSpellsCastThisTurn[playerId] ?: 0) >= activeFromSpellCount) &&
            (removeOn != PlayerEffectRemoval.DuringYourNextTurn || isHoldersNextTurn(state, playerId))

    /** On the holder's first turn at or after the floor — a [PlayerEffectRemoval.DuringYourNextTurn] window. */
    fun isHoldersNextTurn(state: GameState, playerId: EntityId): Boolean =
        expiresAfterTurn != null && state.turnNumber >= expiresAfterTurn && state.isActiveTurnFor(playerId)
}

/** The [CantCastSpellsComponent] bans on [playerId] that bind right now. */
fun GameState.bindingCastBans(playerId: EntityId): List<SpellCastRestriction> =
    getEntity(playerId)?.get<CantCastSpellsComponent>()?.restrictions.orEmpty().filter { it.bindsNow(this, playerId) }

/**
 * Component indicating that a player can't search libraries — applied by
 * [com.wingedsheep.sdk.scripting.effects.CantSearchLibrariesEffect] (Shadow of Doubt: "Players
 * can't search libraries this turn"). Sibling of [CantCastSpellsComponent].
 *
 * Read by `GatherCardsExecutor` for a gather marked `search = true` (the searcher finds no
 * library cards) and by `EmitLibrarySearchedEventExecutor` (no search took place, so no
 * "whenever a player searches their library" event).
 */
@Serializable
data class CantSearchLibrariesComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * Marks a player as unable to play lands for the rest of this turn — applied by
 * [com.wingedsheep.sdk.scripting.effects.PreventLandPlaysThisTurnEffect] (Turf Wound, Rock
 * Jockey, Moonhold: "target player can't play lands this turn"). A lock rather than a count:
 * zeroing [LandDropsComponent.remaining] alone would still let a static extra land drop
 * (Fastbond, Azusa) or a later "you may play an additional land" (Explore) through.
 *
 * Read by [com.wingedsheep.engine.legalactions.utils.LandDropUtils.playerCantPlayLands], so the
 * legal-action enumerator and `PlayLandHandler` both honour it. Putting a land onto the
 * battlefield isn't playing it and stays legal. Removed at cleanup.
 */
@Serializable
data class CantPlayLandsComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * The permanents whose static effect this player has paid to ignore until end of turn — the
 * special action of CR 116.2d ("Any player may pay {2} for that player to ignore this effect until
 * end of turn", Leonin Arbiter). Keyed by [ObjectRef], so a permanent
 * that leaves and returns is a new object the payment no longer covers. Taken by
 * `IgnoreStaticEffectHandler`, read by `LibrarySearchRestrictions`, removed at cleanup.
 */
@Serializable
data class IgnoresStaticEffectsComponent(
    val sources: Set<ObjectRef>
) : Component

/**
 * The player can't block with more than [maxBlockers] creatures this combat — stamped by
 * [com.wingedsheep.sdk.scripting.effects.BlockerCountLimitThisCombatEffect] (Mirri, Weatherlight
 * Duelist). Stacked stamps keep the smallest cap. Read by `BlockPhaseManager` when this player
 * declares blockers; removed by `CombatManager.endCombat` with the rest of the combat state.
 */
@Serializable
data class BlockerCountLimitThisCombatComponent(val maxBlockers: Int) : Component

/**
 * Component indicating that a player can't gain life. Conferred directly on the player by
 * [com.wingedsheep.sdk.scripting.effects.LockLifeGainEffect] (Screaming Nemesis), so the lock is
 * independent of any source permanent — distinct from the
 * [com.wingedsheep.sdk.scripting.PreventLifeGain] static replacement, which ends when its
 * permanent leaves play.
 *
 * Consulted by [com.wingedsheep.engine.handlers.effects.DamageUtils.isLifeGainPrevented].
 *
 * @param removeOn When this component should be removed:
 *   - [PlayerEffectRemoval.Permanent] — rest of the game (default; Screaming Nemesis)
 *   - [PlayerEffectRemoval.EndOfTurn] — removed during end-of-turn cleanup
 *   - [PlayerEffectRemoval.UntilYourNextTurn] — removed after that player's next untap step
 */
@Serializable
data class CantGainLifeComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.Permanent
) : Component

/**
 * Component indicating that a player can't lose life (CR 119.8). Conferred by
 * [com.wingedsheep.sdk.scripting.effects.LockLifeLossEffect]; the sibling of [CantGainLifeComponent].
 * Consulted by [com.wingedsheep.engine.state.GameState.isLifeLossLocked] — every life-loss and
 * life-payment path reads it through there.
 */
@Serializable
data class CantLoseLifeComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.Permanent
) : Component

/**
 * The locks keeping a player from getting counters (CR 122.1 — players can have counters), each
 * conferred by a [com.wingedsheep.sdk.scripting.effects.LockPlayerCountersEffect]. The player-side
 * sibling of the projected `CANT_RECEIVE_COUNTERS` flag a permanent carries: players aren't
 * projected, so the lock lives on the player. Read through [GameState.cantGetCounters], which
 * `ProjectedState.canReceiveCounters` consults — the one question every counter-placing path
 * (effects, damage, proliferate, costs) already asks.
 *
 * A list because locks stack independently: two Suncleansers aimed at one player keep them locked
 * until both have left.
 */
@Serializable
data class CantGetCountersComponent(
    val locks: List<PlayerCounterLock> = emptyList()
) : Component

/**
 * One counter lock on a player.
 *
 * @param removeOn [PlayerEffectRemoval.EndOfTurn] (dropped at cleanup) or
 *   [PlayerEffectRemoval.Permanent] (never dropped by the clock).
 * @param whileSource For a "for as long as [source] remains on the battlefield" lock: the source
 *   *object* as it was when the lock was created. The lock holds only while that same object is on
 *   the battlefield; once it leaves, a later object of the same card has a new identity, so the
 *   lock can't come back (CR 611.2b).
 */
@Serializable
data class PlayerCounterLock(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.Permanent,
    val whileSource: com.wingedsheep.engine.state.ObjectRef? = null
) {
    /** Whether this lock is in force in [state]. */
    fun holds(state: GameState): Boolean = whileSource == null ||
        (state.isCurrentObject(whileSource) && state.logicalZone(whileSource.entityId)?.zoneType == Zone.BATTLEFIELD)
}

/**
 * Component indicating that a player cannot activate planeswalkers' loyalty abilities for the
 * rest of this turn. Applied by effects like Revel in Silence. Sibling of [CantCastSpellsComponent].
 *
 * When present on a player entity, that player's loyalty-ability activations are suppressed in
 * ActivatedAbilityEnumerator and rejected by ActivateAbilityHandler.validate.
 *
 * @param removeOn When this component should be removed:
 *   - [PlayerEffectRemoval.EndOfTurn] — removed during end-of-turn cleanup (default)
 *   - [PlayerEffectRemoval.Permanent] — stays until explicitly removed
 */
@Serializable
data class CantActivateLoyaltyAbilitiesComponent(
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * Grants permission to cast creature spells from graveyard by paying the forage
 * additional cost (exile 3 cards from graveyard or sacrifice a Food).
 * Creatures cast this way enter with a finality counter.
 *
 * Applied by Osteomancer Adept's activated ability. Removed at end of turn.
 *
 * @param sourceId The permanent that granted this permission (for tracking)
 */
@Serializable
data class MayCastCreaturesFromGraveyardWithForageComponent(
    val sourceId: EntityId? = null,
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * Tracks the number of cards a player has drawn during the current turn.
 * Reset to 0 at the start of each turn (for ALL players, since "each turn"
 * means every turn, not just your own).
 *
 * Used by RevealFirstDrawEachTurn to determine when to emit reveal events.
 */
@Serializable
data class CardsDrawnThisTurnComponent(
    val count: Int = 0,
    /** Excludes the first card actually drawn in each of this player's draw steps. */
    val outsideNormalDrawCount: Int = 0,
    /** Snapshot from the immediately preceding turn, irrespective of whose turn it was. */
    val lastTurnCount: Int = 0
) : Component

/**
 * How many cards this player had in hand **at the beginning of the current turn** — a snapshot,
 * not a running count. Written for every player in `BeginningPhaseManager.performUntapStep`, the
 * first turn-based action of every turn (CR 502), and overwritten there each turn.
 *
 * The untap step is the honest place for it: no player receives priority during untap (CR 502.3),
 * so this value is still exactly "at the beginning of this turn" when an upkeep ability reads it,
 * and unlike `TurnManager.startTurn` the untap step also runs on the game's very first turn (the
 * mulligan phase advances into it), so there is no turn where the snapshot is missing.
 *
 * Backs [com.wingedsheep.sdk.scripting.values.TurnTracker.CARDS_IN_HAND_AT_TURN_START] and, through
 * it, Mindstorm Crown's "if you had no cards in hand at the beginning of this turn".
 */
@Serializable
data class CardsInHandAtTurnStartComponent(
    val count: Int = 0
) : Component

/**
 * How many untapped lands this player controlled **at the beginning of the current turn**. Written
 * alongside [CardsInHandAtTurnStartComponent] in `BeginningPhaseManager.performUntapStep`, before the
 * active player's permanents phase in or untap, and overwritten there each turn.
 *
 * Backs [com.wingedsheep.sdk.scripting.values.TurnTracker.UNTAPPED_LANDS_AT_TURN_START] and, through
 * it, Power Surge.
 */
@Serializable
data class UntappedLandsAtTurnStartComponent(
    val count: Int = 0
) : Component

/**
 * Number of equip abilities this player has activated during the current turn. Reset to 0 at
 * turn start by TurnManager. Read by Forge Anew's [com.wingedsheep.sdk.scripting.FreeFirstEquipEachTurn]
 * to know whether the next equip is the "first equip this turn" (count == 0) that may be paid for
 * with {0}.
 */
@Serializable
data class EquipActivationsThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Number of exhaust abilities (CR 702.177) this player has activated during the current turn. Reset
 * to 0 at turn start by TurnManager, alongside the other per-turn player trackers.
 *
 * Read by [com.wingedsheep.sdk.scripting.conditions.PlayerActivatedExhaustAbilitiesThisTurn], whose
 * negation gates Elvish Refueler's
 * [com.wingedsheep.sdk.scripting.ExtraOnceOnlyActivations] permission — "as long as you haven't
 * activated an exhaust ability this turn". Counted at activation time (CR 602.2), so it includes an
 * exhaust ability that was later countered or whose source has left the battlefield.
 */
@Serializable
data class ExhaustAbilitiesActivatedThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * The permanents whose activated abilities this player has activated during the current turn,
 * each as it was when the activation began — mana abilities included, whether activated by hand
 * or tapped by auto-pay, crew and saddle included. Reset for every player at turn start by
 * TurnManager.
 *
 * Read by a [com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost] with `firstEachTurn`
 * (Tezzeret, Betrayer of Flesh — "The first activated ability of an artifact you activate each
 * turn costs {2} less to activate"): the discount applies only while no recorded source matches
 * the static's filter. Recording is independent of any such static being on the battlefield, so
 * activations made before it arrived still count, as its ruling requires.
 *
 * Each entry is a lightweight [com.wingedsheep.engine.state.components.stack.EntitySnapshot]
 * (see `activationSourceSnapshot`) carrying only the identity, controller, projected type line,
 * sub/supertypes, keywords and token-ness — what `PredicateEvaluator.matchesSnapshot` answers.
 * Only permanents are recorded: "an artifact" in rules text means an artifact permanent
 * (CR 109.2), so a cycled artifact card is not one. Identical snapshots are stored once, so a
 * repeated activation of the same unchanged permanent leaves the component untouched.
 */
@Serializable
data class PermanentAbilitiesActivatedThisTurnComponent(
    val sources: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
    val graveyardActivations: Int = 0,
    /** Count activations separately from the deduplicated list of sources. */
    val landsTappedForMana: Int = 0,
    /** Which of exhaust, power-up and boast this player has activated an ability of. */
    val onceOnlyKinds: Set<com.wingedsheep.sdk.scripting.OnceOnlyAbilityKind> = emptySet(),
    /** Permanent targets as of announcement, even when the activation source was in another zone. */
    val targetedPermanents: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
) : Component

/**
 * Number of loyalty abilities (CR 606) this player has activated during the current turn. Reset to
 * 0 for every player at turn start by TurnManager. Backs
 * [com.wingedsheep.sdk.scripting.values.TurnTracker.LOYALTY_ABILITIES_ACTIVATED] — "if you've
 * activated a loyalty ability this turn" (Kiora of Salt and Sand). Unlike the per-planeswalker
 * CR 606.3 tally on `AbilityActivatedThisTurnComponent`, this lives on the player, so it survives
 * the planeswalker leaving the battlefield.
 */
@Serializable
data class LoyaltyAbilitiesActivatedThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Number of dilemmas this player has faced during the current turn — mode choices for spells and
 * abilities, one per choice. Advanced only by [com.wingedsheep.engine.mechanics.modal.Dilemmas];
 * reset to 0 for every player at turn start by TurnManager. Backs
 * [com.wingedsheep.sdk.scripting.values.TurnTracker.DILEMMAS_FACED].
 */
@Serializable
data class DilemmasFacedThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * One "you may activate loyalty abilities of [filter] more freely" permission: [instantSpeed] lifts
 * the sorcery-timing half of CR 606.3 (Jace's Machinations), [times] raises the once-per-turn half
 * (Urza Assembles the Titans; 1 leaves it alone), and [additionalActivations] adds to it (The Chain
 * Veil; summed across grants).
 */
@Serializable
data class LoyaltyActivationPermission(
    val filter: GameObjectFilter,
    val instantSpeed: Boolean = false,
    val times: Int = 1,
    val additionalActivations: Int = 0,
)

/**
 * A player's loyalty-activation permissions, written by
 * [com.wingedsheep.sdk.scripting.effects.GrantLoyaltyActivationPermissionEffect]. Grants stack by
 * appending; each filter is matched against the planeswalker on projected state when its ability is
 * offered or activated, so planeswalkers that enter after the grant are covered. The component is
 * removed whole at cleanup when [removeOn] is [PlayerEffectRemoval.EndOfTurn].
 */
@Serializable
data class LoyaltyActivationPermissionsComponent(
    val grants: List<LoyaltyActivationPermission> = emptyList(),
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * One "you may tap [filter] you don't control for mana" permission, and the spending restriction
 * the mana it makes carries (null = unrestricted).
 */
@Serializable
data class TapForManaGrant(
    val filter: GameObjectFilter,
    val restriction: com.wingedsheep.sdk.scripting.effects.ManaRestriction? = null,
)

/**
 * A player's turn-scoped permissions to tap permanents they don't control for mana (Piracy), set by
 * [com.wingedsheep.sdk.scripting.effects.TapForManaPermanentsYouDontControlEffect]. Grants stack by
 * appending; the component is removed whole at cleanup when [removeOn] is
 * [PlayerEffectRemoval.EndOfTurn]. Read through
 * [com.wingedsheep.engine.mechanics.mana.BorrowedManaAbilities].
 */
@Serializable
data class TapForManaGrantsComponent(
    val grants: List<TapForManaGrant> = emptyList(),
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * Tracks the total damage dealt to a player during the current turn.
 * Includes both combat and non-combat damage. Prevented damage is not counted.
 * Cleared at end of turn by TurnManager.
 *
 * Used by Final Punishment: "Target player loses life equal to the damage
 * already dealt to that player this turn."
 *
 * [noncombatAmount] is the noncombat slice of [amount] — `TurnTracker.NONCOMBAT_DAMAGE_RECEIVED`
 * (Chandra's Incinerator).
 */
@Serializable
data class DamageReceivedThisTurnComponent(
    val amount: Int = 0,
    val noncombatAmount: Int = 0,
) : Component

/**
 * Tracks the total damage dealt to a player this turn *by artifact sources* (a source that is an
 * artifact when it deals the damage — CR 109.5 / 702.16-style source typing). Both combat and
 * non-combat artifact damage counts; prevented damage does not (the accumulator is only incremented
 * for damage that is actually dealt). Cleared at end of turn alongside [DamageReceivedThisTurnComponent].
 *
 * Used by Reverse Polarity: "You gain X life, where X is twice the damage dealt to you so far this
 * turn by artifacts." Read via `DynamicAmount.TurnTracking(player, TurnTracker.DAMAGE_RECEIVED_FROM_ARTIFACTS)`.
 */
@Serializable
data class DamageReceivedFromArtifactsThisTurnComponent(
    val amount: Int = 0
) : Component

/**
 * Tracks the total mana spent on casting spells during the current turn.
 *
 * Used by the Expend mechanic (Bloomburrow): "Whenever you expend N" triggers
 * when the player's cumulative mana spent on spells crosses the N threshold.
 * The trigger detects the "crossing" by comparing previous vs current total,
 * ensuring each threshold fires at most once per turn.
 *
 * Reset at turn start by TurnManager.
 *
 * @param totalSpent Cumulative mana spent on casting spells this turn
 */
@Serializable
data class ManaSpentOnSpellsThisTurnComponent(
    val totalSpent: Int = 0
) : Component

/**
 * Tracks the number of nontoken creatures that died under this player's (last-known) control
 * during the current turn. Cleared at end of turn by CleanupPhaseManager.
 *
 * Used by Vile Redeemer: "for each nontoken creature that died under your control this turn."
 * "Put into your graveyard" counts by owner instead, off [CreatureDeathsThisTurnComponent]
 * (Caller of the Claw).
 */
@Serializable
data class NonTokenCreaturesDiedThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Tracks the number of all creatures (including tokens) that died under this player's
 * control during the current turn. Cleared at end of turn by CleanupPhaseManager.
 *
 * Used by Season of Loss: "Draw a card for each creature that died under your control this turn."
 */
@Serializable
data class CreaturesDiedThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Tracks the number of artifacts (including tokens) put into a graveyard from the battlefield
 * under this player's control during the current turn. Cleared at end of turn by
 * CleanupPhaseManager alongside [CreaturesDiedThisTurnComponent].
 *
 * Summed across all players (`TurnTracking(Player.Each, TurnTracker.ARTIFACTS_DIED)`) this is the
 * game-wide count Anzrag's Rampage asks for: "the number of artifacts that were put into
 * graveyards from the battlefield this turn."
 */
@Serializable
data class ArtifactsDiedThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Tracks the number of permanents of any type (including tokens) put into a graveyard from the
 * battlefield under this player's control during the current turn — the type-agnostic sibling of
 * [ArtifactsDiedThisTurnComponent], cleared with it at end of turn. Summed across all players it
 * is the game-wide "a permanent was put into a graveyard from the battlefield this turn".
 */
@Serializable
data class PermanentsPutIntoGraveyardFromBattlefieldThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Records each creature that died under this player's control during the current turn — one
 * [deaths] entry per death, in death order: a lean [EntitySnapshot] of the creature as it last
 * existed on the battlefield (CR 603.10 / last-known information) — its projected name, type line,
 * subtypes, colors, P/T, keywords, counters and token / face-down status — so a creature that loses
 * its types after death is still recorded as it was when it died. A face-down creature is recorded
 * with no name (CR 708.2a).
 *
 * Cleared at end of turn by CleanupPhaseManager alongside [CreaturesDiedThisTurnComponent].
 *
 * Backs the filtered death condition
 * ([com.wingedsheep.sdk.scripting.conditions.CreatureDiedThisTurnMatching], matched through
 * `PredicateEvaluator.matchesSnapshot`): "a Goblin died this turn", "a non-Zombie creature died this
 * turn" (Undead Sprinter, DSK), "a creature not named Ebondeath, Dracolich died this turn" (AFR).
 * Summed across all players this gives the game-wide record, since that condition is global by default.
 */
@Serializable
data class CreatureDeathsThisTurnComponent(
    val deaths: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList()
) : Component

/**
 * One permanent destroyed by a spell or ability this turn: its last-known characteristics (a
 * filter-ready [com.wingedsheep.engine.state.components.stack.EntitySnapshot]) and [destroyedBy],
 * the player who controlled the spell or ability that destroyed it.
 */
@Serializable
data class PermanentDestructionRecord(
    val permanent: com.wingedsheep.engine.state.components.stack.EntitySnapshot,
    val destroyedBy: EntityId
)

/**
 * Records each permanent destroyed by a spell or ability (CR 701.8a) while under this player's
 * control this turn — credited to the last-known controller, in destruction order. Written by
 * `ZoneTransitionService` from `ZoneEntryOptions.destroyedBy`; a destruction replaced by another
 * destination, a sacrifice, and state-based destruction (no spell or ability performs it) aren't
 * recorded. Cleared at end of turn by CleanupPhaseManager. Backs
 * [com.wingedsheep.sdk.scripting.conditions.PermanentDestroyedThisTurn] (Cobra Trap).
 */
@Serializable
data class PermanentsDestroyedThisTurnComponent(
    val destructions: List<PermanentDestructionRecord> = emptyList()
) : Component

/**
 * One spell countered this turn: its characteristics as it last existed on the stack (a filter-ready
 * [com.wingedsheep.engine.state.components.stack.EntitySnapshot]) and [counteredBy], the player who
 * controlled the spell or ability that countered it.
 */
@Serializable
data class SpellCounterRecord(
    val spell: com.wingedsheep.engine.state.components.stack.EntitySnapshot,
    val counteredBy: EntityId
)

/**
 * Records each spell this player cast that a spell or ability countered this turn (CR 701.6a), in
 * counter order — whatever the destination (graveyard, hand, library, exile). Written by
 * `SpellCounterer`; a counter replaced by "exile it instead" and a spell that doesn't resolve for
 * want of legal targets aren't recorded. Cleared at end of turn by CleanupPhaseManager. Backs
 * [com.wingedsheep.sdk.scripting.conditions.SpellCounteredThisTurn] (Summoning Trap).
 */
@Serializable
data class SpellsCounteredThisTurnComponent(
    val counters: List<SpellCounterRecord> = emptyList()
) : Component

/**
 * Tracks the number of permanents — of any type, token or nontoken — that left the
 * battlefield this turn while under this player's control. Credited to the last-known
 * controller at the moment of departure (so a Threaten-style steal-and-sacrifice
 * counts for the thief, not the original owner). Cleared at end of turn by
 * CleanupPhaseManager.
 *
 * Used by Shortcut to Mushrooms (LTR): "if a permanent you controlled left the
 * battlefield this turn".
 */
@Serializable
data class PermanentLeftBattlefieldThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Tracks the number of creatures — including tokens — that left the battlefield this turn while
 * under this player's control, regardless of destination (death, exile, bounce, …). The
 * creature-scoped sibling of [PermanentLeftBattlefieldThisTurnComponent]; credited to the
 * last-known controller at the moment of departure. Cleared at end of turn by CleanupPhaseManager.
 *
 * Used by Kutzil's Flanker (LCI): "for each creature that left the battlefield under your control
 * this turn" (read via `DynamicAmount.TurnTracking(You, CREATURES_LEFT_BATTLEFIELD)`).
 */
@Serializable
data class CreatureLeftBattlefieldThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Tracks the number of creatures that were exiled from opponents' control this turn.
 * Used by Vren, the Relentless: "create X tokens where X is the number of creatures
 * that were exiled under your opponents' control this turn."
 *
 * Stored on the player who controls the exiling effect (i.e., Vren's controller).
 * Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data class OpponentCreaturesExiledThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * Marks that this player has cycled a card during the current turn. Set by the cycling handlers
 * (plain and typecycling) and cleared at end of turn by CleanupPhaseManager; read to compute
 * `CardCycledEvent.firstThisTurn` ("whenever you cycle another card for the first time each
 * turn", Valiant Rescuer).
 */
@Serializable
data class CycledThisTurnComponent(val count: Int = 1) : Component

/**
 * Marks that this player has investigated (CR 701.16a) during the current turn. Set by the
 * `InvestigateExecutor` after each investigate and cleared at end of turn by CleanupPhaseManager;
 * read to compute `InvestigatedEvent.firstThisTurn` ("whenever you investigate for the first time
 * each turn", Erdwal Illuminator).
 */
@Serializable
data object InvestigatedThisTurnComponent : Component

/**
 * Tracks whether this player has gained life during the current turn.
 * Set whenever life is gained by this player.
 * Cleared at end of turn by CleanupPhaseManager.
 *
 * Used for conditions like "if you gained life this turn" (Lunar Convocation).
 */
@Serializable
data object LifeGainedThisTurnComponent : Component

/**
 * Tracks the total amount of life this player has gained during the current turn.
 * Accumulates across all life-gain events. Cleared at end of turn by CleanupPhaseManager.
 *
 * Used for `DynamicAmount.TurnTracking(player, TurnTracker.LIFE_GAINED)` — e.g.
 * Bre of Clan Stoutarm's "less than or equal to the amount of life you gained this turn".
 */
@Serializable
data class LifeGainedAmountThisTurnComponent(val amount: Int = 0) : Component

/**
 * Tracks whether this player has lost life during the current turn.
 * Set whenever a LifeChangedEvent with a non-gain reason is emitted for this player.
 * Cleared at end of turn by CleanupPhaseManager.
 *
 * Used for conditions like "if an opponent lost life this turn" (Hired Claw).
 */
@Serializable
data object LifeLostThisTurnComponent : Component

/**
 * Tracks the total amount of life this player has lost during the current turn — damage taken,
 * life-loss effects and life paid as a cost all accumulate here. Cleared at end of turn by
 * CleanupPhaseManager.
 *
 * The amount-carrying sibling of [LifeLostThisTurnComponent], mirroring
 * [LifeGainedAmountThisTurnComponent]. Read by
 * `DynamicAmount.TurnTracking(player, TurnTracker.LIFE_LOST_AMOUNT)` — e.g. Rowan, Scion of War's
 * "where X is the amount of life you lost this turn". Life *gained* is tracked separately and
 * never nets against this total (Rowan's rulings: gaining 3 and losing 3 leaves X = 3).
 */
@Serializable
data class LifeLostAmountThisTurnComponent(val amount: Int = 0) : Component

/**
 * Tracks the number of cards that left this player's graveyard this turn.
 * Cleared at end of turn by CleanupPhaseManager.
 *
 * Used for conditions like "if three or more cards left your graveyard this turn"
 * (Bonecache Overseer).
 */
@Serializable
data class CardsLeftGraveyardThisTurnComponent(val count: Int = 0, val creatures: Int = 0) : Component

/**
 * Counts the cards this player has cycled this game, keyed on the cycled card's name. Never
 * cleared — the scope is the whole game. Bumped by the cycling and typecycling handlers when the
 * card is discarded to pay the cost (CR 702.29f: typecycling is cycling).
 *
 * Backs [com.wingedsheep.sdk.scripting.values.DynamicAmount.CardsCycledThisGame] — "if you've
 * cycled a card named Yidaro, Wandering Monster four or more times this game".
 */
@Serializable
data class CardsCycledThisGameComponent(val countsByName: Map<String, Int> = emptyMap()) : Component {
    val total: Int get() = countsByName.values.sum()

    fun count(cardName: String?): Int = if (cardName == null) total else countsByName[cardName] ?: 0

    fun record(cardName: String): CardsCycledThisGameComponent =
        CardsCycledThisGameComponent(countsByName + (cardName to (countsByName[cardName] ?: 0) + 1))
}

/**
 * How many spells this player has cast this game, in total and by spell name. Never cleared.
 * Written by `CastRecords` alongside the per-turn counts; backs
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.SpellsCastThisGame] — "if this spell is the
 * first spell you've cast this game" (Once Upon a Time), and with a name "you've cast another
 * spell named Approach of the Second Sun this game". A face-down cast counts toward [count] only.
 */
@Serializable
data class SpellsCastThisGameComponent(
    val count: Int = 0,
    val countsByName: Map<String, Int> = emptyMap(),
) : Component {
    fun count(cardName: String?): Int = if (cardName == null) count else countsByName[cardName] ?: 0

    fun record(cardName: String?): SpellsCastThisGameComponent = SpellsCastThisGameComponent(
        count = count + 1,
        countsByName = if (cardName == null) countsByName else countsByName + (cardName to (countsByName[cardName] ?: 0) + 1),
    )
}

/**
 * One extra turn (CR 500.7) that has been created but has not begun, with the riders that apply
 * *during that turn*. They live on the turn, not on the effect that made it, so a turn that is
 * skipped as it would begin (Ugin's Nexus, Trouble in Pairs) never applies them.
 *
 * @property loseAtEndStep "At the beginning of that turn's end step, you lose the game" (Last
 *   Chance, Final Fortune).
 * @property powerUpAbilitiesCantBeActivated "During that turn, power-up abilities can't be
 *   activated" (Kang the Conqueror) — global, not scoped to the turn's taker.
 * @property damageCantBePrevented "During that turn, damage can't be prevented" (Alchemist's
 *   Gambit) — global too.
 * @property skipUntapStep "Skip the untap step of that turn" (Savor the Moment).
 * @property created When this turn was created relative to the other pending ones, whoever takes
 *   them: the highest goes first (CR 500.7). See [com.wingedsheep.engine.core.ExtraTurnQueue].
 */
@Serializable
data class PendingExtraTurn(
    val loseAtEndStep: Boolean = false,
    val powerUpAbilitiesCantBeActivated: Boolean = false,
    val damageCantBePrevented: Boolean = false,
    val skipUntapStep: Boolean = false,
    val created: Int = 0,
)

/**
 * A player's extra turns (CR 500.7). [pending] holds the extra turns created for them that haven't
 * begun yet, the one that begins next first: each is pushed on by `TakeExtraTurnExecutor.insertExtraTurn`,
 * and spent by `TurnManager` when it begins or is skipped. Which player's comes first is
 * [com.wingedsheep.engine.core.ExtraTurnQueue]'s to say. [begun] is never cleared:
 * it backs [com.wingedsheep.sdk.scripting.values.DynamicAmount.ExtraTurnsBegunThisGame] — "if you
 * haven't begun an extra turn this game" (H.M.S. Bounty, Unlikely Timeship).
 */
@Serializable
data class ExtraTurnsComponent(val pending: List<PendingExtraTurn> = emptyList(), val begun: Int = 0) : Component


/**
 * Tracks the number of permanents (tokens included) put into this player's hand from the
 * battlefield this turn, keyed on the owner. Cleared at end of turn by CleanupPhaseManager.
 *
 * Used for "if a permanent was put into your hand from the battlefield this turn" (Barrin,
 * Tolarian Archmage).
 */
@Serializable
data class PermanentsPutIntoHandFromBattlefieldThisTurnComponent(val count: Int = 0) : Component

/**
 * Tracks the number of this player's (owned) cards that were put into exile this turn. Tokens are
 * excluded — a token briefly placed in exile isn't a card. Summed across all players it yields the
 * game-wide "cards put into exile this turn" count. Reset to 0 for every player at the start of
 * each turn by [com.wingedsheep.engine.core.TurnManager].
 *
 * Used for conditions like "if one or more cards were put into exile this turn" (Ennis, Debate
 * Moderator).
 */
@Serializable
data class CardsPutIntoExileThisTurnComponent(val count: Int = 0) : Component

/**
 * Marker: this player scried or surveilled this turn. Set by `EmitScriedEventExecutor` and
 * `EmitSurveiledEventExecutor` — the two places a scry / surveil event is emitted — and cleared at
 * end of turn by CleanupPhaseManager. Read through `TurnTracker.SCRIED_OR_SURVEILED`.
 */
@Serializable
data object ScriedOrSurveiledThisTurnComponent : Component

/**
 * Marker: this player surveilled this turn — the surveil-only half of
 * [ScriedOrSurveiledThisTurnComponent]. Set by `EmitSurveiledEventExecutor` alongside it, cleared at
 * end of turn by CleanupPhaseManager. Read through `TurnTracker.SURVEILED` ("if you've surveilled
 * this turn", Darkblade Agent) and, before it is set, to stamp `SurveiledEvent.firstThisTurn`
 * ("whenever you surveil for the first time each turn", Whispering Snitch).
 */
@Serializable
data object SurveiledThisTurnComponent : Component

/**
 * Every permanent this player has sacrificed this turn (controller-scoped), each frozen as it stood
 * just before it was sacrificed — projected type line, subtypes, colors, controller, name, mana
 * value and token-ness. Appended by `ZoneTransitionService.trackPermanentSacrifice` on the
 * sacrificing player and cleared at end of turn by `CleanupPhaseManager`.
 *
 * Backs `DynamicAmount.PermanentsSacrificedThisTurn(player, filter)`: "if you sacrificed one or more
 * permanents this turn, ... deals that much damage" (Sawblade Skinripper, unfiltered), "if you've
 * sacrificed an artifact / a Food this turn" (Suspicious Detonation, Bonecache Overseer), "a nontoken
 * permanent" (Evendo Brushrazer) and "three or more Clues" (Briarbridge Patrol). Because each entry
 * is a snapshot, a sacrificed token that has ceased to exist still counts, and so does a permanent
 * that matched only through a continuous effect.
 *
 * Distinct from the game-wide turn-scoped `GameState.permanentsSacrificedThisTurn` counter (which sums
 * every player's sacrifices for "for each permanent sacrificed this turn" cost reductions).
 */
@Serializable
data class PermanentsSacrificedThisTurnComponent(
    val sacrificed: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
) : Component

/**
 * Tracks the (graveyard-resident) entity ids of this player's cards that were discarded this turn.
 * Every discard site records its cards here via `ZoneTransitionService.trackDiscard`, regardless of
 * where the card ultimately ends up (a discard diverted onto the battlefield by a replacement still
 * counts as a discard). Reset to an empty list for every player at the start of each turn by
 * [com.wingedsheep.engine.core.TurnManager].
 *
 * Three roles with deliberately different lifetimes:
 *  - [count] — total cards discarded this turn (monotonic). Backs `TurnTracker.CARDS_DISCARDED`
 *    (`DynamicAmount.TurnTracking`) — e.g. Green Goblin, Revenant "draw a card for each card you've
 *    discarded this turn". Never decremented mid-turn: a discarded card that later leaves the
 *    graveyard was still discarded this turn.
 *  - [history] — the same discards as ids, in discard order (a card discarded twice is listed
 *    twice), never pruned. The entries before a [com.wingedsheep.engine.core.CardsDiscardedEvent]'s
 *    `priorDiscardsThisTurn` are what the discard trigger's `firstTimeEachTurn` axis searches
 *    (Veronica, Dissident Scribe); [undefinedCharacteristics] marks the ones discarded with
 *    undefined characteristics, which no card predicate matches.
 *  - [cardIds] — entity ids of discarded-this-turn cards **still identifiable as that discarded
 *    object**. Membership backs the `YouDiscardedThisCardThisTurn` condition that gates the Mayhem
 *    keyword (CR 702.187b) and `StatePredicate.DiscardedThisTurn` (Shadow of the Grave). Entity ids
 *    are stable across the hand→graveyard move, so the id recorded at discard equals the object now
 *    in the graveyard — but per CR 400.7 a card that moves again (reanimated, exiled, bounced, cast)
 *    becomes a **new object**, so its id is pruned on any later `moveToZone` and on any cast. The one
 *    exception is an uncast madness card going exile → graveyard, which stays findable (CR 400.7k).
 *    That stops a Mayhem spell being recast every time it resolves back.
 */
@Serializable
data class CardsDiscardedThisTurnComponent(
    val cardIds: List<EntityId> = emptyList(),
    val count: Int = 0,
    val history: List<EntityId> = emptyList(),
    val undefinedCharacteristics: Set<EntityId> = emptySet()
) : Component

/**
 * The zone each land this player **played** this turn (CR 305.1 special action) was played from —
 * one entry per land play, HAND for a normal land drop and GRAVEYARD / EXILE / LIBRARY for a play
 * permission (Mayhem, Muldrotha, Crucible, …). Appended by `PlayLandHandler` on every land play,
 * reset per-turn in `TurnManager`. Backs `Conditions.YouPlayedLandThisTurn(fromZone/fromZoneOtherThan)`
 * — e.g. the land half of Spider-Man 2099's end-step intervening-if is `fromZoneOtherThan = Zone.HAND`.
 * Mirrors the spell path's per-cast `castFromZone` provenance; land plays are otherwise tracked only
 * as a count (`LandDropsComponent`) with no zone-of-origin.
 */
@Serializable
data class LandsPlayedThisTurnComponent(
    val fromZones: List<Zone> = emptyList()
) : Component

/**
 * Tracks the total noncombat damage red sources this player controlled have dealt this turn
 * (controller-scoped). Incremented in `DamageUtils.dealDamageToTarget` on the damage source's
 * controller whenever a red source deals a positive amount of noncombat damage, and cleared at
 * end of turn by `CleanupPhaseManager`. Backs `TurnTracker.RED_NONCOMBAT_DAMAGE_DEALT` — the
 * Temple of Power (back of Ojer Axonil, Deepest Might) transform gate ("Activate only if red
 * sources you controlled dealt 4 or more noncombat damage this turn").
 */
@Serializable
data class RedNoncombatDamageDealtThisTurnComponent(val amount: Int = 0) : Component

/**
 * The creature types of every source this player controlled that dealt combat damage to a player
 * *this turn*, each read as the source was at the moment it dealt that damage (projected, so a
 * changeling or a type-changing effect counts). Recorded on the source's controller by
 * `CombatDamageManager` and cleared at end of turn by `CleanupPhaseManager`. Backs prowl's
 * legality gate (CR 702.76a): "a player was dealt combat damage this turn by a source that, at the
 * time it dealt that damage, was under your control and had any of this spell's creature types".
 */
@Serializable
data class ProwlDamageTypesThisTurnComponent(val creatureTypes: Set<String> = emptySet()) : Component

/**
 * One damage source, identified as the *object* it was when it dealt the damage.
 *
 * [incarnation] is the source's battlefield-entry timestamp, or 0 for a source that wasn't on the
 * battlefield (a spell on the stack). It is what makes a permanent that left and came back count as
 * a second source: an object that changes zones becomes a new object (CR 400.7), and the engine
 * reuses the entity id across that move, so the id alone would collapse the two into one.
 */
@Serializable
data class DamageSourceIdentity(
    val entityId: EntityId,
    val incarnation: Long = 0L
)

/**
 * The distinct sources this player controlled that have dealt damage this turn — the set behind
 * Case of the Burning Masks's "three or more sources you controlled dealt damage this turn"
 * (`TurnTracker.DAMAGE_SOURCES`).
 *
 * Recorded on the *damage-time* controller, which is exactly what the printed ruling asks for: you
 * need to have controlled the sources only when they dealt the damage, so a source that dies or
 * changes hands afterwards still counts. A set, so a permanent that deals damage several times in
 * a turn (double strike, an extra combat, a ping ability) counts once — but a source that left and
 * returned counts twice, because its [DamageSourceIdentity.incarnation] changed. Cleared at end of
 * turn by `CleanupPhaseManager`.
 */
@Serializable
data class DamageSourcesThisTurnComponent(
    val sources: Set<DamageSourceIdentity> = emptySet(),
    val greatestAmount: Int = 0,
    /** Those that were creatures dealing combat damage to a player (`CREATURES_DEALT_COMBAT_DAMAGE_TO_PLAYER`). */
    val creaturesThatHitPlayersInCombat: Set<DamageSourceIdentity> = emptySet(),
) : Component {
    fun adding(source: DamageSourceIdentity, amount: Int = 0): DamageSourcesThisTurnComponent = copy(
        sources = if (source in sources) sources else sources + source,
        greatestAmount = maxOf(greatestAmount, amount),
    )
}

/**
 * The set of distinct elemental bending keyword actions ([BendType]: waterbend, earthbend,
 * firebend, airbend) this player has performed this turn (CR 701.65–701.67 / 702.189). Folded in by
 * `BendEvents.record` whenever the player bends, and reset to empty for every player at the start of
 * each turn by `TurnManager`.
 *
 * Read via `TurnTracker.DISTINCT_BENDS` (the set's size, 0–4); `Compare(TurnTracking(You,
 * DISTINCT_BENDS), GTE, Fixed(4))` backs "if you've done all four this turn" (Avatar Aang).
 */
@Serializable
data class BendsThisTurnComponent(val types: Set<BendType> = emptySet()) : Component

/**
 * Tracks whether a permanent entered the battlefield face down under this player's control during
 * the current turn (morph, manifest, disguise, cloak, or any face-down entry). Incremented in
 * `ZoneTransitionService` at the moment of a face-down battlefield entry and cleared at the turn
 * boundary by `CleanupPhaseManager`.
 *
 * Backs Oblivious Bookworm's "...unless a permanent entered the battlefield face down under your
 * control this turn..." via the `PermanentEnteredFaceDownThisTurn` condition.
 */
@Serializable
data class PermanentEnteredFaceDownThisTurnComponent(val count: Int = 0) : Component

/**
 * Tracks whether this player turned a permanent face up during the current turn (morph/disguise
 * turn-up special action, or any "turn it face up" effect). Incremented in the turn-face-up
 * handler and cleared at the turn boundary by `CleanupPhaseManager`.
 *
 * Backs Oblivious Bookworm's "...or you turned a permanent face up this turn." via the
 * `PlayerTurnedPermanentFaceUpThisTurn` condition.
 */
@Serializable
data class TurnedPermanentFaceUpThisTurnComponent(val count: Int = 0) : Component

/**
 * Tracks the number of permanent (nontoken) cards put into this player's graveyard from
 * any zone during the current turn — i.e. the number of times this player has
 * "descended" per CR 700.11. Cleared at end of turn by CleanupPhaseManager.
 *
 * Per CR 700.11 / Scryfall ruling, the cards do not need to still be in the graveyard;
 * the count is a pure event tracker.
 *
 * Used for the descend gate ("if you descended this turn", Ruin-Lurker Bat) and the
 * descend N / fathomless descent ability words ("if you descended four or more times
 * this turn", "the number of times you descended this turn").
 */
@Serializable
data class PlayerDescendedThisTurnComponent(val count: Int = 0) : Component

/**
 * Tracks the number of creature cards put into this player's graveyard from any zone during
 * the current turn. Cleared at end of turn by CleanupPhaseManager.
 *
 * The creature-typed sibling of [PlayerDescendedThisTurnComponent], recorded by the same
 * `moveToZone` hook and keyed the same way — on the card's **owner** ("your graveyard" is the
 * owner's graveyard), from any origin zone, tokens excluded (a token isn't a card, CR 111.6).
 * Like descend it is pure turn history: the card need not still be in the graveyard, so
 * reanimating it later in the turn doesn't clear the count.
 *
 * Backs Murders at Karlov Manor's "if a creature card was put into your graveyard from anywhere
 * this turn" (Macabre Reconstruction's cost reduction).
 */
@Serializable
data class CreatureCardsPutIntoGraveyardThisTurnComponent(val count: Int = 0) : Component

/**
 * Counts the cards put into this player's graveyard during the current turn, by the zone each came
 * **from** — library (milled, surveilled, any other library → graveyard move), hand (discarded, or
 * put there by an effect), stack, and so on. Cleared at end of turn by CleanupPhaseManager.
 *
 * Recorded by the same `moveToZone` hook as [CreatureCardsPutIntoGraveyardThisTurnComponent] and
 * keyed on the card's owner, tokens excluded (a token isn't a card, CR 111.6). Turn history, not a
 * graveyard scan: a card that later leaves the graveyard still counts.
 *
 * Backs `TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY` (Cruel Calculations) and
 * `TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_HAND` (Welcome the Dead sums the two).
 *
 * Keeps the serial name of the library-only counter it replaced, so a game saved mid-turn before
 * the rename still loads (its old `count` is dropped as an unknown key; at most one turn's tally).
 */
@Serializable
@SerialName("com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardFromLibraryThisTurnComponent")
data class CardsPutIntoGraveyardByOriginThisTurnComponent(val counts: Map<Zone, Int> = emptyMap()) : Component {
    fun count(zone: Zone): Int = counts[zone] ?: 0

    fun plus(zone: Zone): CardsPutIntoGraveyardByOriginThisTurnComponent =
        copy(counts = counts + (zone to count(zone) + 1))
}

/**
 * The cards put into this player's graveyard from any other zone this turn, in arrival order (a
 * card that arrives twice is listed twice). Cleared at end of turn by CleanupPhaseManager.
 *
 * Recorded by the same `moveToZone` hook as [CreatureCardsPutIntoGraveyardThisTurnComponent], keyed
 * on the owner, tokens excluded (a token isn't a card, CR 111.6). Turn history: a card that later
 * leaves the graveyard stays listed. Backs the `firstTimeEachTurn` axis of the batched "one or more
 * [filter] cards are put into your graveyard from anywhere" trigger (Crawling Sensation) — the
 * detector asks whether any card listed *before* the current batch already matched. Its size is
 * `TurnTracker.CARDS_PUT_INTO_GRAVEYARD` ("cards put into their graveyard from anywhere this turn",
 * Fraying Sanity).
 */
@Serializable
data class CardsPutIntoGraveyardThisTurnComponent(val cardIds: List<EntityId> = emptyList()) : Component

/**
 * Marks that this player has flipped one or more coins already this turn. Presence alone is the
 * signal — it is set the first time the player flips (regardless of who controls any coin-flip
 * replacement) so that a "the first time you flip one or more coins each turn" effect
 * ([com.wingedsheep.sdk.scripting.WinCoinFlips] with `firstFlipEachTurn = true`) can tell whether
 * the current flip is that first flip. Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data object FlippedCoinsThisTurnComponent : Component

/**
 * One permanent that entered the battlefield under a player's control this turn. [cardTypes] and
 * [subtypes] are snapshotted from the **projected** state at the instant of entry, so a permanent
 * that was an artifact (or a Zombie) when it entered still counts even after it leaves the
 * battlefield, loses the type, or changes controllers (CR 603.10 last-known style — the entry
 * event is what matters, not current state). [entityId] lets a triggered ability exclude the
 * permanent that caused it to trigger ("each *other* Zombie", and simultaneous entries per the
 * 2024-04-12 ruling).
 */
@Serializable
data class EnteredPermanentRecord(
    val entityId: EntityId,
    val cardTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    val subtypes: Set<String> = emptySet(),
    /** Whether the entering permanent was a token. */
    val isToken: Boolean = false,
    /**
     * Whether this entry is a copy of a permanent spell resolving (CR 707.10f, 608.3f): it becomes a token
     * as it enters, but that token was never *created* (Thalisse, Reverent Medium ruling), so it
     * doesn't count toward "tokens you created this turn".
     */
    val isSpellCopy: Boolean = false,
    /**
     * The entering object's `BattlefieldEntryTimestampComponent.timestamp`, so a reader can tell
     * whether the permanent now on the battlefield under [entityId] is the object that made this
     * entry or a later one (CR 400.7). Null on records from saved games that predate it.
     */
    val entryTimestamp: Long? = null,
    /**
     * The entering permanent's characteristics as it entered (projected types, colours, P/T, mana
     * value, name, token status), so a filter can ask about the object long after it has left or
     * changed — "an opponent had a green creature enter the battlefield under their control this
     * turn" (Permafrost Trap) is matched against this. Null on records from saved games that
     * predate it; [asSnapshot] rebuilds the type-and-token part from the other fields then.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val snapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null
) {
    val isLand: Boolean get() = com.wingedsheep.sdk.core.CardType.LAND in cardTypes

    /** The entry as an [com.wingedsheep.engine.state.components.stack.EntitySnapshot] a filter can match. */
    fun asSnapshot(): com.wingedsheep.engine.state.components.stack.EntitySnapshot =
        snapshot ?: com.wingedsheep.engine.state.components.stack.EntitySnapshot(
            entityId = entityId,
            subtypes = subtypes,
            typeLine = com.wingedsheep.sdk.core.TypeLine(
                cardTypes = cardTypes,
                subtypes = subtypes.map { com.wingedsheep.sdk.core.Subtype(it) }.toSet()
            ),
            wasToken = isToken,
            battlefieldEntryTimestamp = entryTimestamp,
        )
}

/**
 * The single per-player log of every permanent that entered the battlefield under this player's
 * control during the current turn, one [EnteredPermanentRecord] per entry. Populated by
 * `PermanentEntryTracker.record` (exactly once per ETB) and cleared at end of turn by
 * [CleanupPhaseManager].
 *
 * One entry per *entry event*, not per permanent: a permanent that leaves and re-enters is a new
 * object (CR 400.7) and is logged twice.
 *
 * Every "an X entered the battlefield under your control this turn" reader derives from this log
 * rather than keeping its own counter:
 *  - [countNonland] → `TurnTracker.NONLAND_PERMANENTS_ENTERED`, the Celebration ability word's
 *    "two or more nonland permanents entered the battlefield under your control this turn" (WOE).
 *  - [countOfType] → `TurnTracker.LANDS_ENTERED_UNDER_CONTROL` ("for each land that entered the
 *    battlefield under your control this turn", Bioengineered Future) and the
 *    `PermanentTypeEnteredBattlefieldThisTurn` condition (Mechan Shieldmate's "as long as an
 *    artifact entered the battlefield under your control this turn").
 *  - [entries] matched by filter → `DynamicAmount.PermanentsEnteredUnderControlThisTurn` ("if three
 *    or more artifacts entered the battlefield under your control this turn", Malcator, Purity
 *    Overseer; "if an opponent had a green creature enter …", Permafrost Trap).
 *  - [countTokens] → `TurnTracker.TOKENS_CREATED` ("activate only if you created a token this
 *    turn", Idol of Oblivion; "the number of tokens you created this turn", Thalisse, Reverent
 *    Medium) — a created token's entry is its creation (CR 111.2); a resolved permanent-spell copy
 *    is a token that was never created and is left out.
 *  - [entries] directly → `DynamicAmount.SubtypeEnteredUnderControlThisTurn` ("each other Zombie
 *    that entered the battlefield under your control this turn", Geralf, the Fleshwright).
 *  - [includes] → `StatePredicate.EnteredThisTurn(underYourControl = true)` ("each creature that entered the
 *    battlefield under your control this turn", Shaile, Dean of Radiance).
 */
@Serializable
data class PermanentsEnteredUnderControlThisTurnComponent(
    val entries: List<EnteredPermanentRecord> = emptyList()
) : Component {
    /** Number of logged entries that were **not** lands at the moment they entered. */
    fun countNonland(): Int = entries.count { !it.isLand }

    /** Number of logged entries that had [cardType] at the moment they entered. */
    fun countOfType(cardType: com.wingedsheep.sdk.core.CardType): Int =
        entries.count { cardType in it.cardTypes }

    /**
     * Number of logged entries that were created tokens — the tokens this player created this turn.
     * Resolved permanent-spell copies are tokens but weren't created, so they don't count.
     */
    fun countTokens(): Int = entries.count { it.isToken && !it.isSpellCopy }

    /** Whether the object that entered as [entityId] at [entryTimestamp] is among this turn's entries. */
    fun includes(entityId: EntityId, entryTimestamp: Long): Boolean =
        entries.any { it.entityId == entityId && it.entryTimestamp == entryTimestamp }
}

/**
 * The previous turn's [PermanentsEnteredUnderControlThisTurnComponent] entries, rolled over by
 * [com.wingedsheep.engine.core.CleanupPhaseManager] as it clears the this-turn log. "Last turn" is
 * the immediately preceding turn, whoever's it was (Ephara, God of the Polis's upkeep trigger also
 * fires on opponents' upkeeps). [turnNumber] is the turn the entries belong to: a reader only
 * trusts the record while `state.turnNumber == turnNumber + 1`, so a turn whose log was empty —
 * nothing is rolled over then — never leaves an older turn's record looking current. A repeated
 * cleanup step (CR 514.3a) appends to the same turn's record rather than wiping it.
 * Backs `DynamicAmount.CardTypeEnteredUnderControlLastTurn`.
 */
@Serializable
data class PermanentsEnteredUnderControlLastTurnComponent(
    val turnNumber: Int,
    val entries: List<EnteredPermanentRecord> = emptyList()
) : Component

/**
 * How many nontoken permanents this player **put** onto the battlefield during the current turn —
 * the actor, not the controller the permanent entered under (Arboria's second ruling). Counted by
 * `PermanentEntryTracker.record`, which knows who put each permanent there: the caster of a
 * resolving permanent spell, the player playing a land, or the controller of the spell or ability
 * whose effect moved it. Rolled into [LastTurnActivityComponent] for the outgoing active player and
 * reset for everyone by `TurnManager.startTurn` — at the turn boundary rather than in cleanup,
 * because a turn can run a second cleanup step after something happened in the first.
 */
@Serializable
data class NontokenPermanentsPutOntoBattlefieldThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * What this player did during **their own** most recent turn, snapshotted by
 * `TurnManager.startTurn` when that turn ends and kept until their next turn ends — a player's
 * record survives every other player's turn in between. Absent until the player has finished a
 * turn. Backs `TurnTracker.SPELLS_CAST_DURING_THEIR_LAST_TURN` and
 * `NONTOKEN_PERMANENTS_PUT_DURING_THEIR_LAST_TURN` (Arboria). [endedOnTurn] is that turn's
 * `GameState.turnNumber` — "since your last turn ended" (`StatePredicate.EnteredSinceYourLastTurnEnded`).
 */
@Serializable
data class LastTurnActivityComponent(
    val spellsCast: Int = 0,
    val nontokenPermanentsPutOntoBattlefield: Int = 0,
    val endedOnTurn: Int = 0
) : Component

/**
 * The kinds of counter this player has put on a creature this turn. Cleared at end of turn by
 * CleanupPhaseManager.
 *
 * Presence alone answers the kind-agnostic wording, "if you put a counter on a creature this turn"
 * (Lasting Tarfire) — read through `TurnTracker.COUNTERS_PUT_ON_CREATURE`. [kinds] narrows it to
 * one spelling, "as long as you've put one or more +1/+1 counters on a creature this turn"
 * (Sigardian Paladin), read through `PutCounterKindOnCreatureThisTurn`.
 *
 * The kind has to be recorded here rather than derived later: this is turn *history*, and by the
 * time the condition is read the counters may be gone, the creature may have left the battlefield,
 * or it may have stopped being a creature — none of which unsets the fact (Sigardian Paladin's
 * first ruling). A component that only remembered "some counter" could never answer the narrower
 * question, and one that remembered a single kind would lose the second placement of the turn.
 */
@Serializable
data class PutCounterOnCreatureThisTurnComponent(
    val kinds: Set<CounterType> = emptySet()
) : Component {
    /** This turn's record plus one more placement of [kind]. */
    fun with(kind: CounterType): PutCounterOnCreatureThisTurnComponent =
        if (kind in kinds) this else copy(kinds = kinds + kind)
}

/**
 * The kinds of counter this player can't get for the rest of the turn, because a
 * `CapCounterPlacementThisTurn` replacement already applied to them ("instead you get one poison
 * counter and you can't get additional poison counters this turn" — Melira, the Living Cure).
 * Cleared at end of turn by CleanupPhaseManager.
 *
 * The lock is the replacement's result, so it outlives the replacement's source: it's recorded on
 * the player as the capped placement happens, never re-derived from the board.
 */
@Serializable
data class CountersLockedThisTurnComponent(
    val kinds: Set<CounterType> = emptySet()
) : Component {
    fun with(kind: CounterType): CountersLockedThisTurnComponent =
        if (kind in kinds) this else copy(kinds = kinds + kind)
}

/**
 * The kinds of counter put this turn on permanents this player controlled at the moment each
 * counter was placed — whoever put them there. Cleared at end of turn by CleanupPhaseManager.
 *
 * The recipient-controller sibling of [PutCounterOnCreatureThisTurnComponent], which is keyed on the
 * *placing* player and only sees creatures. This one answers "if a +1/+1 counter was put on a
 * permanent under your control this turn" (Fairgrounds Trumpeter), read through
 * `CounterPutOnPermanentYouControlledThisTurn`. Its ruling fixes both axes: the permanent had to be
 * yours *as the counter was placed*, and it doesn't matter whether you still control it or whether
 * it still has the counter — so the fact is recorded at placement time, never derived from the board.
 */
@Serializable
data class CountersPutOnYourPermanentsThisTurnComponent(
    val kinds: Set<CounterType> = emptySet()
) : Component {
    /** This turn's record plus one more placement of [kind]. */
    fun with(kind: CounterType): CountersPutOnYourPermanentsThisTurnComponent =
        if (kind in kinds) this else copy(kinds = kinds + kind)
}

/**
 * The kinds of counter removed this turn from permanents this player controlled at the moment each
 * counter left — whoever removed them, however. Cleared at end of turn by CleanupPhaseManager.
 *
 * The removal-side mirror of [CountersPutOnYourPermanentsThisTurnComponent], read through
 * `CounterRemovedFromPermanentYouControlledThisTurn` (Churning Reservoir). Recorded by
 * `CounterHistory.recordRemovals` at the settle boundary, from every `CountersRemovedEvent`, so no
 * removal path has to remember to call it.
 */
@Serializable
data class CountersRemovedFromYourPermanentsThisTurnComponent(
    val kinds: Set<CounterType> = emptySet()
) : Component {
    fun with(kind: CounterType): CountersRemovedFromYourPermanentsThisTurnComponent =
        if (kind in kinds) this else copy(kinds = kinds + kind)
}

/**
 * How many +1/+1 counters this player has put on creatures they controlled this turn. Cleared at end
 * of turn by CleanupPhaseManager. Recorded by `CounterHistory.recordPlacements` at the settle boundary
 * from every `CountersAddedEvent` whose placer controls the creature, so no placement path has to
 * remember to call it — entering-with counters (CR 122.6a), moved counters (CR 122.5) and
 * proliferate all arrive the same way. Backs
 * [com.wingedsheep.sdk.scripting.values.TurnTracker.PLUS_ONE_COUNTERS_PUT_ON_YOUR_CREATURES]
 * (Iridescent Hornbeetle).
 */
@Serializable
data class PlusOneCountersPutOnYourCreaturesThisTurnComponent(
    val count: Int = 0
) : Component

/**
 * How many counters of each kind were removed from this player themself this turn — energy paid
 * as a cost or lost to an effect, poison removed, and so on. Cleared at end of turn by
 * CleanupPhaseManager. Recorded by `CounterHistory.recordRemovals` at the settle boundary from every
 * `CountersRemovedEvent` whose entity is the player, so neither the cost payer nor any effect has
 * to remember to call it. Backs
 * [com.wingedsheep.sdk.scripting.values.TurnTracker.ENERGY_PAID_OR_LOST] (Izzet Generatorium).
 */
@Serializable
data class PlayerCountersRemovedThisTurnComponent(
    val amounts: Map<CounterType, Int> = emptyMap()
) : Component {
    fun with(kind: CounterType, amount: Int): PlayerCountersRemovedThisTurnComponent =
        copy(amounts = amounts + (kind to (amounts[kind] ?: 0) + amount))

    fun count(kind: CounterType): Int = amounts[kind] ?: 0
}

/**
 * The kinds of counter that were on permanents this player controlled as they were put into a
 * graveyard from the battlefield this turn, read off each one's last-known counters. Cleared at end
 * of turn by CleanupPhaseManager.
 *
 * Credited to the last-known controller like `ArtifactsDiedThisTurnComponent`; the game-wide
 * `PermanentWithCounterPutIntoGraveyardThisTurn` (Churning Reservoir) reads every player's record.
 */
@Serializable
data class PermanentsWithCountersPutIntoGraveyardThisTurnComponent(
    val kinds: Set<CounterType> = emptySet()
) : Component {
    fun with(added: Collection<CounterType>): PermanentsWithCountersPutIntoGraveyardThisTurnComponent =
        if (kinds.containsAll(added)) this else copy(kinds = kinds + added)
}

/**
 * The card types of permanents put into this player's graveyard from the battlefield this turn,
 * read off each one's last-known type line. Keyed on the owner — "your graveyard" is the owner's —
 * and tokens count (they reach the graveyard before ceasing to exist). Cleared at end of turn by
 * CleanupPhaseManager. Backs `PermanentPutIntoZoneFromBattlefieldThisTurn(GRAVEYARD)` (Kami of
 * Transience).
 */
@Serializable
data class CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent(
    val types: Set<CardType> = emptySet()
) : Component {
    fun with(added: Collection<CardType>): CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent =
        if (types.containsAll(added)) this else copy(types = types + added)
}

/**
 * The card types of permanents this player controlled that were put into a graveyard from the
 * battlefield this turn, whoever owned them ("if a land you controlled was put into a graveyard from
 * the battlefield this turn", The Lady of Otaria). The controller-keyed sibling of
 * [CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent].
 */
@Serializable
data class ControlledCardTypesPutIntoGraveyardThisTurnComponent(
    val types: Set<CardType> = emptySet()
) : Component {
    fun with(added: Collection<CardType>): ControlledCardTypesPutIntoGraveyardThisTurnComponent =
        if (types.containsAll(added)) this else copy(types = types + added)
}

/**
 * The card types of permanents returned to this player's hand from the battlefield this turn, read
 * off each one's last-known type line — the hand-destination sibling of
 * [CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent], keyed on the owner the same way
 * ("your hand" is the owner's), and tokens count (they reach the hand before ceasing to exist).
 * Cleared at end of turn by CleanupPhaseManager. Backs
 * `PermanentPutIntoZoneFromBattlefieldThisTurn(HAND)` (Miles O'Brien, Transporter Ops).
 */
@Serializable
data class CardTypesReturnedToHandFromBattlefieldThisTurnComponent(
    val types: Set<CardType> = emptySet()
) : Component {
    fun with(added: Collection<CardType>): CardTypesReturnedToHandFromBattlefieldThisTurnComponent =
        if (types.containsAll(added)) this else copy(types = types + added)
}

/**
 * Marks a player as having been dealt combat damage this turn.
 * Cleared at end of turn by CleanupPhaseManager.
 * Used for YouWereDealtCombatDamageThisTurn condition.
 */
@Serializable
data object WasDealtCombatDamageThisTurnComponent : Component

/**
 * Accumulates the total *combat* damage dealt to a player this turn. Distinct from
 * [DamageReceivedThisTurnComponent] (which counts all damage, combat and non-combat) and from the
 * boolean [WasDealtCombatDamageThisTurnComponent] marker — this carries the running amount so a
 * threshold ("6 or more combat damage") can be tested. Only actually-dealt damage is accumulated
 * (prevented/redirected-to-zero damage never reaches the two combat-damage-to-a-player sites in
 * [com.wingedsheep.engine.mechanics.combat.CombatDamageManager] where it is incremented, mirroring
 * the boolean marker exactly). Cleared at end of turn by CleanupPhaseManager.
 *
 * Backs the "a player was dealt N or more combat damage this turn" condition (Sidequest: Play
 * Blitzball), read via
 * [com.wingedsheep.sdk.dsl.Conditions.aPlayerWasDealtCombatDamageThisTurnAtLeast].
 */
@Serializable
data class CombatDamageReceivedThisTurnComponent(
    val amount: Int = 0
) : Component

/** Names captured at combat damage time, independent of the source object's later identity. */
@Serializable
data class CombatDamageCreatureNamesComponent(val names: Set<String>) : Component

/**
 * Every source that dealt damage to this player this turn, each frozen as it stood when it dealt the
 * damage ([com.wingedsheep.engine.state.components.battlefield.DamageSourceLki]: controller,
 * creature-ness, card types, legendary-ness, subtypes, name) — combat hits in [combatSources], noncombat
 * hits in [noncombatSources]. Amounts aren't kept — only which sources connected. Recorded at the
 * one place all damage to a player funnels through
 * ([com.wingedsheep.engine.handlers.effects.DamageUtils.trackDamageReceivedByPlayer]), so only
 * damage actually dealt is recorded; cleared at end of turn by CleanupPhaseManager.
 *
 * Backs `DynamicAmount.DamageSourcesThisTurn` — "target nonland permanent controlled by a player who
 * was dealt combat damage by three or more Pirates this turn" (Admiral Beckett Brass), "an opponent
 * was dealt combat damage by a legendary creature this turn" (Blitzball), "if you've been dealt
 * damage by two or more creatures this turn" (Inferno Trap). Its rulings (Beckett's) fix the shape:
 * the sources count as they were when they dealt the damage, whether or not they are still on the
 * battlefield or still Pirates, and a source that dealt damage twice (double strike, or combat and
 * then noncombat) counts once — [countMatching] counts distinct source objects.
 */
@Serializable
data class DamageReceivedSourcesThisTurnComponent(
    val combatSources: Set<com.wingedsheep.engine.state.components.battlefield.DamageSourceLki> = emptySet(),
    val noncombatSources: Set<com.wingedsheep.engine.state.components.battlefield.DamageSourceLki> = emptySet(),
) : Component {
    /** Keep each noncombat source once in order of its latest hit, for "the last ... that dealt damage". */
    fun adding(
        source: com.wingedsheep.engine.state.components.battlefield.DamageSourceLki,
        isCombatDamage: Boolean,
    ): DamageReceivedSourcesThisTurnComponent {
        val key = source.copy(amount = 0)
        return when {
            isCombatDamage -> if (key in combatSources) this else copy(combatSources = combatSources + key)
            else -> copy(noncombatSources = (noncombatSources - key) + key)
        }
    }

    /**
     * How many distinct source objects matched [filter] when they dealt this player damage — combat
     * damage only when [combatOnly] — "you" being [youId]. A source recorded twice with different
     * snapshots (it changed between first-strike and regular damage) is one source, matching if
     * either snapshot does.
     */
    fun countMatching(filter: GameObjectFilter, youId: EntityId, combatOnly: Boolean, state: com.wingedsheep.engine.state.GameState): Int =
        (if (combatOnly) combatSources else combatSources + noncombatSources)
            .filter { it.matches(filter, youId, state) }.distinctBy { it.sourceId ?: it }.size
}


/**
 * Turns this player will skip ("skip your next turn"). Each waits for a turn of theirs that would
 * begin, ordinary or extra. Applying it again adds up.
 *
 * @property turns How many (positive while this component is present).
 */
@Serializable
data class SkipNextTurnComponent(val turns: Int = 1) : Component

/**
 * Marks that an "end the turn" effect (CR 724.1) has resolved this turn and the end-the-turn
 * sequence still needs to run. Placed on the active player when [EndTurnOrPhaseEffect] resolves; the
 * executor cannot end the turn itself (it has no access to the turn machinery and the rest of the
 * stack has not finished resolving), so it records the request and the settle boundary
 * ([com.wingedsheep.engine.core.Settler]) carries out the sequence via
 * [TurnManager.performEndTheTurn] once the current resolution completes, whether or not it paused.
 *
 * @property sourceId The spell/ability that caused the turn to end. CR 724.1b exiles it along with
 *   the rest of the stack, so it is moved to exile rather than left in the graveyard. Null when the
 *   source is unknown (defensive — the sequence still runs).
 */
@Serializable
data class EndTheTurnRequestedComponent(
    val sourceId: EntityId? = null,
    val scope: com.wingedsheep.sdk.scripting.effects.EndingScope = com.wingedsheep.sdk.scripting.effects.EndingScope.TURN,
) : Component

/**
 * "You choose which creatures attack this turn. You choose which creatures block this turn and how
 * those creatures block." (Master Warcraft), or a narrower "you choose how creatures your opponents
 * control block" (Brutal Hordechief). Placed on the player who takes the declarations over; one
 * [CombatDeclarationGrant] per resolved effect, since one player can hold several (a Master
 * Warcraft and a Hordechief activation in one turn).
 *
 * Moves only the *declaration*: the declared attackers and blockers still belong to — and must be
 * legal for — the players who control them (the engine validates the declaration exactly as it
 * would theirs), and every other decision, priority and hidden zone stays with its owner. Read
 * through [com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl]; grants expire on
 * their own once the turn number moves on.
 */
@Serializable
data class CombatDeclarationControlComponent(
    val grants: List<CombatDeclarationGrant>
) : Component

/**
 * One resolved take-over of combat declarations during turn [turnNumber]: the [declarations] owed
 * by any of [declaringPlayers] (frozen at resolution).
 */
@Serializable
data class CombatDeclarationGrant(
    val turnNumber: Int,
    /** When the effect was created; the latest grant covering a declaration wins. */
    val timestamp: Long,
    val declarations: Set<CombatDeclaration>,
    val declaringPlayers: Set<EntityId>,
    /**
     * "This combat" rather than "this turn": the grant is dropped when the combat phase ends
     * ([com.wingedsheep.engine.mechanics.combat.CombatManager.endCombat]), so a later combat phase
     * this turn is declared as usual.
     */
    val endsWithCombat: Boolean = false
)

/**
 * Tracks a Mindslaver-style "you control target opponent" effect, scoped to either the
 * affected player's next whole turn or just their next combat phase (see [scope]).
 *
 * Lifecycle (both scopes share [SCHEDULED] → [ACTIVE] → removed):
 *  - Created with [HijackState.SCHEDULED] when [HijackNextTurnEffect] resolves.
 *  - [HijackScope.NextTurn]: transitions to [HijackState.ACTIVE] at the start of the
 *    affected player's next turn (after any [SkipNextTurnComponent] skipping resolves) in
 *    [TurnManager.startTurn], and is removed at end-of-turn cleanup of the controlled turn.
 *  - [HijackScope.NextCombatPhase]: transitions to [HijackState.ACTIVE] when the affected
 *    player (as active player) enters their beginning-of-combat step, and is removed when
 *    they leave the end-of-combat step (that one combat phase ends) — both in [TurnManager].
 *
 * A scheduled hijack of either scope waits through skipped turns/combat phases and engages
 * on the next one the affected player actually takes.
 *
 * Per the Scryfall rulings on The Dominion Bracelet: multiple hijacks affecting the same
 * player overwrite each other (latest wins). The affected player is still the rules
 * controller of their own permanents/spells; only input authority moves to [controllerId]
 * for the duration of the [ACTIVE] window.
 *
 * @property controllerId The player making decisions during the controlled window
 * @property state Whether this hijack is queued for a future window or actively in effect
 * @property scope Whether control covers the next whole turn or only the next combat phase
 */
@Serializable
data class PlayerTurnHijackedComponent(
    val controllerId: EntityId,
    val state: HijackState = HijackState.SCHEDULED,
    val scope: HijackScope = HijackScope.NextTurn
) : Component {
    @Serializable
    enum class HijackState { SCHEDULED, ACTIVE }
}

/**
 * Marks a player whose *input authority* is permanently delegated to [controllerId] for
 * the entire game — the session-level "hotseat" / play-against-yourself setting.
 *
 * This is the non-turn-scoped generalization of [PlayerTurnHijackedComponent]: where a
 * hijack moves input authority for a single controlled turn, this moves it for the whole
 * game with no lifecycle. In a hotseat scenario the single human connection is set as the
 * [controllerId] for *both* seats, so one client answers every decision and may submit
 * actions for either player.
 *
 * As with hijack, this moves input authority ONLY — resource ownership (mana, cards, life,
 * spell/permanent controllership) stays with the affected player, which is exactly what
 * keeps the engine's seat/ownership checks correct. It is consulted solely at the
 * input-routing seam via [com.wingedsheep.engine.state.GameState.actorFor]: legal-action
 * enumeration, decision delivery/validation, per-action seat authorization, and hand
 * visibility.
 *
 * It is written only by the server's hotseat-scenario creation path and is never settable
 * by a client message, so it cannot widen authority or visibility in a normal game.
 *
 * @property controllerId The connection/player that holds input authority for this seat.
 */
@Serializable
data class HotseatControlComponent(
    val controllerId: EntityId
) : Component

/**
 * Component indicating that a player will lose the game at the beginning of
 * a future end step. Applied by effects like Last Chance.
 *
 * @param turnsUntilLoss Number of end steps to skip before triggering.
 *   - 1 means lose at the end of the NEXT turn (not the current one)
 *   - 0 means lose at the end of the CURRENT turn
 * @param message Optional custom message to display when the player loses
 *
 * This component is consumed (removed) when it triggers and the player loses.
 */
@Serializable
data class LoseAtEndStepComponent(
    val turnsUntilLoss: Int = 1,
    val message: String? = null
) : Component

/**
 * Component granting a flat damage bonus to sources a player controls.
 * Applied by effects like The Flame of Keld Chapter III: "If a red source you control
 * would deal damage to a permanent or player this turn, it deals that much damage plus 2 instead."
 *
 * @param bonusAmount The flat bonus to add to damage
 * @param sourceFilter Which sources get the bonus (e.g., GameObjectFilter.Any.withColor(Color.RED) for red sources)
 * @param removeOn When this component should be removed
 */
@Serializable
data class DamageBonusComponent(
    val bonusAmount: Int,
    val sourceFilter: GameObjectFilter = GameObjectFilter.Any,
    val removeOn: PlayerEffectRemoval = PlayerEffectRemoval.EndOfTurn
) : Component

/**
 * Component granting additional keywords to spells a player casts.
 * Applied by emblems like Ral's "Instant and sorcery spells you cast have storm."
 *
 * @param grants List of keyword grants, each specifying which keyword is granted
 *   and which spell types it applies to
 */
@Serializable
data class GrantedSpellKeywordsComponent(
    val grants: List<SpellKeywordGrant>
) : Component

/**
 * A single keyword grant for spells matching a filter.
 *
 * @param keyword The keyword to grant (e.g., STORM)
 * @param spellFilter Which spells get the keyword (e.g., GameObjectFilter.InstantOrSorcery)
 */
@Serializable
data class SpellKeywordGrant(
    val keyword: Keyword,
    val spellFilter: GameObjectFilter
)

/**
 * How many times this player searched their own library this turn (CR 701.23), counted once per
 * search whether or not a card was found. Recorded by `EmitLibrarySearchedEventExecutor` beside the
 * `LibrarySearchedEvent` it emits; a search of another player's library or a forbidden search
 * records nothing. Cleared at end of turn by CleanupPhaseManager. Backs
 * [com.wingedsheep.sdk.scripting.values.TurnTracker.LIBRARY_SEARCHES] (Archive Trap).
 */
@Serializable
data class LibrariesSearchedThisTurnComponent(
    val count: Int = 0
) : Component
