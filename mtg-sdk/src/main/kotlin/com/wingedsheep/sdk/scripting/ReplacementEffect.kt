package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.text.replaceWords
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sealed interface for replacement effects.
 *
 * Replacement effects intercept game events BEFORE they happen and
 * modify or replace them entirely. Unlike triggered abilities, replacement
 * effects do not use the stack.
 *
 * The system is compositional - replacement effects are specified by combining
 * a EventPattern filter with a modification/replacement behavior.
 *
 * Examples:
 * ```kotlin
 * // Doubling Season (tokens) — factor defaults to 2; Ojer Taq passes factor = 3
 * MultiplyTokenCreation(
 *     appliesTo = EventPattern.TokenCreationEvent(controller = Player.You)
 * )
 *
 * // Hardened Scales
 * ModifyCounterPlacement(
 *     modifier = 1,
 *     appliesTo = EventPattern.CounterPlacementEvent(
 *         counterType = CounterType.PLUS_ONE_PLUS_ONE,
 *         recipient = Recipient.CreatureYouControl
 *     )
 * )
 *
 * // Rest in Peace
 * RedirectZoneChange(
 *     newDestination = Zone.Exile,
 *     appliesTo = EventPattern.ZoneChangeEvent(to = Zone.Graveyard)
 * )
 *
 * // Prevention shield (combat damage from red sources)
 * PreventDamage(
 *     appliesTo = EventPattern.DamageEvent(
 *         recipient = Recipient.You,
 *         source = GameObjectFilter.Any.withColor(Color.RED),
 *         damageType = DamageType.Combat
 *     )
 * )
 * ```
 */
/**
 * Extra qualifier on *why* a card is changing zones, for replacement effects (`RedirectZoneChange
 * .requiredCause`) and discard triggers (`EventPattern.DiscardEvent.cause`) that only apply to a
 * particular cause rather than to every move into the destination.
 *
 * The zone-change event itself carries the from/to zones; the cause is the piece the zones can't
 * express — "hand → graveyard" is the same move whether you discarded to hand size, paid a cost, or
 * an opponent's Mind Rot made you do it, but only the last one turns on Wilt-Leaf Liege.
 */
@Serializable
enum class ZoneChangeCause {
    /** No extra requirement — it applies however the card got there. */
    Any,

    /**
     * The move is a discard caused by a spell or ability an **opponent** of the discarding player
     * controls (Wilt-Leaf Liege, Loxodon Smiter). Excludes discarding to hand size in the cleanup
     * step (a turn-based action, not a spell or ability) and discarding to pay a cost of your own
     * spell or ability. Includes a discard you choose to pay an opponent's "unless" demand — ward's
     * discard, Perplex's "unless its controller discards their hand" (Nephalia Academy's ruling).
     */
    DiscardedByOpponentEffect,

    /**
     * The move is anything **but** the card being cycled — "and it wasn't cycled" (Abandoned
     * Sarcophagus). A card is cycled when it is discarded to pay a cycling cost (CR 702.29c);
     * typecycling costs are cycling costs (CR 702.29f). Every other route — a discard to an effect,
     * to hand size or to another cost, milling, dying, resolving or being countered — satisfies it.
     */
    NotCycled,
}

@Serializable
sealed interface ReplacementEffect : TextReplaceable<ReplacementEffect> {
    /** Human-readable description of the replacement effect */
    val description: String

    /** What type of event this replacement intercepts (compositional) */
    val appliesTo: EventPattern

    /**
     * Whether this replacement effect is optional (player may decline).
     * Default false — most replacement effects are mandatory.
     * Override to true for effects like "you may draw a card instead" prompts.
     */
    val optional: Boolean get() = false

    /**
     * Priority group per CR 616.1a-f. Each sealed subtype declares its own
     * override; the [ReplacementEffectProcessor] reads this directly rather
     * than re-classifying via pattern matching.
     *
     * Default is [ReplacementPriorityGroup.ANY] (CR 616.1e).
     */
    val priorityGroup: ReplacementPriorityGroup get() = ReplacementPriorityGroup.ANY

    /**
     * The zones from which this replacement effect functions (CR 113.6).
     *
     * Default `{BATTLEFIELD}` — a permanent's abilities function only while it is on the
     * battlefield, which is every replacement effect the corpus prints except the ones that say
     * otherwise in so many words. A card whose printed line scopes itself to another zone declares
     * that zone instead: Dearly Departed's "As long as this creature is in your graveyard, each
     * Human creature you control enters with an additional +1/+1 counter on it" is
     * `activeZones = setOf(Zone.GRAVEYARD)`.
     *
     * This is the replacement-effect twin of [TriggeredAbility.activeZones], and it is read the
     * same way: the *scanner* filters by it. [com.wingedsheep.engine.handlers.effects.EntersWithReplacements]
     * sweeps the battlefield for `BATTLEFIELD` sources and every graveyard for `GRAVEYARD` ones, so
     * declaring `{GRAVEYARD}` both switches the effect **on** in the graveyard and switches it
     * **off** on the battlefield — a Dearly Departed you cast does nothing until it dies, which is
     * what the card says.
     *
     * Only the "as long as this card is in <zone>" *static* zone is expressed here. It is not a
     * duration and not a condition: the effect is live for exactly as long as the card sits in one
     * of these zones.
     */
    val activeZones: Set<Zone> get() = setOf(Zone.BATTLEFIELD)

    /**
     * Additional [Condition]s gating when this replacement applies.
     *
     * Evaluated with the **player the event affects** as `EffectContext.controllerId`, not the
     * source permanent's controller; ALL must hold. So a `Player.You` condition inside a
     * restriction reads as "the drawing/gaining/losing player". The two coincide for a
     * `Player.You` [appliesTo], which is the common case; for a `Player.EachOpponent` one they
     * do not, and a card that needs "you" to mean the source's controller has to say so with a
     * source-relative condition instead. [ReplaceLifeGainWith] and [OptionalSkipTurnWith] use the
     * source controller as `You` and expose the affected player as `TriggeringPlayer`.
     *
     * Default empty list — most replacement effects have no extra gates.
     *
     * Types that carry a `restrictions` field (e.g. [ModifyDrawAmount],
     * [PreventDamage], [DoubleDamage], [ModifyLifeGain], [ModifyLifeLoss],
     * [ModifyKeywordActionAmount], [LifeLossFloor]) override this automatically.
     */
    val restrictions: List<Condition> get() = emptyList()
}

private fun ReplacementEffect.restrictionText(): String =
    restrictions.joinToString(" and ") { it.description.removePrefix("if ") }

private fun ReplacementEffect.restrictedLead(subject: String = "if "): String {
    val clause = restrictionText()
    return (if (clause.isEmpty()) subject else "$clause, $subject").replaceFirstChar { it.uppercase() }
}

// Text changes preserve the event kind. Keep its concrete type for effects that narrow appliesTo.
private inline fun <reified P : EventPattern> ReplacementEffect.rewriteMatch(
    pattern: P,
    replacer: TextReplacer,
    payloadChanged: Boolean = false,
    rebuild: (P, List<Condition>) -> ReplacementEffect
): ReplacementEffect {
    val event = pattern.applyTextReplacement(replacer) as P
    val conditions = restrictions.applyTextReplacement(replacer)
    return if (payloadChanged || event !== pattern || conditions !== restrictions) rebuild(event, conditions) else this
}

// =============================================================================
// Token Replacement Effects
// =============================================================================

/**
 * "If one or more tokens would be created under your control, twice that many of those tokens are
 * created instead" (Doubling Season, Parallel Lives, Anointed Procession), or [factor] times as many.
 *
 * With a `tokenFilter` in [appliesTo] ("three times that many" *creature* tokens — Ojer Taq) only
 * the tokens it matches are multiplied, those another replacement makes instead included.
 */
@SerialName("MultiplyTokenCreation")
@Serializable
data class MultiplyTokenCreation(
    val factor: Int = 2,
    override val appliesTo: EventPattern = EventPattern.TokenCreationEvent()
) : ReplacementEffect {
    override val description: String
        get() {
            val times = when (factor) {
                2 -> "twice"
                3 -> "three times"
                else -> "$factor times"
            }
            return "If ${appliesTo.description}, create $times that many of those tokens instead"
        }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * Redirects who an object enters under: "if a <filter> object would enter under <wouldBeController>'s
 * control, it enters under your control instead" (Crafty Cutpurse, Gather Specimens). Two printed shapes:
 * - Crafty Cutpurse — `RedirectEntryController(EventPattern.ZoneChangeEvent(filter =
 *   GameObjectFilter.Token, to = Zone.BATTLEFIELD))`: "each token that would be created under an
 *   opponent's control is created under your control instead" (a token's creation is its entry,
 *   and its owner is the player it is created under);
 * - Gather Specimens — `RedirectEntryController(EventPattern.ZoneChangeEvent(filter =
 *   GameObjectFilter.Creature, to = Zone.BATTLEFIELD))`: "if a creature would enter the battlefield
 *   under an opponent's control this turn, it enters under your control instead".
 *
 * [appliesTo] must be a `ZoneChangeEvent` to the battlefield; its `filter` is matched against the
 * entering object's characteristics as it would enter (a token's would-be characteristics, a
 * resolving spell's, a face-down entrant as a 2/2 nameless creature). [wouldBeController] is read
 * relative to this replacement's controller, so the default `Player.EachOpponent` means "under an
 * opponent of yours".
 *
 * "Whose entry" is that separate field, not a controller predicate on the filter (the way Imposing
 * Sovereign spells "under an opponent's control"): the filter judges the entrant's characteristics,
 * which don't change as redirects chain, while the player it would enter under does — after one
 * redirect hands it on, the next redirect is judged against the *new* would-be controller. So `init`
 * rejects a filter carrying a controller predicate (it would be read against the original player, or
 * never match — `youControl()`), and every `ZoneChangeEvent` field the engine doesn't read for an
 * entry (`from`, `excludeTo`, the sacrifice / craft / emerge flags) rather than silently ignore it.
 *
 * The closest existing types: [EntersWithChoice] with `chosenOpponentControls` (Captive Audience —
 * read by the engine's `ChosenEntryController`) decides who a *specific card* enters under as one
 * of its own as-enters choices, made by its would-be controller; this is a *global* replacement
 * that watches every entry and hands it to its own controller. `GainControl` is a layer-2 control
 * change of a permanent already on the battlefield, so it would let "enters under an opponent's
 * control" triggers and the entry record see the original controller first — the rulings say the
 * object never entered under that player at all.
 *
 * The engine applies it before every other replacement that modifies how the object enters — token
 * doublers and substitutions, devour, "as enters" choices (Clone's copy choice, a chosen color) and
 * "creatures you control enter with" are all judged under the new controller. It changes only who
 * the object enters under: objects already on the battlefield are untouched, and delayed triggers
 * the putting effect sets up stay with that effect's controller. Each applies at most once, so two
 * opposing players' redirects cancel out. When several apply to a token being created, the would-be
 * controller picks one and the new would-be controller picks among the rest (the Crafty Cutpurse
 * ruling); for every other entry (a resolving spell, a card put onto or played to the battlefield)
 * the engine applies them in grant (timestamp) order instead of asking. That differs from the
 * printed rulings only with three or more players and redirects from two or more of them.
 *
 * Usually granted for the turn: `Effects.GrantReplacementEffect(RedirectEntryController(...),
 * EffectTarget.Self, Duration.EndOfTurn)`.
 */
@SerialName("RedirectEntryController")
@Serializable
data class RedirectEntryController(
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD),
    val wouldBeController: Player = Player.EachOpponent
) : ReplacementEffect {
    init {
        require((appliesTo as? EventPattern.ZoneChangeEvent)?.to == Zone.BATTLEFIELD) {
            "RedirectEntryController applies to entering the battlefield: appliesTo must be " +
                "EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD)"
        }
        require(wouldBeController != Player.You) {
            "RedirectEntryController can't apply to your own entries (Player.You): they already " +
                "enter under your control — use Player.EachOpponent or another player"
        }
        val event = appliesTo as EventPattern.ZoneChangeEvent
        require(!event.filter.hasControllerPredicate()) {
            "RedirectEntryController's filter judges the entrant's characteristics only — say whose " +
                "entry it is with wouldBeController, not a controller predicate on the filter"
        }
        require(
            event.from == null && event.excludeTo == null && !event.excludeSacrifice &&
                !event.requireCraftMaterial && !event.requireEmergeSacrifice
        ) {
            "RedirectEntryController watches every battlefield entry: from, excludeTo and the " +
                "sacrifice / craft / emerge flags of its ZoneChangeEvent aren't read"
        }
    }

    private fun GameObjectFilter.hasControllerPredicate(): Boolean =
        controllerPredicate != null || anyOf.any { it.hasControllerPredicate() }

    /** The objects this redirect watches — matched against each entrant as it would enter. */
    val filter: GameObjectFilter
        get() = (appliesTo as EventPattern.ZoneChangeEvent).filter

    override val description: String
        get() {
            val whose = when (wouldBeController) {
                Player.EachOpponent -> "an opponent's"
                Player.Any,
                Player.Each -> "any player's"
                else -> "${wouldBeController.description}'s"
            }
            return if (filter == GameObjectFilter.Token) {
                "Each token that would be created under $whose control is created under your control instead"
            } else {
                "If ${describeObjectForEvent(filter)} would enter the battlefield under $whose control, " +
                    "it enters under your control instead"
            }
        }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * When a player would create one or more tokens matching [appliesTo], also create
 * [additionalTokenCount] predefined token(s) of the type [additionalTokenType].
 *
 * Models "If you would create one or more artifact tokens, instead create those tokens
 * plus an additional Map token" (Worldwalker Helm), and "one or more Treasure tokens … plus an
 * additional Treasure token" (Jolene, the Plunder Queen; Xorn). The extra tokens are created once per qualifying creation event, regardless of how many
 * tokens the original effect made.
 *
 * The [appliesTo] event's `controller` / `tokenFilter` gate which creations qualify
 * (e.g. `TokenCreationEvent(controller = You, tokenFilter = GameObjectFilter.Artifact)`).
 * Per the Worldwalker Helm ruling, the added token inherits the original effect's
 * "tapped" rider when [inheritTapped] is set, but never the original tokens' abilities.
 *
 * [scale] says how many get added: [AdditionalTokenScale.PER_EVENT] adds
 * [additionalTokenCount] once for the whole batch (Worldwalker Helm, Quina's Frog);
 * [AdditionalTokenScale.PER_MATCHING_TOKEN] adds [additionalTokenCount] for *each* token of the
 * batch the `tokenFilter` matches — "those tokens plus that many 1/1 green Squirrel creature
 * tokens" (Chatterfang, Squirrel General). Several entries on one permanent are one ability:
 * they all judge the batch as it stood before that permanent applied, so Academy Manufactor's
 * "instead create one of each" is six entries (a Clue adds a Food and a Treasure, …) that don't
 * see each other's additions — while a *second* permanent judges the batch the first one grew
 * (two Manufactors make three of each, per the ruling).
 *
 * @property additionalTokenType The predefined token to additionally create (e.g. "Map").
 * @property additionalTokenCount How many of that token to add per qualifying event, or per
 *           matching token under [AdditionalTokenScale.PER_MATCHING_TOKEN].
 * @property scale Whether the count is added once per event or once per matching token.
 * @property inheritTapped When true, the added token enters tapped if the original
 *           creation made tapped tokens.
 * @property restrictions Extra gates on when this applies, evaluated as described on
 *           [ReplacementEffect.restrictions]. `Conditions.SourceIsSolved` puts the rider behind a
 *           Case's solved designation (CR 702.169b) — Case of the Pilfered Proof's "Solved — If one
 *           or more tokens would be created under your control, those tokens plus a Clue token are
 *           created instead", which is a Solved *static* ability in replacement-effect form and so
 *           carries its gate here rather than through `solvedStaticAbility { }`.
 */
@SerialName("CreateAdditionalToken")
@Serializable
data class CreateAdditionalToken(
    val additionalTokenType: String,
    val additionalTokenCount: Int = 1,
    val inheritTapped: Boolean = false,
    override val appliesTo: EventPattern = EventPattern.TokenCreationEvent(),
    override val restrictions: List<Condition> = emptyList(),
    val scale: AdditionalTokenScale = AdditionalTokenScale.PER_EVENT
) : ReplacementEffect {
    override val description: String = buildString {
        append("If ${appliesTo.description}, create those tokens plus ")
        when {
            scale == AdditionalTokenScale.PER_MATCHING_TOKEN ->
                append(if (additionalTokenCount == 1) "that many " else "$additionalTokenCount times that many ")
            additionalTokenCount == 1 -> append("an additional ")
            else -> append("$additionalTokenCount additional ")
        }
        append(additionalTokenType)
        append(
            if (additionalTokenCount == 1 && scale == AdditionalTokenScale.PER_EVENT) " token instead"
            else " tokens instead"
        )
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/** How many tokens a [CreateAdditionalToken] adds: once per creation event, or once per matching token. */
@Serializable
enum class AdditionalTokenScale {
    /** [CreateAdditionalToken.additionalTokenCount] once for the whole batch ("plus an additional Map token"). */
    PER_EVENT,

    /** [CreateAdditionalToken.additionalTokenCount] for each token of the batch the filter matches ("plus that many"). */
    PER_MATCHING_TOKEN
}

/**
 * "If one or more [filtered] tokens would be created under your control, that many [token] are
 * created instead." Substitutes a *different* token for every token of the creation event the
 * [appliesTo] filter matches — the count carries over ("that many"), the characteristics come from
 * the substitute alone. Unlike [CreateAdditionalToken] nothing of the original batch survives, and
 * unlike [ReplaceTokenCreationWithCopy] the substitute is a fixed token spec rather than a
 * copy.
 *
 * Draconic Visitor: `ReplaceTokenCreationWithToken(tokens = listOf(Effects.CreateToken(5, 5,
 * setOf(RED), setOf("Dragon"), setOf(FLYING))), appliesTo = TokenCreationEvent(You,
 * GameObjectFilter.Artifact))` — a Treasure, a Clue, an artifact creature token or a token copy of
 * an artifact all become 5/5 Dragons.
 *
 * [tokens] lists the substitutes. With one and [optional] false the substitution is mandatory and
 * asks nothing. With several, the replacement's controller picks one of them for the event ("you
 * may instead create that many 2/2 green Cat creature tokens with haste or that many 3/1 green Dog
 * creature tokens with vigilance" — Jinnie Fay, Jetmir's Second); with [optional] they may also
 * keep the original tokens. One answer covers the whole event, so a batch of a Treasure and a Clue
 * becomes two Cats or two Dogs, never one of each.
 *
 * Each substitute must be a `CreateTokenEffect` (build it with `Effects.CreateToken`); only its
 * characteristics are read. "That many" comes from the replaced event and the tokens enter under
 * the player the original tokens were being created for. Everything else the creating effect
 * specified — tapped, attacking, "sacrifice/exile it at the beginning of the next end step", and
 * any follow-up instruction that reads the created tokens — still applies to the substitutes (the
 * rulings on all of these cards). The substitute tokens are created without a second
 * count-replacement pass (a doubler already scaled "that many"). They are checked against this
 * family again (CR 616.2), skipping every substitution already applied to the event (CR 614.5):
 * Fisher's Talent chains Fish → Shark → Octopus, and a substitute that would itself match its own
 * filter can't loop.
 *
 * Read engine-side by `TokenCreationReplacementHelper.findTokenSubstitution` at the token-creation
 * executors that read the other token replacements (creature tokens, predefined tokens, token
 * copies of a target).
 */
@SerialName("ReplaceTokenCreationWithToken")
@Serializable
data class ReplaceTokenCreationWithToken(
    val tokens: List<Effect>,
    override val appliesTo: EventPattern = EventPattern.TokenCreationEvent(),
    /** "You may instead …": the replacement's controller may decline and keep the original tokens. */
    override val optional: Boolean = false
) : ReplacementEffect {
    init {
        require(tokens.isNotEmpty()) { "ReplaceTokenCreationWithToken needs at least one substitute token" }
        tokens.forEach { token ->
            require(token is com.wingedsheep.sdk.scripting.effects.CreateTokenEffect ||
                token is com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect) {
                "Expected a creature or predefined token template, was ${token::class.simpleName}"
            }
        }
    }

    /** Whether applying this asks its controller anything (a "may", or a pick among substitutes). */
    val asksForChoice: Boolean get() = optional || tokens.size > 1

    override val description: String = buildString {
        append("If ${appliesTo.description}, ")
        if (optional) append("you may instead create ")
        append(tokens.joinToString(" or ") {
            "that many " + tokenNounPhrase(it)
        })
        if (!optional) append(" are created instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newTokens = tokens.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newTokens !== tokens) {
            copy(tokens = newTokens, appliesTo = newAppliesTo)
        } else this
    }

    companion object {
        fun tokenNounPhrase(effect: Effect): String = when (effect) {
            is com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect -> "${effect.tokenType} tokens"
            is com.wingedsheep.sdk.scripting.effects.CreateTokenEffect -> tokenNounPhrase(effect)
            else -> error("Unsupported substitute token")
        }

        /** "5/5 red Dragon creature tokens with flying" — the plural noun phrase of [effect]. */
        fun tokenNounPhrase(effect: com.wingedsheep.sdk.scripting.effects.CreateTokenEffect): String = buildString {
            append("${effect.power}/${effect.toughness} ")
            if (effect.colors.isNotEmpty()) {
                append(effect.colors.joinToString(" and ") { it.displayName.lowercase() })
                append(" ")
            }
            append(effect.creatureTypes.joinToString(" "))
            if (effect.artifactToken) append(" artifact")
            append(" creature tokens")
            if (effect.keywords.isNotEmpty()) {
                append(" with ")
                append(effect.keywords.joinToString(", ") { it.name.lowercase() })
            }
        }
    }
}

// =============================================================================
// Counter Replacement Effects
// =============================================================================

/**
 * Scale the number of counters placed — "twice that many" ([CounterPlacementScale.DOUBLE]) or
 * "half that many … rounded down" ([CounterPlacementScale.HALF_ROUNDED_DOWN]).
 * Example: Doubling Season (counters), Corpsejack Menace, Innkeeper's Talent Level 3 (double);
 * Vorinclex, Monstrous Raider (double for you, halve for an opponent).
 *
 * @param scale       How the placement's count is scaled. Doubling and halving are one axis: both
 *                    multiply the count, and the affected player orders them among the other
 *                    placement replacements (CR 616.1) — see `ReplacementEffectUtils`.
 * @param placer      Who must be putting the counters, relative to this effect's controller:
 *                    [Player.Any] (the default) for "if counters **would be put** on …" (Doubling
 *                    Season: the recipient filter on [appliesTo] is the sole "you control" gate),
 *                    [Player.You] for "if **you** would put …" (Innkeeper's Talent), and
 *                    [Player.EachOpponent] for "if **an opponent** would put …" (Vorinclex).
 * @param effectsOnly When true, only placements made by an *effect* are scaled — "If **an effect**
 *                    would put one or more counters…" (Doubling Season). Counters put on as a
 *                    cost (a [+1] loyalty cost, blight, "put a counter on this: …") and by a
 *                    turn-based action (a Saga's precombat-main lore counter) are not effects, so
 *                    they pass through unchanged. When false (the default), every placement counts
 *                    — "If one or more counters **would be put**" (Corpsejack Menace) and "If **you**
 *                    would put" (Innkeeper's Talent) both see costs too.
 */
@SerialName("ScaleCounterPlacement")
@Serializable
data class ScaleCounterPlacement(
    val scale: CounterPlacementScale = CounterPlacementScale.DOUBLE,
    val placer: Player = Player.Any,
    override val appliesTo: EventPattern = EventPattern.CounterPlacementEvent(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        recipient = Recipient.CreatureYouControl
    ),
    val effectsOnly: Boolean = false
) : ReplacementEffect {
    init {
        require(placer == Player.Any || placer == Player.You || placer == Player.EachOpponent) {
            "ScaleCounterPlacement.placer is a relation to this source's controller: Any, You or EachOpponent"
        }
    }

    override val description: String = buildString {
        append("If ${appliesTo.description}${placerClause(placer)}, ")
        append(
            when (scale) {
                CounterPlacementScale.DOUBLE -> "place twice that many counters instead"
                CounterPlacementScale.HALF_ROUNDED_DOWN -> "place half that many counters instead, rounded down"
            }
        )
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/** The placer qualifier a counter-placement replacement's description appends. */
private fun placerClause(placer: Player): String = when (placer) {
    Player.You -> " and you are putting them"
    Player.EachOpponent -> " and an opponent is putting them"
    else -> ""
}

/** How a [ScaleCounterPlacement] scales a placement's count. */
@Serializable
enum class CounterPlacementScale {
    /** "twice that many" (Doubling Season). */
    DOUBLE,

    /** "half that many …, rounded down" (Vorinclex, Monstrous Raider) — one counter becomes none. */
    HALF_ROUNDED_DOWN
}

/**
 * Add additional counters when counters are placed.
 * Example: Hardened Scales (+1), Winding Constrictor (+1), Branching Evolution (double)
 *
 * @param placer Who must be putting the counters, relative to this effect's controller —
 *               [Player.You] for "**If you** would put one or more counters on a permanent you
 *               control" (Doc Samson, Super-Psychiatrist); [Player.Any] (the default) applies
 *               regardless of who is placing them, so the recipient filter on [appliesTo] is the
 *               sole "you control" gate — the Hardened Scales / Winding Constrictor reading, where
 *               an opponent's proliferate also feeds it. Same axis as [ScaleCounterPlacement.placer].
 * @param fromKeyword When set, only a placement made by this keyword ability qualifies. A
 *               separate ability on the same permanent does not inherit the keyword.
 */
@SerialName("ModifyCounterPlacement")
@Serializable
data class ModifyCounterPlacement(
    val modifier: Int = 1,
    override val appliesTo: EventPattern = EventPattern.CounterPlacementEvent(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        recipient = Recipient.CreatureYouControl
    ),
    val placer: Player = Player.Any,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val fromKeyword: com.wingedsheep.sdk.core.Keyword? = null
) : ReplacementEffect {
    init {
        require(placer == Player.Any || placer == Player.You || placer == Player.EachOpponent) {
            "ModifyCounterPlacement.placer is a relation to this source's controller: Any, You or EachOpponent"
        }
    }

    override val description: String = buildString {
        append("If ${appliesTo.description}${placerClause(placer)}")
        fromKeyword?.let { append(" by a ${it.displayName.lowercase()} ability") }
        append(", ")
        if (modifier > 0) {
            append("$modifier additional counter")
            if (modifier > 1) append("s")
            append(" is placed")
        } else {
            append("${-modifier} fewer counter")
            if (-modifier > 1) append("s")
            append(" is placed")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * Cap a counter placement at [amount] and lock the recipient out of further counters of that
 * kind for the rest of the turn — "If you would get one or more poison counters, instead you get
 * one poison counter and you can't get additional poison counters this turn" (Melira, the Living
 * Cure).
 *
 * Applied after the additive/multiplying placement replacements, so the capped recipient ends up
 * with at most [amount] (the order the affected player would normally pick, per Melira's rulings).
 * The lock is the replacement's *result*, not a continuous effect of its source: once applied it
 * holds until end of turn even if the source leaves, and every later placement of that kind on
 * that recipient this turn simply doesn't happen. Only placements on a **player** recipient take
 * the lock today — the one printed use; [appliesTo] is the usual
 * [EventPattern.CounterPlacementEvent] (kind + [Recipient]).
 */
@SerialName("CapCounterPlacementThisTurn")
@Serializable
data class CapCounterPlacementThisTurn(
    val amount: Int = 1,
    override val appliesTo: EventPattern = EventPattern.CounterPlacementEvent(
        counterType = CounterType.POISON,
        recipient = Recipient.You
    )
) : ReplacementEffect {
    override val description: String =
        "If ${appliesTo.description}, instead $amount is placed and no more can be placed this turn"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

// =============================================================================
// Zone Change Replacement Effects
// =============================================================================

/**
 * Redirect a zone change to a different destination.
 * Example: Rest in Peace (graveyard → exile), Leyline of the Void
 *
 * When [linkToSource] is true and [newDestination] is [Zone.EXILE], the redirected card is
 * linked to the replacement's source permanent via its `LinkedExileComponent`, so the source
 * can later reference the cards it exiled — e.g. Valgavoth, Terror Eater ("If a card you didn't
 * control would be put into an opponent's graveyard from anywhere, exile it instead." + "you may
 * play cards exiled with Valgavoth"). Ignored for non-exile destinations.
 *
 * ## Card-intrinsic "from anywhere" self-replacements
 *
 * When [selfOnly] is true the redirect is the moving card's own ability referring to itself
 * ("If ~ would be put into a graveyard from anywhere, …") and therefore functions in **every**
 * zone (CR 614.12), not just while the source is on the battlefield. The engine carries it on the
 * card entity itself rather than scanning the battlefield, so a card milled, discarded, or
 * countered on the stack is redirected too. It stops applying only while the source is on the
 * battlefield and has lost all abilities.
 *
 * Granted with `GrantReplacementEffect`, [selfOnly] means the ability the *target* gained ("it
 * gains 'If this creature would leave the battlefield, exile it instead …'" — Elemental
 * Expressionist): it redirects only the grant's holder, and ends when the holder becomes a new
 * object.
 *
 * [placement] says where in the library a `newDestination = Zone.LIBRARY` redirect puts the card:
 * [ZonePlacement.Shuffled] is the Darksteel Colossus / Progenitus family ("reveal ~ and shuffle it
 * into its owner's library instead"), [ZonePlacement.Bottom] is Nissa's Chosen ("If ~ would die,
 * put it on the bottom of its owner's library instead"), and [ZonePlacement.Default] keeps the
 * mover's own placement (the top). Only those three are read, and only for a library redirect.
 * [reveal] shows the card as it is shuffled away.
 *
 * [requiredCause] narrows the replacement to a particular *reason* for the move on top of the
 * from/to zones. `DiscardedByOpponentEffect` + `selfOnly` + `newDestination = Zone.BATTLEFIELD` is
 * Wilt-Leaf Liege / Loxodon Smiter: "if a spell or ability an opponent controls causes you to
 * discard this card, put it onto the battlefield instead of putting it into your graveyard".
 * `NotCycled` exempts the cycling-cost discard: Abandoned Sarcophagus's "if a card that has cycling
 * would be put into your graveyard from anywhere and it wasn't cycled, exile it instead".
 *
 * [counters] are the counters the redirected card enters the battlefield with, for a card's own
 * ([selfOnly]) replacement onto the battlefield — Dodecapod: "put it onto the battlefield with two
 * +1/+1 counters on it instead of putting it into your graveyard".
 *
 * ## "You may … instead"
 *
 * [optional] makes the redirect a choice: "If this permanent would be put into a graveyard, you may
 * put it on top of its owner's library instead" (Pulmonic Sliver, granted to every Sliver with the
 * static `GrantReplacementEffect`). "You" — the controller of the permanent that has the
 * replacement — answers as the event would happen, whatever moved the permanent (a spell, a
 * sacrifice cost, a state-based action); declining leaves the event to any other replacement that
 * applies. The engine asks only about a permanent's own departure from the battlefield, so an
 * optional redirect must be [selfOnly], name `from = Zone.BATTLEFIELD`, and not [linkToSource].
 */
@SerialName("RedirectZoneChange")
@Serializable
data class RedirectZoneChange(
    val newDestination: Zone,
    override val appliesTo: EventPattern,
    val linkToSource: Boolean = false,
    val selfOnly: Boolean = false,
    val placement: ZonePlacement = ZonePlacement.Default,
    val reveal: Boolean = false,
    val requiredCause: ZoneChangeCause = ZoneChangeCause.Any,
    override val optional: Boolean = false,
    val counters: Map<CounterType, Int> = emptyMap(),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    override val restrictions: List<Condition> = emptyList(),
) : ReplacementEffect {
    init {
        require(counters.isEmpty() || (selfOnly && !optional && newDestination == Zone.BATTLEFIELD)) {
            "RedirectZoneChange.counters needs a mandatory selfOnly redirect to Zone.BATTLEFIELD"
        }
        require(restrictions.isEmpty() || (selfOnly && !optional && (appliesTo as? EventPattern.ZoneChangeEvent)?.to == Zone.BATTLEFIELD))
        require(!optional || (selfOnly && !linkToSource &&
            (appliesTo as? EventPattern.ZoneChangeEvent)?.from == Zone.BATTLEFIELD)) {
            "An optional RedirectZoneChange must be selfOnly, apply to a departure from the battlefield " +
                "(from = Zone.BATTLEFIELD) and not linkToSource"
        }
        require(placement in REDIRECT_PLACEMENTS) {
            "RedirectZoneChange.placement must be one of $REDIRECT_PLACEMENTS, was $placement"
        }
        require(placement == ZonePlacement.Default || newDestination == Zone.LIBRARY) {
            "RedirectZoneChange.placement applies only to a Zone.LIBRARY redirect"
        }
    }

    override val description: String = buildString {
        when (requiredCause) {
            ZoneChangeCause.Any -> append("If ${appliesTo.description}, ")
            ZoneChangeCause.DiscardedByOpponentEffect ->
                append("If a spell or ability an opponent controls causes you to discard this card, ")
            ZoneChangeCause.NotCycled -> append("If ${appliesTo.description} and it wasn't cycled, ")
        }
        if (optional) append("you may ")
        if (reveal) append("reveal it and ")
        if (placement == ZonePlacement.Shuffled) {
            append("shuffle it into its owner's library instead")
        } else if (placement == ZonePlacement.Bottom) {
            append("put it on the bottom of its owner's library instead")
        } else {
            append("put it into ${newDestination.displayName} ")
            if (counters.isNotEmpty()) {
                append(counters.entries.joinToString(" and ", "with ", " on it ") { (type, count) ->
                    "$count ${type.name.lowercase().replace('_', ' ')} counter${if (count == 1) "" else "s"}"
                })
            }
            append("instead")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/** The [ZonePlacement]s a [RedirectZoneChange] into a library reads. */
private val REDIRECT_PLACEMENTS = setOf(ZonePlacement.Default, ZonePlacement.Bottom, ZonePlacement.Shuffled)

/**
 * Permanent enters the battlefield tapped.
 * Example: Glacial Fortress (conditional), tap lands, Thalia Heretic Cathar, Steam Vents (pay life)
 *
 * @param unlessCondition If non-null, the permanent only enters tapped when this condition is NOT met.
 *                        Used for "check lands" like Sulfur Falls ("enters tapped unless you control an Island or a Mountain").
 * @param payLifeCost If non-null, the player may pay this much life to have the permanent enter untapped.
 *                    Used for "shock lands" like Steam Vents ("you may pay 2 life. If you don't, it enters tapped").
 */
/**
 * Generic "as ~ enters the battlefield, run [effect]" replacement.
 *
 * The wrapped [effect] executes via the normal effect-executor pipeline at the
 * moment the source permanent enters, AFTER it has been placed on the battlefield
 * (so `EffectTarget.Self` resolves to the entering permanent) but BEFORE the
 * standard `EntersTapped` check runs. The effect may pause for player input
 * (continuations, target selection, sub-decisions) just like any other effect.
 *
 * Use this to compose ETB-time choices out of existing atoms — e.g. SOI shadow
 * lands wrap [com.wingedsheep.sdk.scripting.effects.MayRevealCardFromHandEffect]
 * with `otherwise = Effects.EnterTapped()`; a future "as ~ enters,
 * sacrifice another creature" land could wrap `Effects.Sacrifice(filter)`.
 *
 * Distinct from a "when ~ enters" [com.wingedsheep.sdk.scripting.trigger.Trigger]:
 * triggers fire after entry resolves and use the stack, so they can't gate ETB-time
 * state like the tapped-on-entry flag. This replacement runs synchronously inline
 * with the entry event.
 */
@SerialName("OnEnterRunEffect")
@Serializable
data class OnEnterRun(
    val effect: Effect,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    override val description: String = if (appliesTo is EventPattern.BecomesAttachedEvent)
        "As this permanent becomes attached, ${effect.description.lowercase()}"
    else "As this permanent enters, ${effect.description.lowercase()}"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newEffect = effect.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newEffect !== effect || newAppliesTo !== appliesTo)
            copy(effect = newEffect, appliesTo = newAppliesTo)
        else this
    }
}

/**
 * Pay-or-graveyard self-replacement on this card's own entry (Mox Diamond).
 *
 * Printed as "If this would enter, you may [cost] instead. If you do, put it onto the battlefield.
 * If you don't, put it into its owner's graveyard." Unpaid, the card **never enters**: it goes from
 * wherever it was (the stack, a hand, exile, a library) to its owner's graveyard — or stays in the
 * graveyard it was being returned from — so no enters or leaves trigger and no as-enters choice
 * happens. Paid, the cost is paid first and the card then enters normally. With nothing to pay
 * with, nothing is asked and it goes to the graveyard. [paymentOptional] distinguishes "you may" from a mandatory sacrifice.
 *
 * Read off the card as it would exist on the battlefield (CR 614.12), so a permanent entering as a
 * copy of Mox Diamond is asked too. Asked on every entry path that can meet it — a resolving spell,
 * an effect putting it onto the battlefield, a duration return ("until this leaves the
 * battlefield"), and a land being played.
 *
 * Not [OnEnterRun]: that runs *after* the permanent is already on the battlefield, so "if you
 * don't" could only make it leave again — firing enters and leaves triggers that never happen.
 * Not [EntersTapped] with `payLifeCost`: that pays to change *how* it enters (untapped), never
 * *whether*, and only in life.
 *
 * @param cost what the controller may pay instead of the plain entry, from the shared [PayCost]
 *   vocabulary (`Costs.pay.Discard(GameObjectFilter.Land)`).
 */
@SerialName("EntersOnlyIfPaid")
@Serializable
data class EntersOnlyIfPaid(
    val cost: com.wingedsheep.sdk.scripting.costs.PayCost,
    val paymentOptional: Boolean = true,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    companion object {
        /** No choice and no failure branch. Sacrificing an empty set still allows entry. */
        fun sacrificingAll(filter: GameObjectFilter) =
            EntersOnlyIfPaid(PayCost.Atom(CostAtom.SacrificeAll(filter)), paymentOptional = false)
    }

    override val description: String = if ((cost as? PayCost.Atom)?.atom is CostAtom.SacrificeAll)
        "If this permanent would enter, instead ${cost.description}, then put it onto the battlefield"
    else
        "If this permanent would enter, ${if (paymentOptional) "you may " else ""}${cost.description} instead. If you do, put it onto " +
            "the battlefield. If you don't, put it into its owner's graveyard"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newCost = cost.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newCost !== cost || newAppliesTo !== appliesTo)
            copy(cost = newCost, appliesTo = newAppliesTo)
        else this
    }
}

/**
 * "As this permanent transforms into [this face], attach it to a player." — the as-transforms
 * replacement of a transforming card's **Aura** face that enchants a player (Curse of Leeches).
 * CR 712.20: an "As [this permanent] transforms …" ability of the face it transforms into is applied
 * *while* it transforms, not afterward — so the Aura is never an unattached Aura that the CR 704.5m
 * state-based action would put into the graveyard.
 *
 * The permanent's controller chooses any player the Aura could enchant. Attaching doesn't target
 * (a player with hexproof can be chosen), but player protection from the Aura still rules a player
 * out (CR 702.16c); with no player to choose the Aura stays unattached and 704.5m applies.
 * Read off the face's own definition at the moment of the transform and never consulted for other
 * permanents; entering the battlefield face up is not a transform (the card's own ruling), so it
 * doesn't apply then.
 *
 * [appliesTo] is nominal: the engine reads the ability off the face as `flipDfcInPlace` turns it over
 * and never matches it against events.
 *
 * Not [OnEnterRun]: that runs an effect *as the permanent enters*, through the resolving effect
 * pipeline, and a daybound transform happens in the untap step's turn-based day/night change, where
 * no effect is resolving. Not [com.wingedsheep.sdk.scripting.effects.AttachToChosenHostEffect]:
 * that one-shot moves an attachment onto a chosen *permanent* at resolution and has no player hosts.
 */
@SerialName("AttachToPlayerAsTransforms")
@Serializable
data class AttachToPlayerAsTransforms(
    override val appliesTo: EventPattern = EventPattern.TransformEvent()
) : ReplacementEffect {
    override val description: String = "As this permanent transforms into this face, attach it to a player"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * "As this creature transforms into [this face], it becomes a copy of a [copyFilter] card …, except
 * …. Put a number of [counterType] counters on it equal to [counterCount]." — the as-transforms copy
 * of Olag, Ludevic's Hubris, the back face of Ludevic, Necrogenius.
 *
 * CR 712.20: an "As [this permanent] transforms …" ability of the face it transforms into is applied
 * *while* it transforms — the permanent never exists as its plain printed face first. Its controller
 * chooses one card in [copyFromZone] matching [copyFilter], read with the transforming permanent as
 * the source (so `GameObjectFilter.Creature.exiledWithSource()` is "a creature card exiled with
 * it", CR 607.2a), and the permanent becomes a copy of it (CR 707.2) for as long as it remains on
 * the battlefield — even after the copied card leaves exile, and across a later transform, which
 * turns the card over without changing the characteristics the copy effect sets. [exceptions] is the
 * shared CR 707.9b "except …" vocabulary. With no card to choose it isn't a copy of anything and keeps
 * its printed face. [counterCount] (when non-null) is then evaluated with the permanent as the source
 * and that many [counterType] counters are put on it, copy or not.
 *
 * Read off the face's own definition at the moment of the transform and never consulted otherwise;
 * entering the battlefield transformed is not a transform, so it doesn't apply then. [appliesTo] is
 * nominal, as on [AttachToPlayerAsTransforms].
 *
 * Not [EntersAsCopy]: that is an entry replacement, read on every path a permanent enters by, and a
 * transform is not an entry. Not [AttachToPlayerAsTransforms]: that one's choice is a player to
 * attach to, not a card to copy. Both are settled at the first moment the engine can ask after the
 * flip — the state-based action pass (`TransformCopy` and `TransformAttachToPlayer` in the engine).
 */
@SerialName("BecomesCopyAsTransforms")
@Serializable
data class BecomesCopyAsTransforms(
    val copyFilter: GameObjectFilter = GameObjectFilter.Creature,
    val copyFromZone: Zone = Zone.EXILE,
    val exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
        com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val counterCount: DynamicAmount? = null,
    override val appliesTo: EventPattern = EventPattern.TransformEvent()
) : ReplacementEffect {
    override val description: String = buildString {
        append("As this creature transforms, it becomes a copy of a ${copyFilter.description}")
        if (copyFromZone != Zone.EXILE) append(" in a ${copyFromZone.name.lowercase()}")
        val clauses = exceptions.clauses()
        if (clauses.isNotEmpty()) append(", except ${clauses.joinToString(" and ")}")
        counterCount?.let {
            val plusOne = counterType == CounterType.PLUS_ONE_PLUS_ONE
            append(". Put ${it.description} ${if (plusOne) "+1/+1" else counterType.printed} counters on it")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newFilter = copyFilter.applyTextReplacement(replacer)
        val newExceptions = exceptions.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newCounterCount = counterCount?.applyTextReplacement(replacer)
        return if (newFilter !== copyFilter || newExceptions !== exceptions || newAppliesTo !== appliesTo ||
            newCounterCount !== counterCount)
            copy(copyFilter = newFilter, exceptions = newExceptions, appliesTo = newAppliesTo,
                counterCount = newCounterCount) else this
    }
}

@SerialName("EntersTapped")
@Serializable
data class EntersTapped(
    val unlessCondition: Condition? = null,
    val payLifeCost: Int? = null,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    override val description: String = when {
        payLifeCost != null -> "As this permanent enters, you may pay $payLifeCost life. If you don't, it enters tapped."
        unlessCondition != null -> "This permanent enters tapped unless ${unlessCondition.description}"
        else -> "If ${appliesTo.description}, it enters tapped"
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newUnlessCondition = unlessCondition?.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newUnlessCondition === unlessCondition && newAppliesTo === appliesTo) this
        else copy(unlessCondition = newUnlessCondition, appliesTo = newAppliesTo)
    }
}

/**
 * "Permanents matching [appliesTo] enter the battlefield untapped" — the inverse of
 * [EntersTapped]. Models a *static* effect carried by a permanent that overrides a tapped
 * entry of OTHER permanents it cares about (e.g. The Wandering Minstrel's "Lands you control
 * enter untapped"). Unlike [EntersTapped], which is a self-replacement consumed once as the
 * source itself enters, this is a runtime replacement consulted from the battlefield while the
 * source is in play, so the [appliesTo] filter should describe the *affected* permanents (e.g.
 * `GameObjectFilter.Land.youControl()`).
 *
 * Per CR 614 (replacement-effect ordering), if a permanent would enter tapped via another
 * replacement, the affected permanent's controller chooses which to apply first — with this
 * effect available they'd choose untapped — and a permanent simply put onto the battlefield
 * tapped (no replacement) enters untapped instead. Both outcomes collapse to "enters untapped",
 * which is what the engine applies.
 */
@SerialName("EntersUntapped")
@Serializable
data class EntersUntapped(
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    ),
    val condition: Condition? = null,
) : ReplacementEffect {
    override val description: String = "If ${appliesTo.description}, it enters untapped"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newAppliesTo === appliesTo && newCondition === condition) this
        else copy(appliesTo = newAppliesTo, condition = newCondition)
    }
}

/**
 * "Permanents matching [appliesTo] enter the battlefield tapped" — the global/group counterpart
 * of the self-only [EntersTapped]. Models a *static* effect carried by a permanent that taps
 * OTHER permanents it cares about as they enter (e.g. Zhao, the Moon Slayer's "Nonbasic lands
 * enter tapped"; also Imposing Sovereign / Authority of the Consuls / Thalia, Heretic Cathar
 * "creatures your opponents control enter tapped").
 *
 * Unlike [EntersTapped] — a self-replacement consumed once as the source itself enters — this is
 * a runtime replacement stamped into the source's replacement component and consulted from the
 * battlefield whenever some *other* permanent would enter, so the [appliesTo] filter describes
 * the *affected* permanents (e.g. `GameObjectFilter.NonbasicLand`).
 *
 * Per CR 614 (replacement-effect ordering), an [EntersUntapped] effect that also matches the
 * entering permanent wins — the engine's entry paths consult [EntersUntapped] first and only
 * apply this tap when no untapped replacement applies.
 *
 * @property condition Optional gate evaluated against the replacement *source* at the moment a
 *   permanent would enter — the same axis [RedirectDamage] and [EntersWithCounters] carry. When
 *   non-null the tap applies only while the condition holds, which is how a source whose effect
 *   depends on a choice it made as it entered spells the clause (Ashling's Prerogative:
 *   `SourceChosenModeIs("odd")` on the even-mana-value half and vice versa). `null` = always.
 * @property attackDefender `null` = the permanent just enters tapped. Non-null = "instead it enters
 *   **tapped and attacking**" (Kira Nerys, Firebrand: "If a creature you control would enter while you
 *   control an attacking creature, instead it enters tapped and attacking"). Only
 *   [com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.CONTROLLER_CHOOSES] is meaningful —
 *   CR 508.4 as printed for a bare "tapped and attacking": the entering creature's controller chooses
 *   which defending player, planeswalker or battle it attacks (asked only when there is more than one).
 *   A noncreature permanent (CR 506.3a) or a creature whose controller isn't an attacking player
 *   (CR 506.3b, e.g. outside combat) still enters tapped but never attacking. The tap is not undone by
 *   an "enters untapped" replacement, like every other tapped-and-attacking entry.
 */
@SerialName("PermanentsEnterTapped")
@Serializable
data class PermanentsEnterTapped(
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    ),
    val condition: Condition? = null,
    val attackDefender: com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender? = null,
    /** Only permanents an opponent played: cast as a spell or played as a land (CR 701.18b), whoever they enter under. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val playedByOpponent: Boolean = false,
) : ReplacementEffect {
    init {
        require(attackDefender == null ||
            attackDefender == com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.CONTROLLER_CHOOSES) {
            "PermanentsEnterTapped.attackDefender supports only CONTROLLER_CHOOSES: a replacement has no " +
                "source attack to join and no returned attacker"
        }
    }

    override val description: String = buildString {
        append("If ${appliesTo.description}, ")
        append(if (attackDefender != null) "instead it enters tapped and attacking" else "it enters tapped")
        condition?.let { append(" (${it.description})") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newCondition !== condition)
            copy(appliesTo = newAppliesTo, condition = newCondition) else this
    }
}

/**
 * "If [putter] would put a permanent matching [appliesTo] onto the battlefield, that player instead
 * puts it onto the battlefield, then [effect]" — an entry replacement whose rest *does* something
 * once the permanent is there (CR 614.1a). Land Equilibrium: "If an opponent who controls at least
 * as many lands as you do would put a land onto the battlefield, that player instead puts that land
 * onto the battlefield then sacrifices a land of their choice."
 *
 * The permanent still enters — its enter triggers see it, and the player may pick it for the rider
 * — but the rider runs as part of the same replacement, before anyone gets priority or can tap the
 * new permanent: the engine queues it as a pending replacement rider that drains at the end of the
 * putting effect (or at the settle boundary for a land play), ahead of state-based actions and
 * trigger detection. Applies however the permanent would enter — played, put by a spell or
 * ability, or created as a token (CR 701.7a: to create a token is to put it onto the battlefield).
 *
 * Closest existing types, and why neither takes the axis: [OnEnterRun] runs an effect *as its own
 * source* enters (a self-replacement read off the entering card's definition, never consulted for
 * other permanents); [PermanentsEnterTapped] is consulted from the battlefield for other entering
 * permanents but only ever taps them — it has no effect to run and no player who put it.
 *
 * @property effect the rest of the replacement. In it "that player" is
 *   [com.wingedsheep.sdk.scripting.references.Player.TriggeringPlayer] — the player who put the
 *   permanent onto the battlefield (not necessarily its controller: the Land Equilibrium ruling) —
 *   and "you" is this source's controller.
 * @property putter which player's entries this replaces, relative to this source's controller
 *   ([Player.EachOpponent], [Player.You], [Player.Each]). The player who puts the permanent is the
 *   one playing it, or the controller of the spell or ability putting it there.
 * @property condition optional gate, evaluated as the permanent *would* enter — against the board
 *   without it — with [Player.TriggeringPlayer] bound to the putting player.
 */
@SerialName("PutOntoBattlefieldThen")
@Serializable
data class PutOntoBattlefieldThen(
    val effect: Effect,
    val putter: Player = Player.Each,
    val condition: Condition? = null,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    init {
        require(putter == Player.You || putter == Player.EachOpponent || putter == Player.Each || putter == Player.Any) {
            "PutOntoBattlefieldThen.putter is a relation to this source's controller: You, EachOpponent, Each or Any"
        }
    }

    override val description: String = buildString {
        append("If ")
        append(
            when (putter) {
                Player.EachOpponent -> "an opponent"
                Player.You -> "you"
                else -> "a player"
            }
        )
        condition?.let { append(" (${it.description})") }
        append(" would put ${(appliesTo as? EventPattern.ZoneChangeEvent)?.filter?.description ?: "a permanent"} onto the battlefield, ")
        append("that player instead puts it onto the battlefield, then ${effect.description.replaceFirstChar { it.lowercase() }}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newEffect = effect.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newEffect !== effect || newCondition !== condition || newAppliesTo !== appliesTo)
            copy(effect = newEffect, condition = newCondition, appliesTo = newAppliesTo)
        else this
    }
}

/**
 * Permanent/creature enters with counters.
 * Example: Master Biomancer, Metallic Mimic
 *
 * @param condition When non-null, the counters are only added if this condition evaluates true
 *                  at the moment the permanent enters the battlefield. Used for cards like
 *                  Frilled Sparkshooter ("This creature enters with a +1/+1 counter on it if
 *                  an opponent lost life this turn.").
 * @param otherOnly When true the source is excluded — "each **other** [filter] … enters with an
 *                  additional counter" (Metallic Mimic). The [selfOnly] mirror, and the same flag
 *                  [EntersWithDynamicCounters] carries: the source's own entry path skips an
 *                  `otherOnly` effect, so the source can never counter itself as it enters. Leave
 *                  false for a group effect that also covers the source's own entry.
 * @param placedBy Who *puts* the counters on (CR 122.6a) — [Player.You] (the entering permanent's
 *                  controller, the default) or [Player.AnOpponent], the opponent who chose to pay
 *                  Tribute (CR 702.104a: "That player may put an additional N +1/+1 counters on it";
 *                  ruling 2017-04-18: the player chosen to pay tribute puts those counters on it).
 *                  In multiplayer that is the opponent the controller picked for the `AnOpponent`
 *                  [EntersWithChoice] (recorded under [ChoiceSlot.OPPONENT]); else the only opponent.
 *                  Read by placer-scoped replacements and triggers ("if **you** would put counters").
 */
@SerialName("EntersWithCounters")
@Serializable
data class EntersWithCounters(
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val count: Int,
    val selfOnly: Boolean = false,
    val condition: Condition? = null,
    val otherOnly: Boolean = false,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Creature.youControl(),
        to = Zone.BATTLEFIELD
    ),
    val placedBy: Player = Player.You,
) : ReplacementEffect {
    init {
        require(placedBy == Player.You || placedBy == Player.AnOpponent) {
            "EntersWithCounters.placedBy is You or AnOpponent, not $placedBy"
        }
    }

    override val description: String = buildString {
        append("If ${appliesTo.description}, it enters with $count ${counterType.printed} counters")
        if (condition != null) append(" if ${condition.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newCondition !== condition)
            copy(appliesTo = newAppliesTo, condition = newCondition)
        else this
    }
}

/**
 * Permanent/creature enters with a dynamic number of counters.
 * Example: Stag Beetle (enters with X +1/+1 counters where X = number of other creatures)
 *
 * @param otherOnly When true, this effect only applies to OTHER creatures entering
 *                  (not the permanent with this replacement effect). Used for
 *                  Gev, Scaled Scorch: "Other creatures you control enter with additional counters."
 */
@SerialName("EntersWithDynamicCounters")
@Serializable
data class EntersWithDynamicCounters(
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val count: DynamicAmount,
    val otherOnly: Boolean = false,
    /** When set, roll [count] dice of this size and place counters equal to their total. */
    val rollSides: Int? = null,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Creature.youControl(),
        to = Zone.BATTLEFIELD
    ),
    override val activeZones: Set<Zone> = setOf(Zone.BATTLEFIELD),
) : ReplacementEffect {
    override val description: String =
        "If ${appliesTo.description}, it enters with ${count.description} ${counterType.printed} counters"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newCount = count.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newCount !== count) copy(appliesTo = newAppliesTo, count = newCount) else this
    }
}

/**
 * As this enters, remove all counters from permanents matching [filter]. It enters with one
 * [counterType] counter per counter actually removed. This is part of the entry replacement,
 * before any simultaneous entrant is on the battlefield, including the source itself.
 */
@Serializable
@SerialName("EntersRemovingCounters")
data class EntersRemovingCounters(
    val filter: GameObjectFilter,
    val counterType: CounterType,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any, to = Zone.BATTLEFIELD
    ),
    val chosenOnly: Boolean = false,
    val multiplier: Int = 1,
) : ReplacementEffect {
    init { require(multiplier > 0) }

    override val description: String = buildString {
        append("As this enters, remove all counters from ")
        append(if (chosenOnly) "the chosen permanents" else "all ${filter.description}")
        append(". It enters with $multiplier ${counterType.printed} ")
        append(if (multiplier == 1) "counter" else "counters")
        append(" for each counter removed this way.")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        copy(filter = filter.applyTextReplacement(replacer), appliesTo = appliesTo.applyTextReplacement(replacer))
}

/**
 * Permanent enters the battlefield with keywords or granted abilities (CR 614.1c) — the ability counterpart of
 * [EntersWithCounters]. Example: Kavu Titan "If this creature was kicked, it enters with three
 * +1/+1 counters on it and with trample" — an [EntersWithCounters] plus an [EntersWithAbilities],
 * both gated on the same [condition].
 *
 * The grant happens as the permanent enters: no trigger, no stack, no response window. It is
 * entry-timestamped for Rule 613 layer ordering (a later "loses all abilities" effect removes
 * it) and lasts as long as the permanent remains on the battlefield — it is cleaned up when the
 * permanent leaves (a new object per CR 400.7) and does NOT re-apply if the ability is removed.
 *
 * @param keywords The keywords the entering permanent has from the moment it enters.
 * @param activatedAbilities Quoted activated abilities it enters with.
 * @param triggeredAbilities Quoted triggered abilities it enters with, already effective for the entry event.
 * @param condition When non-null, the abilities are only granted if this condition evaluates true
 *                  at the moment the permanent enters (e.g. [conditions.WasKicked], read from the
 *                  durable cast-choices bag).
 * @param selfOnly When true, only applies to the permanent carrying this effect as it enters,
 *                 never to other permanents matching [appliesTo] (mirrors [EntersWithCounters]).
 */
@SerialName("EntersWithAbilities")
@Serializable
data class EntersWithAbilities(
    val keywords: List<Keyword> = emptyList(),
    val condition: Condition? = null,
    val selfOnly: Boolean = false,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Creature.youControl(),
        to = Zone.BATTLEFIELD
    ),
    val activatedAbilities: List<ActivatedAbility> = emptyList(),
    val triggeredAbilities: List<TriggeredAbility> = emptyList()
) : ReplacementEffect {
    init {
        require(keywords.isNotEmpty() || activatedAbilities.isNotEmpty() || triggeredAbilities.isNotEmpty())
    }

    override val description: String = buildString {
        append("If ${appliesTo.description}, it enters with ")
        val abilities = keywords.map { it.displayName.lowercase() } +
            activatedAbilities.map { it.description } + triggeredAbilities.map { it.description }
        append(abilities.joinToString(" and "))
        if (condition != null) append(" if ${condition.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        val newKeywords = keywords.replaceWords(replacer)
        val activated = activatedAbilities.map { it.applyTextReplacement(replacer) }
        val triggered = triggeredAbilities.map { it.applyTextReplacement(replacer) }
        return if (newAppliesTo !== appliesTo || newCondition !== condition || newKeywords != keywords ||
            activated != activatedAbilities || triggered != triggeredAbilities)
            copy(keywords = newKeywords, appliesTo = newAppliesTo, condition = newCondition,
                activatedAbilities = activated, triggeredAbilities = triggered)
        else this
    }
}

/**
 * Permanent enters the battlefield with added [characteristics] (CR 614.1c) — "each other creature
 * you control enters … as a Mutant in addition to its other types" (Master Biomancer). The static,
 * printed counterpart of the [com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics] entry
 * rider a resolving `MoveToZone` / `MoveCollection` carries (Dance of the Manse), and it applies the
 * very same changes: card types and subtypes (or replaced creature types) in layer 4, colors (added or
 * replaced) in layer 5, base P/T in layer 7b, each a permanent, entry-timestamped floating effect on the new
 * object that is stripped when it leaves (CR 400.7). No trigger, no stack: the permanent is that
 * type from the moment it arrives, so its own "enters" triggers and later entry replacements see it.
 *
 * Closest neighbours: [EntersWithAbilities] (the same entry-time grant, but of abilities in layer 6 —
 * its name and `keywords` field are ability-shaped, so a type axis there would make it lie) and
 * [EntersAsCopy] (copiable values of another object, not additions on top of the card's own).
 *
 * @param characteristics What the entering permanent gains as it enters.
 * @param condition When non-null, applied only if it holds at entry, judged against the entering
 *                  permanent (as on [EntersWithAbilities]).
 * @param selfOnly Only the permanent carrying this effect, as it enters ("this creature enters as …").
 * @param otherOnly Only *other* permanents matching [appliesTo] ("each other creature you control
 *                  enters as …"): the carrier's own entry skips it.
 */
@SerialName("EntersAs")
@Serializable
data class EntersAs(
    val characteristics: com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics,
    val condition: Condition? = null,
    val selfOnly: Boolean = false,
    val otherOnly: Boolean = false,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Creature.youControl(),
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    init {
        require(!(selfOnly && otherOnly)) { "EntersAs can't be both selfOnly and otherOnly" }
        require(characteristics.onlyIf == null) { "gate EntersAs with appliesTo or condition, not characteristics.onlyIf" }
    }

    override val description: String = buildString {
        append("If ${appliesTo.description}, it enters as ")
        val c = characteristics
        val parts = buildList {
            if (c.power != null) add("${c.power}/${c.toughness}")
            (c.overrideColors.orEmpty() + c.addedColors).forEach { add(it.displayName.lowercase()) }
            if (c.overrideColors?.isEmpty() == true && c.addedColors.isEmpty()) add("colorless")
            c.creatureSubtypes?.forEach { add(it.value) }
            c.addedSubtypes.forEach { add(it.value) }
            c.addedCardTypes.forEach { add(it.name.lowercase()) }
        }
        append("a ${parts.joinToString(" ")}")
        append(if (c.creatureSubtypes != null) " and loses all other creature types" else " in addition to its other types")
        if (condition != null) append(" if ${condition.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): EntersAs {
        val pattern = appliesTo.applyTextReplacement(replacer)
        val gate = condition?.applyTextReplacement(replacer)
        val entry = characteristics.applyTextReplacement(replacer)
        return if (pattern === appliesTo && gate === condition && entry === characteristics) this
        else copy(appliesTo = pattern, condition = gate, characteristics = entry)
    }
}

// =============================================================================
// Damage Replacement Effects
// =============================================================================

/**
 * Prevent damage.
 * Example: Fog effects, protection, damage shields
 *
 * The optional [restrictions] list lets a card gate the prevention on arbitrary
 * additional conditions (mirroring [ModifyLifeLoss.restrictions]). Each entry is a
 * [Condition] evaluated against the source permanent's controller; the prevention
 * only applies when *all* restrictions hold. This is how "as long as …, prevent …"
 * statics are expressed without a dedicated conditional-replacement wrapper — e.g.
 * Spirit of Resistance ("As long as you control a permanent of each color, prevent
 * all damage that would be dealt to you").
 *
 * [onPrevented] is what the prevention effect does with the damage it prevented — the Lorwyn
 * Incarnations' second sentence: Purity's "You gain life equal to the damage prevented this way",
 * Vigor's "Put a +1/+1 counter on that creature for each 1 damage prevented this way", Hostility's
 * tokens. It is part of the same prevention effect (CR 615.5), not a trigger: it never uses the stack, runs before
 * state-based actions, and runs once per application with the amount *that* application actually
 * prevented, read by [com.wingedsheep.sdk.dsl.DynamicAmounts.preventedDamage]. `Self` is this
 * permanent, "you" its controller, and [com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity]
 * the permanent the damage would have been dealt to. Damage that can't be prevented is dealt, but
 * the prevention still applies to it (CR 615.12): the rider runs with 0 prevented — Purity gains
 * nothing, Nine Lives still gets its incarnation counter. A reflexive "when damage is prevented
 * this way" rider gates itself on a nonzero amount (CR 615.13; Phyrexian Vindicator). A rider whose
 * "that many" counts the damage itself rather than what was prevented reads
 * [com.wingedsheep.sdk.dsl.DynamicAmounts.wouldBeDamage] — the amount that reached this prevention,
 * so unpreventable damage still counts in full (Gloom Surgeon).
 *
 * [half] prevents **half** of the damage that reaches this prevention instead of a fixed [amount],
 * rounded up by default ([roundUp]) — Gisela, Blade of Goldnight's "If a source would deal damage to
 * you or a permanent you control, prevent half that damage, rounded up." It is a prevention effect,
 * so damage that can't be prevented passes through in full. [amount] must be null with it.
 *
 * [allBut] prevents **all but** that many points of the damage that reaches this prevention — Temple
 * Altisaur's "If a source would deal damage to another Dinosaur you control, prevent all but 1 of that
 * damage." Damage at or below [allBut] is untouched. The standing twin of the one-shot
 * [com.wingedsheep.sdk.scripting.effects.PreventNextDamageLeavingAmountEffect]; [amount] must be null and
 * [half] false with it. The affected player applies it before any "prevent half" or fixed "prevent N"
 * (CR 616.1 lets them order it), the order that always leaves them the least damage.
 *
 * [amount] is a [DynamicAmount] so "prevent X of that damage, where X is …" reads its X the moment
 * the damage would be dealt, never as a snapshot — Shield of the Avatar's "prevent X of that damage,
 * where X is the number of creatures you control". It is evaluated with this permanent as the source
 * and its controller as "you"; a negative X prevents nothing.
 *
 * [optional] makes it a "you may prevent" — Battletide Alchemist's "If a source would deal damage to
 * a player, you may prevent X of that damage". This permanent's controller is asked per damage
 * instance, as the damage would be dealt, whether to apply it; declining leaves the damage untouched
 * (and lets any other replacement apply). A "may" that would prevent nothing isn't asked.
 *
 * [pooledPerSource] makes [amount] one total per damage source instead of one per recipient — Cover
 * of Winter's "If a creature would deal combat damage to you and/or one or more creatures you
 * control, prevent X of that damage". The affected player divides it among the recipients when it
 * can't cover them all. It needs an [amount] and takes neither [optional] nor [onPrevented].
 */
@SerialName("PreventDamage")
@Serializable
data class PreventDamage(
    val amount: DynamicAmount? = null,  // null = prevent all
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern,
    val onPrevented: Effect? = null,
    val half: Boolean = false,
    val roundUp: Boolean = true,
    val allBut: Int? = null,
    override val optional: Boolean = false,
    val pooledPerSource: Boolean = false
) : ReplacementEffect {
    init {
        require(!pooledPerSource || (amount != null && !optional && onPrevented == null)) {
            "PreventDamage: pooledPerSource divides an amount, and is neither optional nor followed by an effect"
        }
        require(!half || amount == null) { "PreventDamage: half prevents a fraction, not a fixed amount" }
        require(allBut == null || (amount == null && !half && allBut >= 0)) {
            "PreventDamage: allBut leaves a fixed remainder; amount must be null and half false"
        }
    }

    override val description: String = buildString {
        append(restrictedLead())
        append(appliesTo.description)
        append(if (optional) ", you may prevent " else ", prevent ")
        if (half) {
            append("half that damage, rounded ${if (roundUp) "up" else "down"}")
        } else if (allBut != null) {
            append("all but $allBut of that damage")
        } else if (amount == null) {
            append("that damage")
        } else if (amount is DynamicAmount.Fixed) {
            append("${amount.amount} of that damage")
        } else {
            append("X of that damage")
        }
        if (pooledPerSource) append(", divided as the affected player chooses")
        if (amount != null && amount !is DynamicAmount.Fixed) append(", where X is ${amount.description}")
        onPrevented?.let { append(". ${it.description.replaceFirstChar { c -> c.uppercase() }}") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAmount = amount?.applyTextReplacement(replacer)
        val newOnPrevented = onPrevented?.applyTextReplacement(replacer)
        val changed = newAmount !== amount || newOnPrevented !== onPrevented
        return rewriteMatch(appliesTo, replacer, payloadChanged = changed) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions, amount = newAmount, onPrevented = newOnPrevented)
        }
    }
}

/**
 * How many counters a [PreventDamageByRemovingCounter] spends on one damage event.
 *
 * Two values because Oracle prints exactly two rules, and the difference is not a number the card
 * names — it is which of the two it means. A count would be a third thing neither card says.
 */
@Serializable
enum class CounterRemovalAmount {
    /** One counter per damage event, however large the damage (Unbreathing Horde, shield counters). */
    One,

    /**
     * As many counters as the damage would have dealt, bounded by the counters present — "prevent
     * that damage and remove **that many** counters from it" (Magma Pummeler). Damage beyond the
     * counter count is still prevented in full; the excess simply has nothing left to remove.
     */
    EqualToDamage
}

/**
 * Prevent damage that would be dealt to this permanent and remove one counter of [counterType]
 * from it — the printed twin of the shield counter's prevention half (CR 122.1c).
 *
 * Models Unbreathing Horde: "If this creature would be dealt damage, prevent that damage and
 * remove a +1/+1 counter from it."
 *
 * Distinct from `PreventDamage` rather than a flag on it, because the counter removal is not a
 * parameter of the prevention — it is what the ability *is*, and it makes the effect need a
 * state-returning application path where plain prevention is a pure arithmetic reduction.
 *
 * Two rules the printed rulings pin down, both defaults here and both shared with shield counters:
 *
 * - **Exactly one counter per damage event**, however large the damage and however many counters
 *   are on the permanent. A creature blocking two attackers is dealt combat damage once (CR 510.2),
 *   so it spends one counter and prevents all of it; the first-strike and regular damage steps are
 *   separate events and each cost a counter.
 * - **The prevention does not depend on having a counter.** With no counters left the damage is
 *   still prevented — there is simply nothing to remove. (Unbreathing Horde only survives that way
 *   while something else is holding its toughness above 0.)
 *
 * Both are *defaults*, not the whole family. [removalAmount] and [requiresCounter] are the two axes
 * on which **Magma Pummeler** inverts them: "If damage would be dealt to this creature **while it
 * has a +1/+1 counter on it**, prevent that damage and remove **that many** +1/+1 counters from
 * it." Leave both alone for the Unbreathing Horde shape.
 *
 * [appliesTo] defaults to "any damage that would be dealt to this permanent"; narrow its
 * `damageType`, `source` or `amount` for a card that only shields part of the picture.
 */
@SerialName("PreventDamageByRemovingCounter")
@Serializable
data class PreventDamageByRemovingCounter(
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    /**
     * How many counters the prevention spends. [CounterRemovalAmount.One] is the printed default
     * (Unbreathing Horde, shield counters); [CounterRemovalAmount.EqualToDamage] is Magma
     * Pummeler's "remove **that many**", bounded by the counters actually present — damage above
     * the count is still prevented in full, and every counter goes (the printed ruling).
     */
    val removalAmount: CounterRemovalAmount = CounterRemovalAmount.One,
    /**
     * When true the ability only applies *while the permanent has a counter of [counterType]* —
     * Magma Pummeler's "while it has a +1/+1 counter on it". With no counter the replacement does
     * not fire at all and the damage is dealt normally. The default `false` is the printed
     * Unbreathing Horde rule, where the prevention happens regardless.
     */
    val requiresCounter: Boolean = false,
    override val appliesTo: EventPattern = EventPattern.DamageEvent(
        recipient = Recipient.Self
    ),
    /**
     * The rest of the replacement after the removal — Bloatfly Swarm's "…, then give each player
     * a rad counter for each +1/+1 counter removed this way". Part of the same replacement, so it
     * is a replacement rider (no stack, no priority), run once per application, even when no counter
     * was left to remove and even when the damage can't be prevented. It can read both numbers: the
     * counters removed as `DynamicAmounts.triggerCountersRemoved()`, and the whole incoming damage
     * event, before prevention, as `DynamicAmounts.wouldBeDamage()` (Sekki, Seasons' Guide).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val andThen: Effect? = null
) : ReplacementEffect {
    override val description: String = buildString {
        append("If ${appliesTo.description}")
        if (requiresCounter) append(" while it has a ${counterType.printed} counter on it")
        append(", prevent that damage")
        append(if (andThen != null) ", remove " else " and remove ")
        append(
            when (removalAmount) {
                CounterRemovalAmount.One -> "a ${counterType.printed} counter"
                CounterRemovalAmount.EqualToDamage -> "that many ${counterType.printed} counters"
            }
        )
        append(" from it")
        andThen?.let { append(", then ${it.description}") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newAndThen = andThen?.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newAndThen !== andThen)
            copy(appliesTo = newAppliesTo, andThen = newAndThen) else this
    }
}

/**
 * Redirect damage to another target.
 * Example: Pariah, Stuffy Doll, Boros Reckoner
 */
@SerialName("RedirectDamage")
@Serializable
data class RedirectDamage(
    val redirectTo: EffectTarget,
    override val appliesTo: EventPattern,
    /**
     * Optional gate evaluated against the *replacement source* at the moment damage
     * would be redirected. When non-null, the redirect applies only while the condition
     * holds — e.g. `SourceIsUntapped` for Martyrs of Korlis ("As long as this creature
     * is untapped, …"). A `null` condition means the redirect always applies (Harsh
     * Judgment, Pariah).
     */
    val condition: Condition? = null
) : ReplacementEffect {
    override val description: String = buildString {
        append("If ${appliesTo.description}, that damage is dealt to ${redirectTo.description} instead")
        condition?.let { append(" (${it.description})") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newAppliesTo === appliesTo && newCondition === condition) this
        else copy(appliesTo = newAppliesTo, condition = newCondition)
    }
}

/**
 * Double damage dealt.
 * Example: Furnace of Rath, Insult // Injury
 *
 * The optional [restrictions] list lets a card gate the doubling on arbitrary
 * additional conditions (mirroring [PreventDamage.restrictions]). Each entry is a
 * [Condition] evaluated against the source permanent's controller; the doubling only
 * applies when *all* restrictions hold — this is how delirium-gated forms are expressed
 * without a dedicated conditional-replacement wrapper, e.g. The Rollercrusher Ride
 * ("…while there are four or more card types among cards in your graveyard, it deals
 * double that damage instead").
 *
 * [multiplier] is the factor the damage is scaled by — 2 for "double" (the default), 3 for
 * "triple" (City on Fire). The type keeps its name because doubling is the family's common case
 * and every consumer (the amplification pass, the client badges) treats any factor alike.
 */
@SerialName("DoubleDamage")
@Serializable
data class DoubleDamage(
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern,
    val multiplier: Int = 2,
    /** Only damage between the two players chosen on entry, including their permanents. */
    val betweenChosenPlayers: Boolean = false,
) : ReplacementEffect {
    init {
        require(multiplier >= 2) { "DoubleDamage.multiplier must be at least 2, was $multiplier" }
    }

    override val description: String = buildString {
        append(restrictedLead())
        append(appliesTo.description)
        append(", it deals ${multiplierWord(multiplier)} that damage instead")
    }

    private fun multiplierWord(factor: Int): String = when (factor) {
        2 -> "double"
        3 -> "triple"
        else -> "$factor times"
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * Halve damage dealt, **rounded down** — the dividing mirror of [DoubleDamage].
 *
 * Ghosts of the Innocent: *"If a source would deal damage to a permanent or player, it deals half
 * that damage, rounded down, to that permanent or player instead."* →
 * `HalveDamage(appliesTo = EventPattern.DamageEvent(recipient = Recipient.Any))`.
 *
 * Modelled as its own type rather than a [ModifyDamageAmount] with a negative modifier because the
 * reduction is *multiplicative*: it scales with the incoming amount, which no `DynamicAmount` can
 * read. Its rulings follow from that:
 *
 * - Half of 1 rounded down is 0, so a 1-damage source deals no damage at all.
 * - Each applicable `HalveDamage` applies once (CR 616.1) and they compound: three of them turn
 *   14 into 7, then 3, then 1.
 * - It is **not** a prevention effect, so [DamageCantBePrevented] (Excruciator) does not switch it
 *   off, and prevention shields are not consumed by it.
 *
 * [restrictions] gates the halving on further conditions, mirroring [PreventDamage.restrictions] /
 * [DoubleDamage.restrictions]; each entry is evaluated against the **replacement source's
 * controller**, as everywhere else in the damage family.
 */
@SerialName("HalveDamage")
@Serializable
data class HalveDamage(
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern
) : ReplacementEffect {
    override val description: String = buildString {
        append(restrictedLead())
        append(appliesTo.description)
        append(", it deals half that damage, rounded down, instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * Modify damage dealt by an additive amount — either a fixed [modifier] or, when
 * [dynamicModifier] is supplied, an amount computed at damage time against the
 * replacement's *source* permanent.
 *
 * Examples:
 * - Valley Flamecaller ("If a Lizard, Mouse, Otter, or Raccoon you control would deal
 *   damage to a permanent or player, it deals that much damage plus 1 instead.") →
 *   `ModifyDamageAmount(modifier = 1, appliesTo = …)`.
 * - Fated Firepower ("If a source you control would deal damage to an opponent or a
 *   permanent an opponent controls, it deals that much damage plus an amount of damage
 *   equal to the number of fire counters on this enchantment instead.") →
 *   `ModifyDamageAmount(dynamicModifier = DynamicAmounts.countersOnSelf(CounterType.FIRE),
 *                       appliesTo = DamageEvent(source = GameObjectFilter.Any.youControl(),
 *                                               recipient = Recipient.OpponentOrPermanentTheyControl))`.
 *
 * When [dynamicModifier] is non-null it is evaluated with the replacement's source
 * permanent as the resolution source (so `DynamicAmount.EntityProperty(Self, …)` reads
 * the source's own characteristics/counters); otherwise the flat [modifier] is added.
 *
 * The optional [restrictions] list gates the bonus on further conditions, mirroring
 * [PreventDamage.restrictions] / [DoubleDamage.restrictions]. Like the rest of the damage family —
 * and unlike the draw/life-total replacements, whose restrictions read the *affected* player — each
 * entry is evaluated against the **replacement source's controller**, so a `Player.You` condition
 * reads as "the controller of the permanent with this ability". That's what lets Far Fortune, End
 * Boss's "Max speed — …" rider gate on *your* speed while the damage lands on an opponent.
 */
@SerialName("ModifyDamageAmount")
@Serializable
data class ModifyDamageAmount(
    val modifier: Int = 0,
    val dynamicModifier: DynamicAmount? = null,
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern
) : ReplacementEffect {
    override val description: String = buildString {
        val bonus = dynamicModifier?.description ?: "$modifier"
        append(restrictedLead())
        append(appliesTo.description)
        append(", it deals that much damage plus $bonus instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newModifier = dynamicModifier?.applyTextReplacement(replacer)
        return rewriteMatch(appliesTo, replacer, payloadChanged = newModifier !== dynamicModifier) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions, dynamicModifier = newModifier)
        }
    }
}

/**
 * Set damage to an exact amount. Matching damage is dealt as exactly [amount] instead, whether it
 * would have been more, less or already equal. It is one replacement effect with one opportunity
 * (CR 614.5), and it applies even when the amount doesn't change, so the affected player can place it
 * in the order they choose (CR 616.1e).
 *
 * A threshold belongs in the pattern, as [EventPattern.DamageEvent.amount]. Damage of 0 is no event
 * (CR 120.8), so it is never raised.
 *
 * The closest types: [SetMinimumDamage] only raises, and to a floor that may be dynamic;
 * [ModifyDamageAmount] adds to the amount.
 *
 * Examples:
 * - Equal Treatment ("If any source would deal 1 or more damage to a permanent or player this turn,
 *   it deals 2 damage to that permanent or player instead.") →
 *   `SetDamageAmount(2, DamageEvent())`, granted for the turn.
 * - Divine Presence ("If a source would deal 4 or more damage to a permanent or player, that source
 *   deals 3 damage to that permanent or player instead.") →
 *   `SetDamageAmount(3, DamageEvent(amount = AmountFilter.AtLeast(4)))`.
 */
@SerialName("SetDamageAmount")
@Serializable
data class SetDamageAmount(
    val amount: Int,
    override val appliesTo: EventPattern
) : ReplacementEffect {
    override val description: String =
        "If ${appliesTo.description}, it deals $amount damage instead"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * Raise damage to a minimum amount. If a matching source
 * would deal **less than** the minimum, it deals exactly the minimum instead (larger amounts
 * are unchanged, and a zero would-be amount is not raised — the source only "deals damage" once
 * it deals a positive amount). Distinct from [ModifyDamageAmount] (which adds unconditionally):
 * this clamps to a lower bound.
 *
 * The minimum is [minAmount], or — when [dynamicMinimum] is non-null — an amount evaluated at
 * damage time against the **replacement's source** permanent (as with [ModifyDamageAmount]'s
 * `dynamicModifier`). Ojer Axonil, Deepest Might: "If a red source you control would deal an
 * amount of noncombat damage less than Ojer Axonil's power to an opponent, that source deals
 * damage equal to Ojer Axonil's power instead." →
 * `SetMinimumDamage(dynamicMinimum = DynamicAmount.SourcePower, appliesTo = DamageEvent(
 *   recipient = Opponent, source = red you-control, damageType = NonCombat))`.
 */
@SerialName("SetMinimumDamage")
@Serializable
data class SetMinimumDamage(
    val minAmount: Int = 0,
    val dynamicMinimum: DynamicAmount? = null,
    override val appliesTo: EventPattern
) : ReplacementEffect {
    override val description: String
        get() {
            val floor = dynamicMinimum?.description ?: "$minAmount"
            return "If ${appliesTo.description}, it deals $floor damage instead"
        }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newDynamic = dynamicMinimum?.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newDynamic !== dynamicMinimum)
            copy(appliesTo = newAppliesTo, dynamicMinimum = newDynamic)
        else this
    }
}

/**
 * The damage is still dealt in full, but as part of the same replacement all *other* damage
 * already marked on the recipient is **healed** (CR 701.69a: "If an effect states that damage
 * already dealt to a permanent 'is healed,' that permanent's controller removes all marked damage
 * from that permanent").
 *
 * Wolverine, Fierce Fighter: "If damage would be dealt to Wolverine, instead that damage is dealt,
 * but all other damage already dealt to him is healed." →
 * `HealOtherDamage(appliesTo = DamageEvent(recipient = Recipient.Self))`.
 *
 * Unlike every other member of this family the *amount* is untouched — this is the one damage
 * replacement whose whole job is a side effect on the recipient's already-marked damage, which is
 * why it can't be expressed as [PreventDamage] (which subtracts), [SetDamageAmount] (which sets the amount), or
 * [ReplaceDamageWith] (which swaps the damage for something else). The observable result is
 * that marked damage never accumulates across separate damage events: the recipient effectively
 * only ever has the most recent event's damage on it.
 *
 * Because it heals only damage dealt *before* this event, the engine applies it **once per
 * damage event**, not once per instance: all combat damage in a step is dealt simultaneously
 * (CR 510.2), so a creature blocked by two attackers keeps both attackers' damage and heals only
 * what was marked before the step. The first-strike and regular combat damage steps are separate
 * events, so each heals in turn.
 *
 * Healing removes marked damage only; -1/-1 counters from a wither/infect source are not marked
 * damage (CR 120.3d) and survive, though a wither source dealing damage still triggers the heal.
 * Recipients that don't mark damage (players, planeswalkers, battles) have nothing to heal, so the
 * replacement is a no-op on them.
 */
@SerialName("HealOtherDamage")
@Serializable
data class HealOtherDamage(
    override val appliesTo: EventPattern = EventPattern.DamageEvent(recipient = Recipient.Self)
) : ReplacementEffect {
    override val description: String =
        "If ${appliesTo.description}, instead that damage is dealt, but all other damage already " +
            "dealt to it is healed"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

// =============================================================================
// Draw Replacement Effects
// =============================================================================

/**
 * Modify the number of cards a draw event draws — `(count * multiplier) + modifier`, clamped
 * to ≥ 0 — optionally gated by additional [restrictions]. Applied at the call site where the
 * original draw count is announced (spell/ability resolution and the draw step), so the
 * modification fires once per draw instruction (CR 121.2a: "An instruction to draw multiple
 * cards can be modified by replacement effects that refer to the number of cards drawn. This
 * modification occurs before considering any of the individual card draws.") and is not
 * re-applied when a paused per-card draw loop resumes. CR 616.1g is what makes that two-level
 * split legal: the announced draw *contains* the individual draws, and a replacement applying
 * to the contained event can't be chosen until the containing one has been.
 *
 * Two independent knobs so one type covers the whole family: [multiplier] for the doubling
 * wording ("if you would draw a card, draw two cards instead" — which per the Vnwxt rulings
 * multiplies the *announced* count, so a "draw three cards" spell draws six) and [modifier]
 * for the additive wording ("you draw that many cards plus one instead"). Multiple such
 * effects are cumulative: two doublers quadruple the draw, matching the Vnwxt ruling about
 * controlling both Vnwxt and Thought Reflection.
 *
 * Each entry in [restrictions] is a [Condition] evaluated against the drawing player as
 * the controller context; the modification only applies when ALL restrictions hold. This
 * mirrors [ModifyLifeLoss]'s shape — use it for cards whose extra-draw clause is gated by
 * arbitrary additional conditions, including a "Max speed —" gate. Note that "you" in
 * restriction text reads as the drawing player, not the source's controller — for
 * `DrawEvent(player = Player.You)` they're the same, but a future
 * `DrawEvent(player = Player.EachOpponent)` card whose restriction means "you" = source
 * controller would need a source-relative condition instead.
 *
 * [appliesTo] is deliberately typed as [EventPattern.DrawCardsEvent] rather than the general
 * [EventPattern], so the announcement-only contract above is a compile error to violate rather
 * than a runtime surprise. The per-card [EventPattern.DrawEvent] does not terminate for this
 * type: modifying a draw count without drawing a card leaves the game state unchanged, so the
 * draw loop would re-check, re-match and re-apply forever. Use [ReplaceDrawWith] for a
 * genuinely per-card replacement.
 *
 * Examples:
 * - Quantum Riddler ("As long as you have one or fewer cards in hand, if you would draw
 *   one or more cards, you draw that many cards plus one instead"):
 *     `ModifyDrawAmount(modifier = 1,
 *                       restrictions = listOf(Conditions.CardsInHandAtMost(1)),
 *                       appliesTo = DrawCardsEvent(player = Player.You))`
 * - Vnwxt, Verbose Host ("Max speed — If you would draw a card, draw two cards instead"):
 *     `ModifyDrawAmount(multiplier = 2,
 *                       restrictions = listOf(Conditions.YouHaveMaxSpeed),
 *                       appliesTo = DrawCardsEvent(player = Player.You))`
 *
 * @param multiplier Factor the announced draw count is multiplied by. `2` is the "draw twice
 *        that many instead" wording; the default `1` leaves the count alone.
 * @param modifier Flat amount added after multiplying. Negative values reduce the draw
 *        (clamped to ≥ 0 by the caller).
 * @param restrictions Additional [Condition]s gating when the modification applies. Evaluated
 *        against the drawing player as controller; ALL must hold.
 * @param appliesTo Which announced draws are affected — the drawing player relative to the
 *        source's controller, and the threshold count.
 */
@SerialName("ModifyDrawAmount")
@Serializable
data class ModifyDrawAmount(
    val modifier: Int = 0,
    val multiplier: Int = 1,
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern.DrawCardsEvent = EventPattern.DrawCardsEvent()
) : ReplacementEffect {
    override val description: String = buildString {
        append(restrictedLead())
        append(appliesTo.description)
        // Pick the natural English for each shape rather than spelling out the formula.
        append(
            when {
                multiplier != 1 && modifier != 0 ->
                    ", they draw that many cards times $multiplier plus $modifier instead"
                multiplier == 2 -> ", they draw twice that many cards instead"
                multiplier != 1 -> ", they draw that many cards times $multiplier instead"
                else -> ", they draw that many cards plus $modifier instead"
            }
        )
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * Modify how many cards a player mills, scries or surveils, or how many times they copy a spell —
 * "mill that many cards plus four instead", "they mill twice that many cards instead", "scry that
 * many cards plus one instead", "look at an additional two cards each time you surveil", "copy it
 * that many times plus an additional time". Affine, like [ModifyDrawAmount]: the announced count C
 * becomes `C * multiplier + modifier`; a negative [modifier] reduces it (clamped to ≥ 0 by the
 * caller). One type across these keyword actions rather than one per action, like
 * [ModifyKeywordAction]: [appliesTo] says which action and whose —
 *
 *  - [EventPattern.MillEvent] — mill (CR 701.17). Applied at the mill announcement: the mill
 *    pipeline's gather and the mill cost atom.
 *  - [EventPattern.ScryEvent] — scry (CR 701.22). Applied at the scry pipeline's gather, so the
 *    bigger look carries through to the top/bottom choice and the `ScriedEvent` count.
 *  - [EventPattern.SurveilEvent] — surveil (CR 701.25). Applied at the surveil pipeline's gather,
 *    so the extra cards are part of what is surveiled (CR 701.25b): each may go to the graveyard or
 *    back on top, and the `SurveiledEvent` count includes them.
 *  - [EventPattern.SpellCopiedEvent] — copying a spell (CR 707.10). Applied once per copy
 *    instruction, at every spell-copy site (copy target spell, storm / conspire / casualty and
 *    "copy the next spell" riders, copy-each-target, copy-for-each-other-target, chain copies),
 *    before any copy is put on the stack; its `spellFilter` is matched against the spell being
 *    copied and `player` against the copier. Each added copy may be given new targets. A card
 *    that is copied and then cast (CR 707.12) is not a spell copy and is not resized.
 *
 * Each pattern's `player` gates whose action is affected relative to the source's controller
 * (`Player.You` / `Player.EachOpponent` / `Player.Each`). Applied once per instruction, so a
 * paused-and-resumed pipeline never double-modifies; a count of 0 is no event (CR 701.22b /
 * 701.25c) and is never modified. Multiple instances each apply once (CR 616.1): instances that
 * commute (two "+N"s, two doublers) apply without a question; when the order changes the result (a
 * doubler next to a "+4": 2 → 12 or 8) the acting player chooses it. [restrictions] are additional
 * [Condition]s evaluated against the acting player as controller; ALL must hold.
 *
 * Why not [ModifyDrawAmount]: a draw is not a keyword action and has its own announcement site
 * (`DrawReplacementDispatcher`), with "N or more" draw gating these actions don't have.
 *
 * Examples — The Water Crystal: `ModifyKeywordActionAmount(MillEvent(Player.EachOpponent), 4)`;
 * Bruvac the Grandiloquent: `ModifyKeywordActionAmount(MillEvent(Player.EachOpponent), multiplier = 2)`;
 * Kenessos, Priest of Thassa: `ModifyKeywordActionAmount(ScryEvent(), 1)`; Enhanced Surveillance:
 * `ModifyKeywordActionAmount(SurveilEvent(), 2)`; Twinning Staff:
 * `ModifyKeywordActionAmount(SpellCopiedEvent(), 1)`.
 *
 * @param modifier Flat amount added after multiplying.
 * @param multiplier Factor the announced count is multiplied by — `2` is "twice that many"; the
 *        default `1` leaves it alone. At least 1, and exactly 1 for [EventPattern.SpellCopiedEvent]
 *        (the spell-copy sites never pause to ask for a replacement order, so copy replacements stay
 *        additive and always commute).
 */
@SerialName("ModifyKeywordActionAmount")
@Serializable
data class ModifyKeywordActionAmount(
    override val appliesTo: EventPattern.KeywordActionCountEvent,
    val modifier: Int = 0,
    val multiplier: Int = 1,
    override val restrictions: List<Condition> = emptyList()
) : ReplacementEffect {
    init {
        require(multiplier >= 1) { "ModifyKeywordActionAmount multiplier must be at least 1, was $multiplier" }
        // Spell-copy sites can't stop to ask for a replacement order; additive copy replacements
        // always commute, so keeping copies additive means there is never an order to choose.
        require(multiplier == 1 || appliesTo !is EventPattern.SpellCopiedEvent) {
            "ModifyKeywordActionAmount on SpellCopiedEvent is additive only (multiplier must be 1)"
        }
    }

    override val description: String = buildString {
        append(restrictedLead())
        if (appliesTo is EventPattern.SpellCopiedEvent) {
            val filterDesc = appliesTo.spellFilter.description
            val spell = if (filterDesc == "card" || filterDesc.isBlank()) "a spell" else "a $filterDesc spell"
            append("${appliesTo.player.description} would copy $spell one or more times, instead copy it that many times plus ")
            append(if (modifier == 1) "an additional time" else "$modifier additional times")
            return@buildString
        }
        append(
            when (appliesTo) {
                // Printed as "If an opponent would mill…" (Bruvac, The Water Crystal), not "each opponent".
                is EventPattern.MillEvent -> when (appliesTo.player) {
                    Player.EachOpponent -> "an opponent"
                    Player.Each -> "a player"
                    else -> appliesTo.player.description
                } + " would mill one or more cards"
                else -> appliesTo.description
            }
        )
        val verb = when (appliesTo) {
            is EventPattern.MillEvent -> "mill"
            is EventPattern.ScryEvent -> "scry"
            is EventPattern.SurveilEvent -> "surveil"
            is EventPattern.SpellCopiedEvent -> "copy"
        }
        // Pick the natural English for each shape rather than spelling out the formula.
        append(
            when {
                multiplier == 1 -> ", they $verb that many cards plus $modifier instead"
                modifier != 0 -> ", they $verb that many cards times $multiplier plus $modifier instead"
                multiplier == 2 -> ", they $verb twice that many cards instead"
                else -> ", they $verb that many cards times $multiplier instead"
            }
        )
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * Replace drawing with another effect.
 * Example: Underrealm Lich (look at 3, put 1 in hand, rest in graveyard)
 */
@SerialName("ReplaceDrawWith")
@Serializable
data class ReplaceDrawWith(
    val replacementEffect: Effect,
    override val optional: Boolean = false,
    override val appliesTo: EventPattern = EventPattern.DrawEvent(),
    override val restrictions: List<Condition> = emptyList()
) : ReplacementEffect {
    override val description: String = buildString {
        append("If ${appliesTo.description}")
        if (restrictions.isNotEmpty()) {
            append(" while ${restrictionText()}")
        }
        append(", ")
        if (optional) append("you may ")
        if (replacementEffect == Effects.Nothing) append("skip that draw instead")
        else append("instead ${replacementEffect.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newEffect = replacementEffect.applyTextReplacement(replacer)
        return rewriteMatch(appliesTo, replacer, payloadChanged = newEffect !== replacementEffect) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions, replacementEffect = newEffect)
        }
    }
}

/**
 * Insert an extra effect *in front of* a keyword action (CR 614). Replaces "[a permanent matching
 * [appliesTo]'s filter] <acts>" with "[prefixEffect] happens, then that permanent <acts>".
 *
 * This is the printed "If a permanent you control would X, instead <something>, then that permanent
 * Xs" shape. It is one type across keyword actions rather than one per action, because the printed
 * cards differ only in *which* action and *what* the prefix is — [appliesTo] carries the action
 * (and its subject filter), [prefixEffect] carries the rest:
 *
 *  - Twists and Turns — `ModifyKeywordAction(Effects.Scry(1), ExploredEvent(Creature.youControl()))`
 *    "If a creature you control would explore, instead you scry 1, then that creature explores."
 *  - Leader, Super-Genius — `ModifyKeywordAction(Effects.DrawCards(1), ConnivedEvent(Creature.youControl()))`
 *    "If a creature you control would connive, instead you draw a card, then that creature connives."
 *
 * Supported [appliesTo] patterns: [EventPattern.ExploredEvent] (CR 701.44) and
 * [EventPattern.ConnivedEvent] (CR 701.50). Any other pattern never matches — the two executors
 * below are the only consumers.
 *
 * Modeled on [ReplaceDrawWith]: like draw replacement, neither explore nor connive is
 * dispatched as a generic replaceable event, so `ExploreEffectExecutor` / `ConniveEffectExecutor`
 * consult this directly at action time. On a match the executor re-issues the action as
 * `Composite([prefixEffect], <action>(sameCreature, replacementsApplied = true))`, reusing the
 * composite executor's pause-sequencing so a prefix that pauses (Scry's top/bottom decision) or the
 * action's own decision (connive's discard) resolves fully and in the printed order. The
 * `replacementsApplied` flag is what stops a replacement from applying to its own re-issue
 * (CR 614.5).
 *
 * [appliesTo]'s filter scopes *which* actions are modified and is evaluated with the replacement
 * source's controller as "you", so "a creature you control would connive" only fires for that
 * player's creatures. Note the [prefixEffect] itself runs in the *replaced action's* context, not a
 * fresh one rooted at this source — with the usual "creature you control" filter those controllers
 * are the same player, but an opponent's effect that makes your creature connive would run the
 * prefix as the opponent. Pre-existing behavior inherited from the explore case; no printed card
 * in either set distinguishes them today.
 */
@SerialName("ModifyKeywordAction")
@Serializable
data class ModifyKeywordAction(
    val prefixEffect: Effect,
    override val appliesTo: EventPattern
) : ReplacementEffect {
    // The verb comes from the action, so both printed cards read the way they are printed:
    // "…then it explores" / "…then it connives", not a generic "then it does".
    override val description: String =
        "If ${appliesTo.description}, first ${prefixEffect.description}, then it " +
            when (appliesTo) {
                is EventPattern.ExploredEvent -> "explores"
                is EventPattern.ConnivedEvent -> "connives"
                else -> "does so"
            }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newPrefix = prefixEffect.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newPrefix !== prefixEffect)
            copy(appliesTo = newAppliesTo, prefixEffect = newPrefix)
        else this
    }
}

/**
 * Shrink a library search to the top [topCount] cards of the library (CR 701.23f) — "If an opponent
 * would search a library, that player searches the top four cards of that library instead."
 *
 *  - Aven Mindcensor — `LimitLibrarySearch(EventPattern.SearchLibraryEvent(Player.EachOpponent), topCount = 4)`
 *
 * [appliesTo]'s `player` is the *searcher*, matched relative to the source's (projected) controller
 * (`Player.You` / `Player.EachOpponent` / `Player.Each`), and the limit applies to every library that
 * player searches — their own or another player's (Cranial Extraction cast by an opponent). Only the
 * library portion of the search shrinks: "search your graveyard, hand, and library" still sees the
 * whole graveyard and hand. The search is still a search (CR 701.23f): its "then shuffle" shuffles
 * the whole library and "whenever a player searches their library" triggers fire. The top N are
 * fixed once, when the search starts — finding one card doesn't bring the next card into it. A
 * "look at the top N" is not a search and is never limited. Several instances don't stack: the
 * smallest [topCount] wins.
 *
 * Why not [ModifyKeywordActionAmount]: it resizes a count the action announces, and a search
 * announces none — it looks through the whole zone. Why not [ReplaceKeywordAction]: that replaces
 * the action outright with another effect, while the search still happens here, over less of the
 * library.
 */
@SerialName("LimitLibrarySearch")
@Serializable
data class LimitLibrarySearch(
    override val appliesTo: EventPattern.SearchLibraryEvent,
    val topCount: Int,
    override val restrictions: List<Condition> = emptyList()
) : ReplacementEffect {
    init {
        require(topCount >= 0) { "LimitLibrarySearch.topCount must be non-negative, was $topCount" }
    }

    override val description: String = buildString {
        val who = when (appliesTo.player) {
            Player.EachOpponent -> "an opponent"
            Player.You -> "you"
            else -> "a player"
        }
        val verb = if (who == "you") "search" else "searches"
        val subject = if (who == "you") "you" else "that player"
        append("If $who would search a library, $subject $verb the top ${numberWord(topCount)} cards of that library instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }

    private fun numberWord(n: Int): String = when (n) {
        1 -> "one"; 2 -> "two"; 3 -> "three"; 4 -> "four"; 5 -> "five"; 6 -> "six"; 7 -> "seven"
        else -> n.toString()
    }
}

/**
 * Perform a keyword action (CR 701) [times] times instead of once (CR 614.1a) — "If you would
 * proliferate, proliferate twice instead." The sibling of [ModifyKeywordAction]: that one puts an
 * extra effect in front of the action, this one repeats the action itself.
 *
 *  - Tekuthal, Inquiry Dominus — `RepeatKeywordAction(appliesTo = EventPattern.ProliferatedEvent())`
 *
 * Supported [appliesTo] patterns: [EventPattern.ProliferatedEvent] (CR 701.34), whose `player` is
 * matched against the replacement source's controller as "you". Any other pattern never matches.
 * Only the untargeted form of proliferate is proliferating — the targeted "another counter of each
 * kind on target …" form (Powerful Broker) is not, and is never repeated.
 *
 * Each repetition is a complete proliferate of its own: the recipients are chosen again, after the
 * previous one has placed its counters (so a permanent that just got its first counter is now
 * eligible), and each emits its own "you proliferated" event, so "whenever you proliferate"
 * triggers once per repetition. Several applicable instances multiply — two Tekuthals make one
 * proliferate into four, the second replacement applying to each of the two proliferates the
 * first one produced.
 */
@SerialName("RepeatKeywordAction")
@Serializable
data class RepeatKeywordAction(
    val times: Int = 2,
    override val appliesTo: EventPattern
) : ReplacementEffect {
    init {
        require(times >= 2) { "RepeatKeywordAction.times must be at least 2, was $times" }
    }

    override val description: String
        get() {
            val count = when (times) {
                2 -> "twice"
                3 -> "three times"
                else -> "$times times"
            }
            return when (val pattern = appliesTo) {
                is EventPattern.ProliferatedEvent ->
                    "If ${pattern.player.description} would proliferate, proliferate $count instead"
                else -> "If ${appliesTo.description}, it happens $count instead"
            }
        }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * Perform [replacementEffect] instead of a keyword action (CR 614.1a) — "If you would learn, you
 * may instead return this card to the battlefield." The third member of the keyword-action family:
 * [ModifyKeywordAction] puts an effect *in front of* the action, [RepeatKeywordAction] repeats it,
 * and this one replaces it outright, so the action doesn't happen at all.
 *
 *  - Retriever Phoenix — `ReplaceKeywordAction(Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self),
 *    EventPattern.LearnEvent(), optional = true, activeZones = setOf(Zone.GRAVEYARD))`
 *
 * Why not [ReplaceDrawWith]: a draw has its own per-card replacement pipeline (announcement,
 * remaining draws, the draw step's first card); a keyword action is one instruction, consulted by
 * its own executor at action time like the other two members of the family.
 *
 * Supported [appliesTo] patterns: [EventPattern.LearnEvent] (CR 701.48), whose `player` is matched
 * with the replacement source's controller as "you" (its owner, for a card in a graveyard). Any
 * other pattern never matches.
 *
 * [replacementEffect] runs with the replacement's *source* as its source and that source's
 * controller as its controller — so `EffectTarget.Self` is the card that printed the replacement,
 * not the spell or ability that said "learn". When several apply, they are offered one at a time
 * (mandatory ones first); the first one applied replaces the action, and the rest no longer have
 * an action to replace. Declining every optional one performs the action as printed.
 *
 * @property optional Printed "you may instead" — the source's controller answers yes or no.
 * @property activeZones Where the source must be for the replacement to function (CR 113.6) —
 *   `{GRAVEYARD}` for "As long as this card is in your graveyard, …".
 */
@SerialName("ReplaceKeywordAction")
@Serializable
data class ReplaceKeywordAction(
    val replacementEffect: Effect,
    override val appliesTo: EventPattern,
    override val optional: Boolean = false,
    override val activeZones: Set<Zone> = setOf(Zone.BATTLEFIELD)
) : ReplacementEffect {
    override val description: String = buildString {
        append("If ${appliesTo.description}, ")
        if (optional) append("you may ")
        append("instead ${replacementEffect.description.replaceFirstChar { it.lowercase() }}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newEffect = replacementEffect.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newEffect !== replacementEffect)
            copy(appliesTo = newAppliesTo, replacementEffect = newEffect)
        else this
    }
}

/**
 * Prevent drawing (with optional replacement).
 * Example: Spirit of the Labyrinth (second draw), Narset Parter of Veils
 */
@SerialName("PreventDraw")
@Serializable
data class PreventDraw(
    override val appliesTo: EventPattern = EventPattern.DrawEvent()
) : ReplacementEffect {
    override val description: String =
        "If ${appliesTo.description}, that draw doesn't happen"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

// =============================================================================
// Life Replacement Effects
// =============================================================================

/** Replace a life-gain event with an effect, without gaining life or using the stack. */
@SerialName("ReplaceLifeGainWith")
@Serializable
data class ReplaceLifeGainWith(
    val replacementEffect: Effect,
    override val appliesTo: EventPattern.LifeGainEvent = EventPattern.LifeGainEvent(),
    override val restrictions: List<Condition> = emptyList()
) : ReplacementEffect {
    override val description: String = "If ${appliesTo.description}, instead ${replacementEffect.description}"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newEffect = replacementEffect.applyTextReplacement(replacer)
        return rewriteMatch(appliesTo, replacer, payloadChanged = newEffect !== replacementEffect) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions, replacementEffect = newEffect)
        }
    }

    companion object {
        const val AMOUNT = "replacementLifeGainAmount"
    }
}

/**
 * Prevent life gain — "players can't gain life" (Erebos, Gríma Wormtongue) or "if a player would gain
 * life, that player gains no life instead" (Sulfuric Vortex).
 *
 * Alone, both stop every gain alike. They differ where a player *chooses* to gain life: a player who
 * can't gain life can't be named to gain it to pay a cost (CR 119.7), while one whose gain is merely
 * replaced still can (Invigorate ruling, 2020-08-07). They also differ beside another replacement of the
 * gain: a prohibition leaves it nothing to replace, while the player orders the two replacements (CR 616.1).
 *
 * It covers every gain of its players whatever the cause: a "gains no life instead" scoped by
 * [LifeChangeCause] is `ModifyLifeGain(multiplier = 0, appliesTo = …)`.
 *
 * @property replacesOnly True for the "gains no life instead" replacement wording (Sulfuric Vortex);
 *           false (the default) for a "can't gain life" prohibition
 */
@SerialName("PreventLifeGain")
@Serializable
data class PreventLifeGain(
    override val appliesTo: EventPattern = EventPattern.LifeGainEvent(),
    val replacesOnly: Boolean = false
) : ReplacementEffect {
    init {
        require((appliesTo as? EventPattern.LifeGainEvent)?.cause in setOf(null, LifeChangeCause.Any)) {
            "PreventLifeGain ignores the cause of a gain; use ModifyLifeGain(multiplier = 0) for a cause-scoped one"
        }
    }

    override val description: String =
        "If ${appliesTo.description}, that player gains no life instead"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * Damage can't be prevented.
 * Example: Sunspine Lynx, Leyline of Punishment
 *
 * While a permanent with this replacement effect is on the battlefield,
 * all damage is treated as though it can't be prevented (protection,
 * prevention shields, etc. are ignored).
 */
@SerialName("DamageCantBePrevented")
@Serializable
data class DamageCantBePrevented(
    override val appliesTo: EventPattern = EventPattern.DamageEvent()
) : ReplacementEffect {
    override val description: String = "Damage can't be prevented"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * Modify life gain amount. Combines multiplicative and additive modifications:
 * `newAmount = (originalAmount * multiplier) + modifier`, clamped to ≥ 0.
 *
 * Examples:
 * - Alhammarret's Archive — double life gain: `ModifyLifeGain(multiplier = 2)`
 * - Leyline of Hope — "you gain that much life plus 1 instead":
 *     `ModifyLifeGain(modifier = 1, appliesTo = LifeGainEvent(player = Player.You))`
 *
 * @param multiplier Multiplicative factor applied first (default 2 to preserve the
 *        historical Alhammarret's Archive default).
 * @param modifier Flat amount added after multiplication (default 0 = unchanged).
 */
@SerialName("ModifyLifeGain")
@Serializable
data class ModifyLifeGain(
    val multiplier: Int = 2,
    val modifier: Int = 0,
    override val appliesTo: EventPattern = EventPattern.LifeGainEvent(),
    /**
     * Additional [Condition]s gating when this modification applies, evaluated against the
     * gaining player as controller; ALL must hold. Used by Phial of Galadriel
     * (`restrictions = listOf(Conditions.LifeAtMost(5))` — "while you have 5 or less life").
     */
    override val restrictions: List<Condition> = emptyList()
) : ReplacementEffect {
    override val description: String = buildString {
        append(restrictedLead())
        append(appliesTo.description)
        append(", gain ")
        when {
            multiplier == 0 && modifier == 0 -> append("no life")
            multiplier == 1 && modifier > 0 -> append("that much life plus $modifier")
            multiplier == 1 && modifier < 0 -> append("${-modifier} less life")
            multiplier != 1 && modifier == 0 -> when (multiplier) {
                2 -> append("twice that much life")
                else -> append("$multiplier times that much life")
            }
            else -> {
                when (multiplier) {
                    2 -> append("twice that much life")
                    else -> append("$multiplier times that much life")
                }
                if (modifier > 0) append(" plus $modifier") else append(" minus ${-modifier}")
            }
        }
        append(" instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * Modify life loss amount. Combines multiplicative and additive modifications:
 * `newAmount = (originalAmount * multiplier) + modifier`, clamped to ≥ 0.
 *
 * Per the printed reminder text "(Damage causes loss of life.)" on Bloodletter of
 * Aclazotz, this replacement applies to life loss caused by damage as well as direct
 * life-loss effects. Lifelink and other damage-based triggers still see the original
 * damage amount — only the life total reduction is modified.
 *
 * The [restrictions] list lets cards layer arbitrary additional gates (e.g., "during
 * your turn", "while you control a Vampire") onto the replacement; the engine
 * evaluates each entry with the source permanent's controller as the [Condition]
 * context and only applies the modification when *all* restrictions hold.
 *
 * Examples:
 * - Bloodletter of Aclazotz (loses twice as much during your turn):
 *     `ModifyLifeLoss(multiplier = 2, restrictions = listOf(IsYourTurn),
 *                    appliesTo = LifeLossEvent(player = Player.EachOpponent))`
 * - "Each opponent loses an additional 1 life":
 *     `ModifyLifeLoss(modifier = 1, appliesTo = LifeLossEvent(player = Player.EachOpponent))`
 * - "If you would lose life, you lose 1 less life instead" (with floor at 0):
 *     `ModifyLifeLoss(modifier = -1, appliesTo = LifeLossEvent(player = Player.You))`
 *
 * @param multiplier Multiplicative factor applied first (default 1 = unchanged).
 * @param modifier Flat amount added after multiplication (default 0 = unchanged).
 * @param restrictions Additional [Condition]s gating when this replacement applies.
 *        Evaluated against the player the event affects; ALL must hold.
 */
@SerialName("ModifyLifeLoss")
@Serializable
data class ModifyLifeLoss(
    val multiplier: Int = 1,
    val modifier: Int = 0,
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern = EventPattern.LifeLossEvent()
) : ReplacementEffect {
    override val description: String = buildString {
        append(restrictedLead())
        append(appliesTo.description)
        append(", they lose ")
        when {
            multiplier == 0 && modifier == 0 -> append("no life")
            multiplier == 1 && modifier > 0 -> append("that much life plus $modifier")
            multiplier == 1 && modifier < 0 -> append("${-modifier} less life")
            multiplier != 1 && modifier == 0 -> when (multiplier) {
                2 -> append("twice that much life")
                else -> append("$multiplier times that much life")
            }
            else -> {
                when (multiplier) {
                    2 -> append("twice that much life")
                    else -> append("$multiplier times that much life")
                }
                if (modifier > 0) append(" plus $modifier") else append(" minus ${-modifier}")
            }
        }
        append(" instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * Floor the resulting life total when a player would lose life from damage.
 *
 * If a damage event would reduce the [appliesTo]-matching player's life total below
 * [floor], the life-loss amount is capped so the resulting life total equals [floor].
 * Damage that would not breach the floor is unchanged. The damage event itself still
 * fires at the original amount — only the life-total reduction is capped — so
 * lifelink, damage-dealt triggers, and abilities that key off the dealt damage still
 * see the full amount, matching the printed ruling on Ali from Cairo: "the full
 * damage is dealt (and abilities that trigger on damage being dealt still trigger),
 * but the full loss of life is not applied."
 *
 * Scope: damage-as-life-loss (CR 120.3a) only. Direct life-loss effects (pay-life
 * costs, Drain Life, Greed) are deliberately unaffected — the engine wires this
 * replacement only at the damage-pipeline call sites; `LoseLifeExecutor` skips it,
 * matching the ruling "This effect does not apply to effects which reduce your life
 * without doing damage."
 *
 * Multiple instances pick the strictest floor (highest resulting life total).
 *
 * Examples:
 * - Ali from Cairo ("Damage that would reduce your life total to less than 1
 *   reduces it to 1 instead"):
 *     `LifeLossFloor(floor = 1, appliesTo = LifeLossEvent(Player.You))`
 * - Worship ("If you control a creature, damage that would reduce your life total
 *   to less than 1 reduces it to 1 instead"):
 *     `LifeLossFloor(floor = 1, restrictions = listOf(Conditions.YouControl(GameObjectFilter.Creature)),
 *                    appliesTo = LifeLossEvent(Player.You))`
 *
 * @param floor Minimum resulting life total (default 1).
 * @param restrictions Additional [Condition]s gating when this floor applies.
 *        Evaluated against the player the event affects; ALL must hold.
 * @param appliesTo Life-loss event filter (which player is protected).
 */
@SerialName("LifeLossFloor")
@Serializable
data class LifeLossFloor(
    val floor: Int = 1,
    val dynamicFloor: com.wingedsheep.sdk.scripting.values.DynamicAmount? = null,
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern = EventPattern.LifeLossEvent()
) : ReplacementEffect {
    override val description: String = buildString {
        append(restrictedLead("damage"))
        append(" that would reduce ")
        when ((appliesTo as? EventPattern.LifeLossEvent)?.player) {
            Player.You -> append("your")
            Player.EachOpponent -> append("an opponent's")
            else -> append("a player's")
        }
        append(" life total to less than $floor reduces it to $floor instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newFloor = dynamicFloor?.applyTextReplacement(replacer)
        return rewriteMatch(appliesTo, replacer, payloadChanged = newFloor !== dynamicFloor) { event, conditions ->
            copy(dynamicFloor = newFloor, appliesTo = event, restrictions = conditions)
        }
    }
}

/**
 * "If your life total would be reduced to 0 or less, instead …" — the replaced reduction runs [instead] (Enduring Angel).
 *
 * Replaces **every** reduction of a matching player's life total that would leave it at 0 or less:
 * damage (combat and noncombat, CR 120.3a), "loses N life" effects, life payments, and effects that
 * set or exchange a life total (CR 119.5 — setting a life total lower is a loss of life). The whole
 * reduction is replaced: the life total doesn't change, and [instead] runs in its place as part of
 * the same replacement — no stack, no priority, before state-based actions — with this permanent as
 * its source and its controller as "you". The damage itself is still dealt, so lifelink and
 * damage-dealt triggers see it in full. Simultaneous reductions (several attackers' combat damage)
 * are one event: once it has applied, the rest of that event's reductions of the same player are
 * absorbed too, and [instead] runs once.
 *
 * Enduring Angel: `ReplaceLifeReductionToZero(instead = IfYouDo(Transform(Self), SetLifeTotal(3),
 * otherwise = SetLifeTotal(3) then LoseGame, successCriterion = Transformed))`.
 *
 * Why not an existing type: [LifeLossFloor] caps only damage-caused loss and writes a number — it
 * can't run an effect or see payments and set-life effects; [ModifyLifeLoss] scales an amount that
 * still happens. Neither has a threshold on the *resulting* life total.
 *
 * @param instead What happens in place of the reduction.
 * @param restrictions Additional [Condition]s gating when this applies, evaluated against the
 *        source's controller; ALL must hold.
 * @param appliesTo Life-loss event filter (whose life total is protected; default "your").
 */
@SerialName("ReplaceLifeReductionToZero")
@Serializable
data class ReplaceLifeReductionToZero(
    val instead: Effect,
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern = EventPattern.LifeLossEvent(Player.You)
) : ReplacementEffect {
    override val description: String = buildString {
        append("If ")
        when ((appliesTo as? EventPattern.LifeLossEvent)?.player) {
            Player.You -> append("your")
            Player.EachOpponent -> append("an opponent's")
            else -> append("a player's")
        }
        append(" life total would be reduced to 0 or less, instead ")
        append(instead.description.replaceFirstChar { it.lowercase() })
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newInstead = instead.applyTextReplacement(replacer)
        return rewriteMatch(appliesTo, replacer, payloadChanged = newInstead !== instead) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions, instead = newInstead)
        }
    }
}

/**
 * Floor the loyalty a planeswalker keeps when damage would remove its loyalty counters (CR 120.3c,
 * CR 306.8): if damage matching [appliesTo] would leave the planeswalker with fewer than [floor]
 * loyalty counters, only enough counters are removed to leave [floor] (none, if it already has
 * [floor] or fewer). The planeswalker counterpart of [LifeLossFloor].
 *
 * Like [LifeLossFloor], this replaces only the *result* of the damage: the damage itself is still
 * dealt in full, so lifelink, "deals damage" triggers and excess damage (CR 120.4a) still see the
 * whole amount — Deification's ruling: "all damage is still dealt to the affected planeswalkers,
 * and any additional effects of that damage will still happen."
 *
 * Why not an existing type: [LifeLossFloor] floors a *player's life total* and keys off a
 * [EventPattern.LifeLossEvent], which never sees a planeswalker; [PreventDamagePerCounter] spends
 * counters to *prevent* damage, which this must not do.
 *
 * [restrictions] are evaluated against this effect's source and its controller ("As long as you
 * control a creature"). Multiple instances pick the strictest floor.
 *
 * Example — Deification ("As long as you control a creature, if damage dealt to a planeswalker you
 * control of the chosen type would result in all loyalty counters on it being removed, instead all
 * but one of those counters are removed"):
 *   `LoyaltyDamageFloor(floor = 1, restrictions = listOf(Conditions.YouControl(GameObjectFilter.Creature)),
 *      appliesTo = DamageEvent(recipient = Recipient.Object(planeswalker you control of the chosen type)))`
 */
@SerialName("LoyaltyDamageFloor")
@Serializable
data class LoyaltyDamageFloor(
    val floor: Int = 1,
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern.DamageEvent
) : ReplacementEffect {
    override val description: String = buildString {
        val restrictionDesc = restrictionText()
        if (restrictionDesc.isNotEmpty()) append("As long as $restrictionDesc, if ") else append("If ")
        val counters = if (floor == 1) "loyalty counter" else "loyalty counters"
        append("damage dealt to ${appliesTo.recipient.description} would leave it with fewer than $floor $counters, ")
        append("instead only enough counters are removed to leave $floor")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * Life loss of one [origin] becomes life gain: "You gain life rather than lose life from radiation"
 * (Strong, the Brutish Thespian). The [appliesTo]-matching player gains that much life instead of
 * losing it; the gain is an ordinary life-gain event, so life-gain modifiers, "can't gain life" and
 * "whenever you gain life" triggers all see it. Anything else the losing effect does still happens
 * (radiation still removes its rad counters).
 *
 * When `ModifyLifeLoss` replacements also apply, the affected player orders them (CR 616.1) and
 * the engine takes the order that gains the most life: every increase applies before the
 * conversion, and every reduction is left with no loss to modify.
 *
 * Scope: non-damage life loss from a `LoseLife` effect of the given [origin]
 * (`LifeLossOrigin.RADIATION` is the inherent radiation trigger's). Damage-caused loss and life
 * payments are never converted.
 */
@SerialName("GainLifeInsteadOfLosingLife")
@Serializable
data class GainLifeInsteadOfLosingLife(
    val origin: com.wingedsheep.sdk.scripting.effects.LifeLossOrigin,
    override val restrictions: List<Condition> = emptyList(),
    override val appliesTo: EventPattern = EventPattern.LifeLossEvent(Player.You)
) : ReplacementEffect {
    override val description: String = buildString {
        val who = when ((appliesTo as? EventPattern.LifeLossEvent)?.player) {
            Player.You -> "you gain"
            Player.EachOpponent -> "each opponent gains"
            else -> "each player gains"
        }
        append(restrictedLead(who))
        append(" life rather than lose life")
        if (origin == com.wingedsheep.sdk.scripting.effects.LifeLossOrigin.RADIATION) append(" from radiation")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect =
        rewriteMatch(appliesTo, replacer) { event, conditions ->
            copy(appliesTo = event, restrictions = conditions)
        }
}

/**
 * A life *payment* becomes an exile of that many cards off the top of the payer's library, so long
 * as the library is deep enough to cover it. Ashiok, Wicked Manipulator: "If you would pay life
 * while your library has at least that many cards in it, exile that many cards from the top of your
 * library instead."
 *
 * Applies only to [EventPattern.LifePaymentEvent] — life spent on a cost (CR 118.8). Damage and
 * "you lose N life" effects are life *loss*, not payment, and are untouched; that is exactly the
 * card's reminder text ("Damage and unpayable costs still cause you to lose life").
 *
 * Three consequences of it being a mandatory replacement, all per the printed rulings:
 * - **Not optional, not splittable.** With the library deep enough, every point is exiled instead;
 *   the payer cannot choose to pay some in life and some in cards.
 * - **Shallow library falls through.** With fewer cards in the library than the payment, the
 *   replacement simply doesn't apply and life is paid normally — this is a condition on the
 *   replacement, not a choice.
 * - **It doesn't raise what you can pay.** CR 118.5 still requires a life total at least equal to
 *   the payment, so cost legality is unchanged; only how the payment is made changes.
 *
 * @param appliesTo Which player's life payments are replaced (default: the source's controller).
 */
@SerialName("ReplaceLifePaymentWithLibraryExile")
@Serializable
data class ReplaceLifePaymentWithLibraryExile(
    override val appliesTo: EventPattern = EventPattern.LifePaymentEvent()
) : ReplacementEffect {
    override val description: String = "If ${appliesTo.description} while " +
        "${(appliesTo as? EventPattern.LifePaymentEvent)?.player?.possessive ?: "their"} library " +
        "has at least that many cards in it, exile that many cards from the top of " +
        "${(appliesTo as? EventPattern.LifePaymentEvent)?.player?.possessive ?: "their"} " +
        "library instead"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

// =============================================================================
// Copy Replacement Effects
// =============================================================================

/**
 * Enter the battlefield as a copy of a card or permanent.
 * Example: Clone ("You may have this creature enter as a copy of any creature on the battlefield")
 * Example: Clever Impersonator ("You may have this creature enter as a copy of any nonland permanent on the battlefield")
 * Example: Superior Spider-Man ("You may have this creature enter as a copy of any creature card in a
 *          graveyard, except his name is Superior Spider-Man and he's a 4/4 Spider Human Hero ... When
 *          you do, exile that card.")
 *
 * When this permanent would enter the battlefield, the controller may choose an object in [copyFromZone]
 * matching [copyFilter]. If they do, the permanent enters as a copy of that object (with the overrides
 * below applied). If they don't (or can't), the permanent enters as itself (typically 0/0 and dies).
 *
 * @param copyFilter Filter for what can be copied. Defaults to creatures only (Clone).
 *                   Use [GameObjectFilter.Companion.NonlandPermanent] for Clever Impersonator.
 * @param copyFromZone Where to look for copy candidates. [Zone.BATTLEFIELD] (default) copies a permanent;
 *                   [Zone.GRAVEYARD] copies a creature *card* from any graveyard (Superior Spider-Man).
 * @param filterByTotalManaSpent When true, only creatures with mana value ≤ total mana spent
 *                                to cast this spell are valid copy targets. Used for Mockingbird.
 * @param additionalSubtypes Subtypes to add to the copy (e.g., "Bird" for Mockingbird; "Spider", "Human",
 *                   "Hero" for Superior Spider-Man — added "in addition to its other types").
 * @param additionalColors Colors unioned onto the copied colors — "it's a 4/4 black Zombie in addition
 *                   to its other colors and types" (Lazotep Convert, the back of Invasion of Amonkhet).
 *                   Rides the same [com.wingedsheep.sdk.scripting.effects.CopyExceptions.addedColors]
 *                   axis every other copy path uses.
 * @param additionalKeywords Keywords to grant to the copy (e.g., FLYING for Mockingbird).
 * @param nameOverride When non-null, the copy keeps this name instead of the copied object's name
 *                   ("except his name is Superior Spider-Man").
 * @param powerOverride When non-null, the copy's base power is set to this value ("he's a 4/4 ...").
 * @param toughnessOverride When non-null, the copy's base toughness is set to this value.
 * @param additionalExileCounters Exile two matching graveyard cards together instead of just the
 *                   copied card. Evaluate the counter count with the other exiled card as source,
 *                   then apply the counters in addition to the copied card's own entry effects.
 * @param exileCopiedCard When true, the copied card is exiled after the copy is applied
 *                   ("When you do, exile that card"). Only meaningful with [copyFromZone] = graveyard.
 * @param tappedIfCopied When true, the permanent enters **tapped** if (and only if) it enters as a
 *                   copy — the "enter tapped as a copy" rider on the land-copy cycle (Vesuva,
 *                   Thespian's Stage, Echoing Deeps). If the copy is declined (or no candidate
 *                   exists) the permanent enters untapped as its printed self.
 * @param entersWithCounters The counter riders the permanent enters with if (and only if)
 *                   it enters as a copy, each checked and placed on its own — the "except it enters with N additional +1/+1 counters on
 *                   it" rider (Altered Ego with [com.wingedsheep.sdk.scripting.values.DynamicAmount.XValue])
 *                   and "except it enters with a shield counter on it if you control that creature"
 *                   (Undercover Operative). See [CopyEntryCounters]. It belongs to the *copy*
 *                   effect, not to a separate [EntersWithCounters]: copying replaces the permanent's
 *                   own copiable text, so a self-targeted enters-with-counters replacement would be
 *                   gone by the time the copy applies. Declining the copy therefore also declines
 *                   the counters, which is the printed ruling ("You can choose not to copy anything.
 *                   … It won't have +1/+1 counters placed on it by its ability."). Several riders
 *                   are several type-conditional clauses: "an additional +1/+1 counter on it if
 *                   it's a creature, … an additional loyalty counter on it if it's a planeswalker"
 *                   (Spark Double) — a creature planeswalker copy gets both.
 * @param duration How long the copy lasts. [Duration.Permanent] (default) is every Clone;
 *                   [Duration.EndOfTurn] is "you may have it become a copy of any creature on the
 *                   battlefield until end of turn" (Cursed Mirror) — at cleanup the permanent reverts
 *                   to its printed self, riders (the granted haste) included.
 *                   [Duration.UntilTurnedFaceDown] is "until this creature is turned face down, it
 *                   becomes a copy of that creature" (Vesuvan Shapeshifter): the copy ends as the
 *                   permanent turns face down, so it is face down as its own card and can be turned
 *                   up for its own morph cost. No other duration is supported.
 * @param copyOf When non-null, the entrant copies **this one object** instead of a candidate its
 *                   controller chooses as it enters — "the next time one or more creatures or
 *                   planeswalkers enter this turn, they enter as copies of the chosen creature"
 *                   (Mystic Reflection). Such a replacement applies to *other* objects entering, so it
 *                   is never a permanent's own printed self-copy: it is granted with
 *                   [com.wingedsheep.sdk.scripting.effects.GrantReplacementEffectEffect] (usually with
 *                   [Duration.NextUse]), which binds the reference to the resolving ability's object
 *                   — a target reference ([EffectTarget.BoundVariable] / [EffectTarget.ContextTarget])
 *                   becomes the [EffectTarget.SpecificEntity] it named. It may also be **printed** on a
 *                   permanent with a source-relative reference, read while that permanent is on the
 *                   battlefield: "Nontoken creatures you control enter as a copy of enchanted
 *                   creature" (Infinite Reflection, [EffectTarget.EnchantedCreature]). The reference is resolved
 *                   as each entrant enters and must be on the battlefield then; a printed one is never
 *                   spent. [appliesTo] then says which entrants it modifies; there is no
 *                   as-enters choice, so `optional` must be false and [copyFilter] is unused
 *                   ([copyFromZone] / [filterByTotalManaSpent] / [exileCopiedCard] are rejected). The copied values
 *                   are the object's as the entrant enters, or as it last existed on the battlefield
 *                   if it has left. Null (default) is the classic Clone: the entrant's own as-enters
 *                   choice.
 * @param condition When non-null, the entrant's own as-enters copy choice is offered only if this
 *                   condition holds as the permanent would enter — evaluated with the entrant as the
 *                   source and its controller as "you" (Protean Raider's "Raid — If you attacked this
 *                   turn, you may have this creature enter as a copy of …", `Conditions.YouAttackedThisTurn`).
 *                   When it doesn't hold the permanent simply enters as its printed self, with none of
 *                   the copy riders. Not allowed with [copyOf] — condition the grant instead.
 * @param conditionalExceptions "except **if** [condition], [exceptions]" clauses — copy exceptions
 *                   that apply only when their condition holds as the permanent enters, evaluated
 *                   like [condition] (the entrant as the source, its controller as "you"). Vizier of
 *                   Many Faces: "except if Vizier of Many Faces was embalmed, the token has no mana
 *                   cost, it's white, and it's a Zombie in addition to its other types"
 *                   (`Conditions.SourceWasEmbalmed`). A holding clause is layered over [exceptions]
 *                   and becomes part of the copy's copiable values (CR 707.9b) like any other
 *                   exception; a failing one changes nothing. Not allowed with [copyOf].
 * @param alsoAsTurnedFaceUp When true, the same copy choice is also made **as the permanent is turned
 *                   face up** — "As this creature enters or is turned face up, you may choose another
 *                   creature on the battlefield. If you do, until this creature is turned face down,
 *                   it becomes a copy of that creature" (Vesuvan Shapeshifter). Like
 *                   [EntersWithChoice.alsoAsTurnedFaceUp], both halves are one replacement effect
 *                   (CR 614.1c / 614.1e): the turn-up choice doesn't use the stack, is made however
 *                   the permanent was turned face up, and the permanent becomes the copy without
 *                   entering — the copied creature's enters abilities don't apply, its "when this is
 *                   turned face up" abilities do. A permanent entering face down chooses nothing until
 *                   it's turned face up. Requires the classic as-enters choice from the battlefield:
 *                   no [copyOf], [condition], [conditionalExceptions], [entersWithCounters],
 *                   [tappedIfCopied], [exileCopiedCard] or [filterByTotalManaSpent].
 */
@SerialName("EntersAsCopy")
@Serializable
data class EntersAsCopy(
    override val optional: Boolean = true,
    val copyFilter: GameObjectFilter = GameObjectFilter.Creature,
    val copyFromZone: Zone = Zone.BATTLEFIELD,
    val filterByTotalManaSpent: Boolean = false,
    val additionalSubtypes: List<String> = emptyList(),
    val additionalColors: Set<Color> = emptySet(),
    val additionalKeywords: List<Keyword> = emptyList(),
    val nameOverride: String? = null,
    val powerOverride: Int? = null,
    val toughnessOverride: Int? = null,
    val exileCopiedCard: Boolean = false,
    val tappedIfCopied: Boolean = false,
    val entersWithCounters: List<CopyEntryCounters> = emptyList(),
    val exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
        com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
    val duration: Duration = Duration.Permanent,
    val copyOf: EffectTarget? = null,
    val condition: Condition? = null,
    val conditionalExceptions: List<ConditionalCopyExceptions> = emptyList(),
    val alsoAsTurnedFaceUp: Boolean = false,
    val additionalExileCounters: CopyEntryCounters? = null,
    /** Reflexive ability when this permanent copies another object. TriggeringEntity is that object. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val whenCopied: Effect? = null,
    /** Granted after copying, outside the copiable values. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val grantedUntilEndOfTurn: List<Keyword> = emptyList(),
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    init {
        require(additionalExileCounters == null ||
            (copyFromZone == Zone.GRAVEYARD && exileCopiedCard && additionalExileCounters.counterType != null)) {
            "An additional card for counters requires exiling the copied graveyard card and a counter type"
        }
        require(!alsoAsTurnedFaceUp || (copyOf == null && condition == null && conditionalExceptions.isEmpty() &&
            entersWithCounters.isEmpty() && !tappedIfCopied && !exileCopiedCard && !filterByTotalManaSpent &&
            copyFromZone == Zone.BATTLEFIELD)) {
            "EntersAsCopy(alsoAsTurnedFaceUp = true) is the classic as-enters choice from the battlefield; " +
                "it can't take copyOf, condition, conditionalExceptions, entersWithCounters, tappedIfCopied, " +
                "exileCopiedCard, filterByTotalManaSpent or another copyFromZone"
        }
        require(copyOf == null || conditionalExceptions.isEmpty()) {
            "EntersAsCopy(copyOf = …) is a granted copy; it has no entrant-relative conditional exceptions"
        }
        require(copyOf == null || condition == null) {
            "EntersAsCopy(copyOf = …) is a granted copy; gate the grant, not the copy, with a condition"
        }
        require(duration == Duration.Permanent || duration == Duration.EndOfTurn ||
            duration == Duration.UntilTurnedFaceDown) {
            "EntersAsCopy supports only Permanent, EndOfTurn or UntilTurnedFaceDown durations, got $duration"
        }
        require(copyOf == null || (!optional && copyFromZone == Zone.BATTLEFIELD &&
            !filterByTotalManaSpent && !exileCopiedCard)) {
            "EntersAsCopy(copyOf = …) copies one bound object: it has no as-enters choice, so it can't be " +
                "optional or set copyFromZone / filterByTotalManaSpent / exileCopiedCard"
        }
    }

    override val priorityGroup: ReplacementPriorityGroup
        get() = ReplacementPriorityGroup.COPY

    override val description: String = run {
        val filterDesc = copyFilter.description
        val where = if (copyFromZone == Zone.GRAVEYARD) "$filterDesc card in a graveyard" else "$filterDesc on the battlefield"
        val subject = if (copyFilter == GameObjectFilter.Land) "this land" else "this creature"
        val tappedWord = if (tappedIfCopied) "tapped " else ""
        val entrants = (appliesTo as? EventPattern.ZoneChangeEvent)?.filter?.description
        val lead = if (additionalExileCounters != null) {
            val verb = if (optional) "you may exile" else "exile"
            "As $subject enters, $verb two $filterDesc cards from graveyards. If you do, it enters " +
                "${tappedWord}as a copy of one of those cards with additional " +
                "${additionalExileCounters.counterType?.printed} counters determined by the other card"
        } else if (copyOf != null) {
            val copied = if (copyOf is EffectTarget.SpecificEntity) "the chosen object" else copyOf.description
            "each ${entrants ?: "permanent"} entering enters ${tappedWord}as a copy of $copied"
        } else if (alsoAsTurnedFaceUp || duration == Duration.UntilTurnedFaceDown) {
            val moment = if (alsoAsTurnedFaceUp) "enters or is turned face up" else "enters"
            val verb = if (optional) "you may choose" else "choose"
            val until = if (duration == Duration.UntilTurnedFaceDown) "until $subject is turned face down, " else ""
            "As $subject $moment, $verb another $filterDesc on the battlefield. If you do, ${until}it becomes a copy of that ${filterDesc.lowercase()}"
        } else if (duration == Duration.EndOfTurn) {
            val who = if (optional) "you may have it" else "it"
            // "Becomes a copy … until end of turn" is printed on non-creatures (Cursed Mirror).
            "As this permanent enters, $who become${if (optional) "" else "s"} a copy of any $where until end of turn"
        } else if (optional) {
            "You may have $subject enter ${tappedWord}as a copy of any $where"
        } else {
            "$subject enters ${tappedWord}as a copy of any $where"
        }
        buildString {
            if (condition != null) append("If ${condition.description}, ")
            append(if (condition != null) lead.replaceFirstChar { it.lowercase() } else lead)
            val exceptions = buildList {
                if (nameOverride != null) add("its name is $nameOverride")
                if (powerOverride != null && toughnessOverride != null) {
                    add("it's $powerOverride/$toughnessOverride")
                }
                if (additionalSubtypes.isNotEmpty() || additionalColors.isNotEmpty()) {
                    val colorWords = additionalColors.joinToString(" ") { it.displayName.lowercase() }
                    val words = listOf(colorWords, additionalSubtypes.joinToString(" ")).filter { it.isNotEmpty() }
                    val what = if (additionalColors.isNotEmpty() && additionalSubtypes.isNotEmpty()) "colors and types"
                        else if (additionalColors.isNotEmpty()) "colors" else "types"
                    add("a ${words.joinToString(" ")} in addition to its other $what")
                }
                if (additionalKeywords.isNotEmpty()) {
                    add("it has ${additionalKeywords.joinToString(", ") { it.name.lowercase() }}")
                }
                entersWithCounters.forEach { add(it.description) }
            }
            val allExceptions = exceptions + this@EntersAsCopy.exceptions.clauses()
            if (allExceptions.isNotEmpty()) append(", except ${allExceptions.joinToString(" and ")}")
            conditionalExceptions.forEach { append(if (allExceptions.isEmpty()) ", except " else ", and ").append(it.description) }
            if (grantedUntilEndOfTurn.isNotEmpty()) {
                append(". If you do, it gains ${grantedUntilEndOfTurn.joinToString(" and ") { it.displayName.lowercase() }} until end of turn")
            }
            if (exileCopiedCard && additionalExileCounters == null) append(". When you do, exile that card")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newExceptions = exceptions.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        val newCopyFilter = copyFilter.applyTextReplacement(replacer)
        val newWhenCopied = whenCopied?.applyTextReplacement(replacer)
        val newConditional = conditionalExceptions.applyTextReplacement(replacer)
        val newAdditionalSubtypes = additionalSubtypes.map(replacer::replaceCreatureType)
        val newAdditionalKeywords = additionalKeywords.replaceWords(replacer)
        val newGranted = grantedUntilEndOfTurn.replaceWords(replacer)
        val newAdditionalColors = additionalColors.replaceColorWords(replacer)
        val newEntersWithCounters = entersWithCounters.applyTextReplacement(replacer)
        val newAdditionalExileCounters = additionalExileCounters?.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newExceptions !== exceptions || newCondition !== condition ||
            newConditional !== conditionalExceptions || newCopyFilter !== copyFilter ||
            newWhenCopied !== whenCopied || newAdditionalSubtypes != additionalSubtypes ||
            newGranted != grantedUntilEndOfTurn || newAdditionalKeywords != additionalKeywords || newAdditionalColors != additionalColors || newEntersWithCounters !== entersWithCounters ||
            newAdditionalExileCounters !== additionalExileCounters)
            copy(appliesTo = newAppliesTo, exceptions = newExceptions, condition = newCondition,
                conditionalExceptions = newConditional, copyFilter = newCopyFilter, whenCopied = newWhenCopied,
                additionalSubtypes = newAdditionalSubtypes, additionalKeywords = newAdditionalKeywords,
                grantedUntilEndOfTurn = newGranted,
                additionalColors = newAdditionalColors,
                entersWithCounters = newEntersWithCounters,
                additionalExileCounters = newAdditionalExileCounters) else this
    }
}

/**
 * One "except **if** [condition], [exceptions]" clause of an [EntersAsCopy] — see
 * [EntersAsCopy.conditionalExceptions]. [condition] is read as the permanent enters, with the
 * entrant as the source ("if Vizier of Many Faces was embalmed").
 */
@Serializable
data class ConditionalCopyExceptions(
    val condition: Condition,
    val exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions,
) : TextReplaceable<ConditionalCopyExceptions> {
    val description: String
        get() {
            // Source-state conditions already read "if this …"; don't double the "if".
            val gate = condition.description.let { if (it.startsWith("if ")) it else "if $it" }
            return "$gate, ${exceptions.clauses().joinToString(" and ")}"
        }

    override fun applyTextReplacement(replacer: TextReplacer): ConditionalCopyExceptions {
        val newCondition = condition.applyTextReplacement(replacer)
        val newExceptions = exceptions.applyTextReplacement(replacer)
        return if (newCondition !== condition || newExceptions !== exceptions)
            copy(condition = newCondition, exceptions = newExceptions) else this
    }
}

/**
 * The counters an [EntersAsCopy] permanent enters with when — and only when — it actually enters as
 * a copy ("except it enters with …").
 *
 * @property count How many counters: `Fixed(1)`, or `DynamicAmount.XValue` for Altered Ego's X.
 *   With a null [counterType] it is the number placed *per counter* the copied object has of each
 *   kind — `Fixed(1)` is "the same number".
 * @property counterType Which counter. Defaults to +1/+1, the "additional +1/+1 counters" rider;
 *   [CounterType.SHIELD] is Undercover Operative's. `null` mirrors the copied object: for every kind
 *   of counter it has as the copy enters, the entrant gets [count] counters of that kind per counter
 *   ("it enters with additional counters on it equal to the same number and kinds of counters the
 *   copied permanent has on it" — Dominion Saboteur; see [sameAsCopied]). Counters aren't copiable
 *   values (CR 707.2), so only this rider carries them over; a copied object that has left the
 *   battlefield has none.
 * @property ifCopiedMatches When non-null, the counters are placed only if the copied object matches
 *   this filter as the permanent enters, read against the entrant's controller — "if you control that
 *   creature" is `GameObjectFilter.Any.youControl()`. A copied object that has left the battlefield
 *   by then no longer matches a battlefield filter, so no counters.
 * @property ifEntrantMatches When non-null, the counters are placed only if the entering copy itself
 *   matches this filter as it enters — "if it's a creature, it enters with two additional +1/+1
 *   counters" (Moritte of the Frost). Unlike [ifCopiedMatches] this reads the entrant's own
 *   characteristics, which are the copiable values (plus the copy's exceptions) rather than the
 *   copied object's: a land animated by a non-copy effect is copied as a noncreature, so no counters.
 */
@Serializable
data class CopyEntryCounters(
    val count: DynamicAmount,
    val counterType: CounterType? = CounterType.PLUS_ONE_PLUS_ONE,
    val ifCopiedMatches: GameObjectFilter? = null,
    val ifEntrantMatches: GameObjectFilter? = null,
) : TextReplaceable<CopyEntryCounters> {

    override fun applyTextReplacement(replacer: TextReplacer): CopyEntryCounters {
        val newCount = count.applyTextReplacement(replacer)
        val newIfCopiedMatches = ifCopiedMatches?.applyTextReplacement(replacer)
        val newIfEntrantMatches = ifEntrantMatches?.applyTextReplacement(replacer)
        return if (newCount !== count || newIfCopiedMatches !== ifCopiedMatches ||
            newIfEntrantMatches !== ifEntrantMatches)
            copy(count = newCount, ifCopiedMatches = newIfCopiedMatches,
                ifEntrantMatches = newIfEntrantMatches) else this
    }

    companion object {
        /** "… enters with additional counters on it equal to the same number and kinds of counters
         *  the copied permanent has on it" — one counter of each kind per counter the copied object has. */
        fun sameAsCopied(): CopyEntryCounters =
            CopyEntryCounters(count = DynamicAmount.Fixed(1), counterType = null)
    }

    val description: String
        get() = buildString {
            if (counterType == null) {
                val countText = count.description
                if (countText == "1") {
                    append("it enters with additional counters on it equal to the same number and kinds of " +
                        "counters the copied permanent has on it")
                } else {
                    append("it enters with $countText additional counters of each kind for each counter of " +
                        "that kind the copied permanent has on it")
                }
                appendConditions()
                return@buildString
            }
            val plusOne = counterType == CounterType.PLUS_ONE_PLUS_ONE
            val countText = count.description
            // A planeswalker always enters with its starting loyalty too, so a loyalty rider is
            // "additional" by definition (Spark Double).
            val additional = plusOne || counterType == CounterType.LOYALTY
            if (additional && countText == "1") {
                append("it enters with an additional ${counterType.printed} counter on it")
            } else if (additional) {
                append("it enters with $countText additional ${counterType.printed} counters on it")
            } else {
                val article = if (countText == "1") "a" else countText
                val plural = if (countText == "1") "" else "s"
                append("it enters with $article ${counterType.printed} counter$plural on it")
            }
            appendConditions()
        }

    private fun StringBuilder.appendConditions() {
        when (ifCopiedMatches) {
            null -> {}
            GameObjectFilter.Any.youControl() -> append(" if you control that creature")
            else -> append(" if the copied object matches: ${ifCopiedMatches.description}")
        }
        ifEntrantMatches?.let { filter ->
            val desc = filter.description
            if (filter == GameObjectFilter.Creature) append(" if it's a creature")
            else append(" if it's ${if (desc.first().lowercaseChar() in "aeiou") "an" else "a"} $desc")
        }
    }
}

// =============================================================================
// Enter-With-Choice Replacement Effects
// =============================================================================

/**
 * What the player chooses as the permanent enters.
 */
@Serializable
enum class ChoiceType {
    /** Choose a color (e.g., Riptide Replicator, Ward Sliver) */
    COLOR,
    /** Choose a creature type (e.g., Doom Cannon, Cover of Darkness) */
    CREATURE_TYPE,
    /**
     * Choose a planeswalker type (CR 205.3j), e.g. Deification: "As this enchantment enters, choose
     * a planeswalker type." Stored under [com.wingedsheep.sdk.scripting.ChoiceSlot.PLANESWALKER_TYPE]
     * and matched by [com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasChosenSubtype], the
     * same reader as a chosen creature type.
     */
    PLANESWALKER_TYPE,
    /**
     * Choose a permanent on the battlefield — by default another creature you control (Dauntless
     * Bodyguard); [EntersWithChoice.permanentFilter] widens it (Scheming Fence's "a nonland
     * permanent"). Stored in [ChoiceSlot.CREATURE] whatever its type.
     */
    CREATURE_ON_BATTLEFIELD,
    /**
     * Choose one of a card-defined set of named [ModeOption]s. Used for cards
     * whose entry choice gates which abilities are active — e.g., the Khans
     * cycle of Sieges ("As this enters, choose Khans or Dragons"). The chosen
     * mode is stored on the permanent and queryable via
     * [com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs].
     */
    MODE,
    /**
     * Choose a basic land type (Plains, Island, Swamp, Mountain, or Forest)
     * (e.g., Phantasmal Terrain: "As this Aura enters, choose a basic land type").
     * The chosen type is stored on the permanent in a
     * [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent]
     * and read by [com.wingedsheep.sdk.scripting.SetEnchantedLandTypeFromChosen].
     */
    BASIC_LAND_TYPE,
    /** Any land subtype, including nonbasic ones such as Desert and Gate. */
    LAND_TYPE,
    /**
     * Choose an opponent (e.g., Jihad: "As this enchantment enters, choose a color
     * and an opponent"). Stored on the permanent in a
     * [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent]
     * under [com.wingedsheep.sdk.scripting.ChoiceSlot.OPPONENT] as a
     * [com.wingedsheep.engine.state.components.battlefield.ChoiceValue.EntityChoice]
     * holding the chosen player's entity id, and read back through
     * [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent].
     */
    OPPONENT,
    /**
     * Choose a player — any player, the chooser included, e.g. Stuffy Doll: "As Stuffy Doll enters, choose a player." Stored under
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.PLAYER] as an `EntityChoice` holding the chosen
     * player's entity id, and read back through
     * [com.wingedsheep.sdk.scripting.references.Player.ChosenPlayer]. [OPPONENT] is the
     * opponents-only sibling.
     */
    PLAYER,
    /**
     * Choose a land card name (e.g., Petrified Hamlet: "When this land enters, choose a land
     * card name"). Stored on the permanent in a
     * [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent] under
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_NAME] as a
     * [com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice], and read
     * back at static-projection / activation-legality time by
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEqualsChosenComponent].
     */
    CARD_NAME,
    /**
     * Choose a number in `[minValue, maxValue]` as the permanent enters (CR 614.1c), e.g.
     * Shapeshifter: "As this creature enters, choose a number between 0 and 7." The chosen number
     * is stored on the permanent in a
     * [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent] under
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.CHOSEN_NUMBER] as a
     * [com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice], read back by a
     * characteristic-defining ability via [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice].
     * This is the *as-enters replacement* analogue of the on-resolution
     * [com.wingedsheep.sdk.scripting.effects.ChooseNumberForSourceEffect] (used for a later upkeep
     * re-choice into the same slot). Set [EntersWithChoice.minValue] / [EntersWithChoice.maxValue].
     */
    NUMBER,

    /** A second card name. Its own ordinal lets chained entry choices resume independently. */
    SECOND_CARD_NAME;

    val isCardName: Boolean get() = this == CARD_NAME || this == SECOND_CARD_NAME
    val cardNameSlot: ChoiceSlot get() = when (this) {
        CARD_NAME -> ChoiceSlot.CARD_NAME
        SECOND_CARD_NAME -> ChoiceSlot.SECOND_CARD_NAME
        else -> error("$this is not a card name choice")
    }
}

/**
 * The pool of card names offered by a [ChoiceType.CARD_NAME] [EntersWithChoice].
 *
 * - [LAND] — only registered *land* card names (Petrified Hamlet: "choose a land card name").
 * - [NONLAND] — every registered card name that isn't a land (Skyseer's Chariot: "choose a nonland
 *   card name").
 * - [NONBASIC_LAND] — every registered land card name that isn't a basic land (Alpine Moon: "choose
 *   a nonbasic land card name").
 * - [ARTIFACT] — every registered card name whose type line includes Artifact (Dispossess: "choose
 *   an artifact card name").
 * - [NONARTIFACT_NONLAND] — every registered card name that is neither an artifact nor a land (Lost
 *   Legacy: "choose a nonartifact, nonland card name").
 * - [NONCREATURE_NONLAND] — every registered card name that is neither a creature nor a land
 *   (Council of the Absolute: "choose a noncreature, nonland card name").
 * - [CREATURE] — every registered card name whose type line includes Creature (Infinite
 *   Obliteration: "choose a creature card name").
 * - [ANY] — every registered card name (Sorcerous Spyglass / Pithing Needle: "choose any card
 *   name"). The chosen name is still stored under [com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_NAME]
 *   and read the same way; only the offered option set differs.
 *
 * Every pool offers the names a player may actually choose: each half of a split card and never
 * both together (CR 201.4b), and the alternative name of an adventurer, omen or preparation card
 * (CR 201.4f) — each judged by that half's or face's own type line.
 */
enum class CardNamePool {
    LAND,
    NONLAND,
    NONBASIC_LAND,
    EXCEPT_BASIC_LAND,
    ARTIFACT,
    NONARTIFACT_NONLAND,
    NONCREATURE_NONLAND,
    CREATURE,
    ANY;

    /** The Oracle noun phrase for a name from this pool — "a nonbasic land card name". */
    val nounPhrase: String
        get() = when (this) {
            LAND -> "a land card name"
            NONLAND -> "a nonland card name"
            NONBASIC_LAND -> "a nonbasic land card name"
            EXCEPT_BASIC_LAND -> "a card name other than a basic land card name"
            ARTIFACT -> "an artifact card name"
            NONARTIFACT_NONLAND -> "a nonartifact, nonland card name"
            NONCREATURE_NONLAND -> "a noncreature, nonland card name"
            CREATURE -> "a creature card name"
            ANY -> "a card name"
        }

    /** The decision prompt shown when naming a card from this pool. */
    val prompt: String
        get() = "Choose $nounPhrase"
}

/**
 * Where the names an `EntersWithChoice(ChoiceType.CARD_NAME)` offers come from — the axis beside
 * [CardNamePool], which says *what kind* of name; this says *from which cards*.
 *
 * - [ANY_CARD] — every registered card name in the pool ("choose a nonland card name"). The default.
 * - [OPPONENTS_REVEALED_HANDS] — "each opponent reveals their hand. You choose the name of a nonland
 *   card revealed this way" (Alhammarret, High Arbiter). As the permanent enters, every opponent
 *   reveals their hand to all players, and only the names of the revealed cards that are in the pool
 *   are offered. No such card revealed means no name is chosen.
 */
enum class CardNameSource {
    ANY_CARD,
    OPPONENTS_REVEALED_HANDS,
}

/**
 * A single named option in an [EntersWithChoice] of type [ChoiceType.MODE].
 *
 * The [id] is the stable, machine-readable identifier referenced by
 * [com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs] and stored
 * on the resulting [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent].
 * The [label] is the human-readable display text shown in the prompt.
 *
 * [description] supplies optional rules text shown alongside the label
 * (e.g., the corresponding ability's reminder text). [iconKey] is an
 * optional asset identifier the frontend can map to an SVG icon — cards
 * that do not supply an icon get a purely textual choice.
 */
@Serializable
data class ModeOption(
    val id: String,
    val label: String,
    val description: String? = null,
    val iconKey: String? = null,
    /**
     * The characteristics the permanent *becomes* when this option is chosen — "as this creature
     * enters, it becomes your choice of a 3/3 creature with flying, …" (Primal Clay, Corrupted
     * Shapeshifter). Unlike a mode-gated static ability, these are written into the permanent's
     * copiable values (CR 707.2: "as … enters" abilities that set power and toughness), so a
     * copy of the permanent is the chosen shape without choosing. `null` = the option only records
     * its [id].
     */
    val becomes: EntryCharacteristics? = null,
) : TextReplaceable<ModeOption> {
    override fun applyTextReplacement(replacer: TextReplacer): ModeOption {
        val newBecomes = becomes?.applyTextReplacement(replacer)
        return if (newBecomes !== becomes) copy(becomes = newBecomes) else this
    }
}

/**
 * Copiable characteristics an [EntersWithChoice] option sets as the permanent enters (CR 707.2).
 * [power]/[toughness] replace the printed (usually star) values; [keywords] and [subtypes] are
 * added to the printed ones ("a 1/6 Wall artifact creature with defender in addition to its other
 * types"). A copy entering as a copy of such a permanent that makes its own choice layers its
 * choice on top: the keywords accumulate and the last-set power/toughness wins.
 */
@Serializable
data class EntryCharacteristics(
    val power: Int,
    val toughness: Int,
    val keywords: Set<Keyword> = emptySet(),
    val subtypes: List<String> = emptyList(),
) : TextReplaceable<EntryCharacteristics> {
    override fun applyTextReplacement(replacer: TextReplacer): EntryCharacteristics {
        val newSubtypes = subtypes.map(replacer::replaceCreatureType)
        val newKeywords = keywords.replaceWords(replacer)
        return if (newSubtypes != subtypes || newKeywords !== keywords)
            copy(subtypes = newSubtypes, keywords = newKeywords) else this
    }
}

/**
 * As this permanent enters, make a choice. The chosen value is stored on
 * the permanent for use by other abilities.
 *
 * Replaces the former EntersWithColorChoice, EntersWithCreatureTypeChoice,
 * and EntersWithCreatureChoice with a single parameterized type.
 *
 * @param choiceType What kind of choice to present
 * @param chooser Who makes the choice (default: controller). [Player.AnOpponent] is "an opponent of
 *   your choice" (Tribute, CR 702.104a): with more than one opponent the controller first picks one,
 *   recorded under [ChoiceSlot.OPPONENT], and that opponent makes the choice; with one, it is asked
 *   directly.
 *
 * Examples:
 * - Riptide Replicator: `EntersWithChoice(ChoiceType.COLOR)`
 * - Callous Oppressor: `EntersWithChoice(ChoiceType.CREATURE_TYPE, chooser = Player.AnOpponent)`
 * - Dauntless Bodyguard: `EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD)`
 */
@SerialName("EntersWithChoice")
@Serializable
data class EntersWithChoice(
    val choiceType: ChoiceType,
    val chooser: Player = Player.You,
    /**
     * When [choiceType] is [ChoiceType.CREATURE_TYPE], restrict the choosable
     * subtypes to this list. `null` means any creature type is allowed (the
     * default, matching cards like Three Tree City). Used by cards that
     * enumerate a specific tribal shortlist such as Eclipsed Realms.
     */
    val allowedCreatureTypes: List<String>? = null,
    /**
     * When [choiceType] is [ChoiceType.MODE], the card-defined list of named
     * options the player picks between. Required for MODE; ignored otherwise.
     */
    val modeOptions: List<ModeOption> = emptyList(),
    /**
     * When [choiceType] is [ChoiceType.NUMBER], the inclusive bounds of the number the chooser may
     * pick (e.g. `0`/`7` for Shapeshifter). Ignored for every other choice type. The chosen number
     * is written to [ChoiceSlot.CHOSEN_NUMBER].
     */
    val minValue: Int = 0,
    val maxValue: Int = 0,
    /**
     * When [choiceType] is [ChoiceType.CARD_NAME], which names are offered — a pool of just land
     * names ([CardNamePool.LAND], the default matching Petrified Hamlet), nonland or nonbasic land
     * names ([CardNamePool.NONLAND], [CardNamePool.NONBASIC_LAND]), or every registered card name
     * ([CardNamePool.ANY], "choose any card name" à la Sorcerous Spyglass / Pithing Needle).
     * Ignored for every other choice type.
     */
    val cardNamePool: CardNamePool = CardNamePool.LAND,
    /**
     * When [choiceType] is [ChoiceType.CARD_NAME], which cards the offered names are drawn from —
     * every registered card ([CardNameSource.ANY_CARD], the default), or only the cards each
     * opponent reveals from their hand as the permanent enters
     * ([CardNameSource.OPPONENTS_REVEALED_HANDS], Alhammarret, High Arbiter). The reveal is public
     * and part of the same replacement, so it never combines with [lookAtOpponentHand].
     */
    val cardNameSource: CardNameSource = CardNameSource.ANY_CARD,
    /**
     * When true, the chooser first looks at an opponent's hand as the permanent enters, immediately
     * before making the choice. "Look at" is not a keyword action (a player normally can't see an
     * opponent's hand — CR 402.3); it's modeled here as a durable reveal to the chooser
     * (RevealedToComponent), the same convention used for "look at target player's hand". Models the
     * "look at an opponent's hand, then …" clause of Sorcerous Spyglass. With several opponents the
     * permanent's controller first picks one. The look is purely
     * informational — it does not restrict the choice. Defaults to false.
     */
    val lookAtOpponentHand: Boolean = false,
    /**
     * When [choiceType] is [ChoiceType.COLOR], the colors the chooser may *not* name — "choose a
     * color other than red" (the Thriving lands). Empty means any of the five colors. Ignored for
     * every other choice type.
     */
    val excludedColors: Set<Color> = emptySet(),
    /**
     * When [choiceType] is [ChoiceType.COLOR], the colors the chooser picks from — "choose black or red"
     * (Mangara's Equity). `null` means any of the five colors not in [excludedColors]. Name whichever of
     * the two the card prints: a text change rewrites the named colors (CR 612.2).
     */
    val allowedColors: Set<Color>? = null,
    /**
     * When [choiceType] is [ChoiceType.COLOR], how many **distinct** colors are chosen — "As Tablet
     * of the Guilds enters, choose two colors" is `2`. `1` (the default) records a single color in
     * [ChoiceSlot.COLOR], read by every "the chosen color" reader; more records the whole set there,
     * read back by [com.wingedsheep.sdk.scripting.effects.IterationSpace.ChosenColorsOf] ("for each of
     * the chosen colors …"). Ignored for every other choice type.
     */
    val colorCount: Int = 1,
    /** Choose an unordered pair of distinct players in a single decision. */
    val playerPair: Boolean = false,
    /**
     * When [choiceType] is [ChoiceType.CREATURE_ON_BATTLEFIELD], which permanents on the battlefield
     * may be chosen, matched from the entering permanent's controller's point of view (so
     * `youControl()` means "you control"). The entering object itself is never a candidate. `null`
     * is the default "another creature you control" (Dauntless Bodyguard); Scheming Fence's "a
     * nonland permanent" is [GameObjectFilter.NonlandPermanent]. Whatever the filter, the pick is
     * stored in [ChoiceSlot.CREATURE] and read back through
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.ChosenBySource] /
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.ChosenCreature]. Ignored for every other
     * choice type.
     */
    val permanentFilter: GameObjectFilter? = null,
    /**
     * When true, the chooser may decline — "you may choose …" (Scheming Fence) — and the permanent
     * enters with no choice recorded. Only [ChoiceType.CREATURE_ON_BATTLEFIELD] honours it. Not
     * [ReplacementEffect.optional]: that one asks whether to apply the replacement at all, while
     * the permanent enters either way and only the pick may be empty.
     */
    val mayChooseNothing: Boolean = false,
    /**
     * What the permanent then does with the chosen permanent as it enters — the rest of the same
     * replacement. It runs once the permanent is on the battlefield, before state-based actions,
     * trigger detection and priority, so the entry's "when this enters" abilities see its result
     * (CR 614.12). It runs with the entering permanent as source and its controller as "you", the
     * pick read back through [com.wingedsheep.sdk.scripting.targets.EffectTarget.ChosenCreature];
     * skipped when nothing was chosen (a declined [mayChooseNothing] pick, or no candidate). Only
     * [ChoiceType.CREATURE_ON_BATTLEFIELD] honours it. Deadpool, Trading Card: `then =
     * Effects.ExchangeTextBoxes(EffectTarget.Self, EffectTarget.ChosenCreature)`. Null — the
     * default — just records the pick for other abilities to read.
     */
    val then: Effect? = null,
    /**
     * When true, nobody chooses: the number is picked **at random** from `[minValue, maxValue]` as
     * the permanent enters — "As Haktos the Unscarred enters, choose a number at random from 2,
     * 3, or 4." The engine draws it with the game's random generator on every entry path and
     * writes it to [ChoiceSlot.CHOSEN_NUMBER] like a chosen one, with no decision; [chooser] must
     * stay the default. Only [ChoiceType.NUMBER] honours it.
     */
    val atRandom: Boolean = false,
    /**
     * When true, the chosen opponent is who the permanent **enters under the control of** — "This
     * enters under the control of an opponent of your choice" (Captive Audience, Xantcha, Sleeper
     * Agent). It is part of the same replacement (CR 614.1d / 614.12a): the choice is made before the
     * permanent enters, by the player who would otherwise control it, and the permanent arrives on
     * the chosen player's battlefield already controlled by them — no control-changing effect is
     * created, its "enters" triggers are controlled by that player, and it is that player's
     * "entered under your control". The pick is still recorded in [ChoiceSlot.OPPONENT] (read back
     * by [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent]). With no opponent to
     * choose it enters under its usual controller. Only [ChoiceType.OPPONENT] honours it.
     */
    val chosenOpponentControls: Boolean = false,
    /** Select zero or more matching permanents during the entry choice. */
    val anyNumber: Boolean = false,
    /**
     * When true, the same choice is also made **as the permanent is turned face up** — "As this
     * creature enters or is turned face up, it becomes your choice of 5/1 or 1/5" (Aquamorph Entity).
     * Both halves are one replacement effect (CR 614.1c / 614.1e): the turn-up choice doesn't use the
     * stack, is made however the permanent was turned face up (its morph cost, an effect, manifest or
     * cloak), and a [ModeOption.becomes] it picks sets copiable values just as the entry choice does: its
     * power and toughness replace an earlier choice's, and its keywords and subtypes are added. A
     * permanent that *enters* face down makes no choice until then (CR 708.3). Only [ChoiceType.MODE] chosen by you honours it.
     */
    val alsoAsTurnedFaceUp: Boolean = false,
    /** Make the choice only when this holds for the entering object ("escapes with your choice of …"), as [EntersWithCounters.condition]. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val condition: Condition? = null,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    init {
        require(choiceType == ChoiceType.CREATURE_ON_BATTLEFIELD || (permanentFilter == null && !mayChooseNothing && then == null)) {
            "permanentFilter, mayChooseNothing and then apply only to ChoiceType.CREATURE_ON_BATTLEFIELD"
        }
        require(!anyNumber || (choiceType == ChoiceType.CREATURE_ON_BATTLEFIELD && mayChooseNothing))
        require(!atRandom || (choiceType == ChoiceType.NUMBER && minValue <= maxValue && chooser == Player.You)) {
            "atRandom applies only to ChoiceType.NUMBER with minValue <= maxValue and no chooser"
        }
        require(!chosenOpponentControls || (choiceType == ChoiceType.OPPONENT && chooser == Player.You)) {
            "chosenOpponentControls applies only to ChoiceType.OPPONENT chosen by you"
        }
        require(chooser != Player.Each || (choiceType == ChoiceType.MODE && modeOptions.none { it.becomes != null })) {
            "Each player can choose a mode, but cannot set the entrant's characteristics"
        }
        require(!alsoAsTurnedFaceUp || (choiceType == ChoiceType.MODE && chooser == Player.You)) {
            "alsoAsTurnedFaceUp applies only to ChoiceType.MODE chosen by you"
        }
        require(cardNameSource == CardNameSource.ANY_CARD || (choiceType == ChoiceType.CARD_NAME && !lookAtOpponentHand)) {
            "cardNameSource applies only to ChoiceType.CARD_NAME, and never with lookAtOpponentHand"
        }
        require(!playerPair || choiceType == ChoiceType.PLAYER)
        require(allowedColors == null ||
            (choiceType == ChoiceType.COLOR && allowedColors.isNotEmpty() && excludedColors.isEmpty() && colorCount == 1)) {
            "allowedColors names the colors of a single ChoiceType.COLOR choice, without excludedColors"
        }
        require(colorCount == 1 || (choiceType == ChoiceType.COLOR && colorCount in 2..(5 - excludedColors.size))) {
            "colorCount applies only to ChoiceType.COLOR, between 1 and the number of choosable colors"
        }
    }

    /** The colors a [ChoiceType.COLOR] choice offers. */
    val choosableColors: Set<Color>
        get() = allowedColors ?: (Color.entries.toSet() - excludedColors)

    override val description: String =
        (condition?.let { "If ${it.description}, ${choiceDescription().replaceFirstChar(Char::lowercase)}" }
            ?: choiceDescription()) + (then?.let { ". ${it.description}" } ?: "")

    /** What a [ChoiceType.COLOR] choice names: "a color", "two colors", "a color other than red", "black or red". */
    val colorPhrase: String
        get() {
            fun Set<Color>.words() = sortedBy { it.ordinal }.joinToString(" or ") { it.displayName.lowercase() }
            if (allowedColors != null) return allowedColors.words()
            val what = if (colorCount == 1) "a color" else "${com.wingedsheep.sdk.scripting.util.numberToWord(colorCount)} colors"
            return if (excludedColors.isEmpty()) what else "$what other than ${excludedColors.words()}"
        }

    private fun choiceDescription(): String = when (choiceType) {
        ChoiceType.COLOR -> {
            if (chooser == Player.AnOpponent) {
                "As this permanent enters, an opponent chooses $colorPhrase"
            } else {
                "As this permanent enters, choose $colorPhrase"
            }
        }
        ChoiceType.CREATURE_TYPE -> if (chooser == Player.AnOpponent) {
            "As this permanent enters, an opponent chooses a creature type"
        } else {
            "As this permanent enters, choose a creature type"
        }
        ChoiceType.PLANESWALKER_TYPE -> if (chooser == Player.AnOpponent) {
            "As this permanent enters, an opponent chooses a planeswalker type"
        } else {
            "As this permanent enters, choose a planeswalker type"
        }
        ChoiceType.CREATURE_ON_BATTLEFIELD -> if (permanentFilter == null && !mayChooseNothing) {
            "As this creature enters, choose another creature you control"
        } else if (anyNumber) {
            "As this permanent enters, choose any number of matching permanents"
        } else {
            val verb = if (mayChooseNothing) "you may choose" else "choose"
            val what = permanentFilter?.let { "${it.indefiniteArticle} ${it.description}" }
                ?: "another creature you control"
            "As this permanent enters, $verb $what"
        }
        ChoiceType.MODE -> {
            val labels = modeOptions.joinToString(" or ") { it.label }
            if (chooser == Player.Each) {
                "As this permanent enters, each player chooses $labels"
            } else if (chooser == Player.AnOpponent) {
                "As this permanent enters, an opponent chooses $labels"
            } else if (alsoAsTurnedFaceUp) {
                "As this permanent enters or is turned face up, choose $labels"
            } else {
                "As this permanent enters, choose $labels"
            }
        }
        ChoiceType.LAND_TYPE -> "As this permanent enters, choose a land type"
        ChoiceType.BASIC_LAND_TYPE -> if (chooser == Player.AnOpponent) {
            "As this permanent enters, an opponent chooses a basic land type"
        } else {
            "As this permanent enters, choose a basic land type"
        }
        ChoiceType.OPPONENT -> if (chosenOpponentControls) {
            "This permanent enters under the control of an opponent of your choice"
        } else if (chooser == Player.AnOpponent) {
            "As this permanent enters, an opponent chooses an opponent"
        } else {
            "As this permanent enters, choose an opponent"
        }
        ChoiceType.PLAYER -> if (playerPair) {
            "As this permanent enters, choose two players"
        } else if (chooser == Player.AnOpponent) {
            "As this permanent enters, an opponent chooses a player"
        } else {
            "As this permanent enters, choose a player"
        }
        ChoiceType.CARD_NAME, ChoiceType.SECOND_CARD_NAME -> if (cardNameSource == CardNameSource.OPPONENTS_REVEALED_HANDS) {
            val chooses = if (chooser == Player.AnOpponent) "An opponent chooses" else "You choose"
            val kind = cardNamePool.nounPhrase.removeSuffix(" name") // "a nonland card name" -> "a nonland card"
            "As this permanent enters, each opponent reveals their hand. $chooses the name of $kind revealed this way"
        } else {
            val lookPrefix = if (lookAtOpponentHand) "look at an opponent's hand, then " else ""
            val nameKind = if (cardNamePool == CardNamePool.ANY) "any card name" else cardNamePool.nounPhrase
            val verb = if (chooser == Player.AnOpponent) "an opponent chooses" else "choose"
            "As this permanent enters, $lookPrefix$verb $nameKind"
        }
        ChoiceType.NUMBER -> if (atRandom) {
            "As this permanent enters, choose a number at random from $minValue to $maxValue"
        } else if (chooser == Player.AnOpponent) {
            "As this permanent enters, an opponent chooses a number between $minValue and $maxValue"
        } else {
            "As this permanent enters, choose a number between $minValue and $maxValue"
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newFilter = permanentFilter?.applyTextReplacement(replacer)
        val newThen = then?.applyTextReplacement(replacer)
        val newAllowedCreatureTypes = allowedCreatureTypes?.map(replacer::replaceCreatureType)
        val newModeOptions = modeOptions.applyTextReplacement(replacer)
        val newExcludedColors = excludedColors.replaceColorWords(replacer)
        val newAllowedColors = allowedColors?.replaceColorWords(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newFilter !== permanentFilter || newThen !== then ||
            newAllowedCreatureTypes != allowedCreatureTypes || newModeOptions !== modeOptions ||
            newExcludedColors != excludedColors || newAllowedColors != allowedColors ||
            newCondition !== condition)
            copy(appliesTo = newAppliesTo, permanentFilter = newFilter, then = newThen,
                allowedCreatureTypes = newAllowedCreatureTypes, modeOptions = newModeOptions,
                excludedColors = newExcludedColors, allowedColors = newAllowedColors, condition = newCondition) else this
    }
}

// =============================================================================
// Enters-With-Reveal-Counters Replacement Effect
// =============================================================================

/**
 * As this creature enters, you may reveal any number of cards from a zone
 * that match a filter. For each card revealed, put N counters on this creature.
 *
 * Generalizes the Amplify mechanic — the default parameters reproduce Amplify
 * exactly (reveal creatures from hand sharing a type, +1/+1 counters).
 *
 * @param filter Which cards can be revealed (default: creatures sharing a creature type with this)
 * @param revealSource Which zone to reveal from (default: HAND)
 * @param counterType Counter type (default: +1/+1)
 * @param countersPerReveal How many counters per revealed card
 *
 * Examples:
 * - Embalmed Brawler (Amplify 1): `EntersWithRevealCounters(countersPerReveal = 1)`
 * - Kilnmouth Dragon (Amplify 3): `EntersWithRevealCounters(countersPerReveal = 3)`
 */
@SerialName("EntersWithRevealCounters")
@Serializable
data class EntersWithRevealCounters(
    val filter: GameObjectFilter = GameObjectFilter(
        cardPredicates = listOf(CardPredicate.IsCreature, CardPredicate.SharesCreatureTypeWithSource)
    ),
    val revealSource: Zone = Zone.HAND,
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val countersPerReveal: Int,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Creature.youControl(),
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    override val description: String =
        "As this creature enters, you may reveal any number of cards from your ${revealSource.name.lowercase()} that match. For each card revealed this way, put $countersPerReveal ${counterType.printed} counter${if (countersPerReveal > 1) "s" else ""} on it."

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newFilter !== filter || newAppliesTo !== appliesTo) copy(filter = newFilter, appliesTo = newAppliesTo) else this
    }
}

/**
 * As this permanent enters, its controller may move up to [maxCards] matching cards out of a
 * [sourceZone] — exiling them by default — and it enters with [countersPerCard] [counterType]
 * counters for each card actually moved this way.
 *
 * This is the reusable linked-exile counterpart to [EntersWithRevealCounters]. The selection and
 * zone changes happen as part of the entry replacement, before the permanent reaches the
 * battlefield; no triggered ability is put on the stack.
 *
 * Axes (each defaults to the original "exile from your own zone, up to N" shape):
 * - [anyPlayersZone] — the pool is every player's [sourceZone], narrowed by [filter] (e.g.
 *   `ownedByOpponent()`), instead of only the controller's. Mirrors `CostAtom.ExileFrom.anyPlayersZone`.
 * - [destination] — where the chosen cards go: [Zone.EXILE] (linked to the entering permanent) or
 *   [Zone.GRAVEYARD] (each card to its owner's graveyard, not linked).
 * - [allOrNone] — "you may move **exactly** [maxCards] cards. If you do, …": the controller is
 *   asked yes/no and then picks exactly that many; with fewer than [maxCards] candidates the option
 *   isn't offered and the permanent enters without counters.
 *
 * Examples:
 * - The Mimeoplasm, Revered One: `EntersWithExileCounters(filter = Creature, maxCards = X)`
 * - Ulamog's Despoiler ("you may put two cards your opponents own from exile into their owners'
 *   graveyards. If you do, it enters with four +1/+1 counters"): `sourceZone = EXILE,
 *   anyPlayersZone = true, destination = GRAVEYARD, maxCards = 2, countersPerCard = 2, allOrNone = true`
 */
@SerialName("EntersWithExileCounters")
@Serializable
data class EntersWithExileCounters(
    val filter: GameObjectFilter,
    val sourceZone: Zone = Zone.GRAVEYARD,
    val maxCards: DynamicAmount,
    val counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
    val countersPerCard: Int = 1,
    val anyPlayersZone: Boolean = false,
    val destination: Zone = Zone.EXILE,
    val allOrNone: Boolean = false,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    init {
        require(destination == Zone.EXILE || destination == Zone.GRAVEYARD) {
            "EntersWithExileCounters moves cards to EXILE or GRAVEYARD, not $destination"
        }
        require(destination != sourceZone) { "EntersWithExileCounters can't move cards to the zone they're in" }
    }

    override val description: String = run {
        val count = if (allOrNone) maxCards.description else "up to ${maxCards.description}"
        val from = if (anyPlayersZone) sourceZone.name.lowercase() else "your ${sourceZone.name.lowercase()}"
        val verb = if (destination == Zone.EXILE) "exile $count matching cards from $from"
            else "put $count matching cards from $from into their owners' ${destination.name.lowercase()}s"
        val counters = "$countersPerCard ${counterType.printed} counter${if (countersPerCard == 1) "" else "s"}"
        val moved = if (destination == Zone.EXILE) "exiled" else "moved"
        if (allOrNone) "As this permanent enters, you may $verb. If you do, it enters with $counters for each of them."
        else "As this permanent enters, $verb. It enters with $counters for each card $moved this way."
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newMaxCards = maxCards.applyTextReplacement(replacer)
        return if (newFilter !== filter || newAppliesTo !== appliesTo || newMaxCards !== maxCards)
            copy(filter = newFilter, appliesTo = newAppliesTo, maxCards = newMaxCards) else this
    }
}

// =============================================================================
// Enters-With-Devour Replacement Effect
// =============================================================================

/**
 * Devour (CR 702.82) and its variants. As this permanent enters, the controller
 * may sacrifice any number of permanents matching [sacrificeFilter]. The
 * permanent then enters with [multiplier] × (count sacrificed) counters of
 * [counterType] on it.
 *
 * Devour is the rules-precise replacement effect generated by
 * [com.wingedsheep.sdk.scripting.KeywordAbility.Devour]. Cards that print the
 * Devour keyword should declare both: the [KeywordAbility] surfaces the
 * keyword for rules-text rendering, and this replacement effect supplies the
 * mechanical behavior.
 *
 * Examples:
 * - Plain Devour 2 (creatures): `EntersWithDevour(multiplier = 2)`
 * - Famished Worldsire — Devour land 3:
 *     `EntersWithDevour(multiplier = 3,
 *                       sacrificeFilter = GameObjectFilter.Land,
 *                       variant = "land")`
 *
 * @param multiplier Counters placed per sacrificed permanent.
 * @param sacrificeFilter Which permanents the controller may sacrifice. The
 *        engine restricts to permanents the controller controls regardless
 *        (CR 701.21a "to sacrifice a permanent, its controller moves it…").
 * @param counterType The counter type granted (default: +1/+1).
 * @param variant Optional rules-text variant ("" or "land") used in the
 *        description string. Mechanically inert.
 */
@SerialName("EntersWithDevour")
@Serializable
data class EntersWithDevour(
    /** Null is X, the number of permanents sacrificed for this instance. */
    val multiplier: Int?,
    val sacrificeFilter: GameObjectFilter = GameObjectFilter.Creature,
    val counterType: CounterType =
        CounterType.PLUS_ONE_PLUS_ONE,
    val variant: String = "",
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(
        filter = GameObjectFilter.Any,
        to = Zone.BATTLEFIELD
    )
) : ReplacementEffect {
    fun counterCount(sacrificed: Int): Int = sacrificed * (multiplier ?: sacrificed)

    override val description: String = buildString {
        append("Devour")
        if (variant.isNotBlank()) {
            append(" ")
            append(variant)
        }
        append(" ")
        append(multiplier ?: "X")
        if (multiplier == null) append(", where X is the number of creatures devoured this way")
        append(" (As this creature enters, you may sacrifice any number of ")
        append(sacrificeFilter.description)
        append("s. It enters with ")
        append(multiplier ?: "X")
        append(" times that many ")
        append(counterType.printed)
        append(" counters on it.)")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newFilter = sacrificeFilter.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newFilter !== sacrificeFilter)
            copy(appliesTo = newAppliesTo, sacrificeFilter = newFilter)
        else this
    }
}

// =============================================================================
// Damage "Instead" Replacement Effect
// =============================================================================

/**
 * "If [appliesTo], instead [replacementEffect]" — replace matched damage with an effect (CR 614.1a). The
 * damage is never dealt: nothing that keys on damage being dealt sees it (no lifelink, no deathtouch,
 * no "whenever this is dealt damage"), and because it is not a prevention effect it replaces damage
 * that can't be prevented too.
 *
 * [replacementEffect] is the rest of the same replacement, not a trigger: it never uses the stack and runs before
 * state-based actions, once per damage instance it replaced. Inside it
 * [com.wingedsheep.sdk.dsl.DynamicAmounts.wouldBeDamage] reads "that many" (the damage the instance
 * would have dealt, after any replacement applied to it before this one), `Self` is this permanent,
 * "you" its controller, [EffectTarget.TriggeringEntity] the permanent the damage would have been dealt
 * to and [Player.TriggeringPlayer] the player it would have been dealt to; "that source" is
 * [EffectTarget.DamageSource]. An effect naming [Player.TriggeringPlayer] wants a player-only recipient
 * in [appliesTo] (`AnyPlayer`, `Opponent`, …): damage headed for a permanent has no such player.
 *
 * - Dralnu, Lich Lord — "If damage would be dealt to Dralnu, sacrifice that many permanents instead":
 *   `DamageEvent(recipient = Self)`, `Sacrifice(Permanent, wouldBeDamage(), Controller)`.
 * - Undead Alchemist — "If a Zombie you control would deal combat damage to a player, instead that
 *   player mills that many cards": `DamageEvent(recipient = AnyPlayer, source = Zombie you control,
 *   damageType = Combat)`, `Library.mill(wouldBeDamage(), PlayerRef(TriggeringPlayer))`.
 * - Phytohydra — "If damage would be dealt to this creature, put that many +1/+1 counters on it
 *   instead": `AddDynamicCounters(PLUS_ONE_PLUS_ONE, wouldBeDamage(), Self)`. The counters go through
 *   the counter-placement replacements (Hardened Scales) like any other placement.
 * - Soul-Scar Mage — "… put that many -1/-1 counters on that creature instead": the counters land on
 *   [EffectTarget.TriggeringEntity], the damaged permanent.
 * - Szadek, Lord of Secrets — "instead put that many +1/+1 counters on Szadek and that player mills
 *   that many cards": one replacement whose effect is both results, so they can never be split across
 *   two replacements competing for the same damage event.
 *
 * Granted with [Duration.NextUse] it is "the next time damage would be dealt to target creature this
 * turn, [effect] instead" ([com.wingedsheep.sdk.dsl.Effects.ReplaceNextDamage]): it then runs once for all
 * the damage a recipient would be dealt at the same time, with `wouldBeDamage()` the total.
 *
 * "Prevent that damage and [do X]" (The Mindskinner, Angel of Suffering) is a prevention effect, not
 * this: [PreventDamage] with an `onPrevented` rider reading `wouldBeDamage()`, so damage that can't
 * be prevented is still dealt and the rider still runs — Anti-Venom, Horrifying Healer's "prevent that
 * damage and put that many +1/+1 counters on him" is that shape too.
 */
@SerialName("ReplaceDamageWith")
@Serializable
data class ReplaceDamageWith(
    val replacementEffect: Effect,
    override val appliesTo: EventPattern = EventPattern.DamageEvent(recipient = Recipient.Self)
) : ReplacementEffect {
    override val description: String =
        "If ${appliesTo.description}, instead ${replacementEffect.description.replaceFirstChar { it.lowercase() }}"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newEffect = replacementEffect.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newEffect !== replacementEffect) copy(replacementEffect = newEffect, appliesTo = newAppliesTo) else this
    }
}

// =============================================================================
// Counter Replacement Effects
// =============================================================================

/**
 * "If a spell or ability you control would counter a spell, instead exile that spell and you may
 * play that card without paying its mana cost." — Guile.
 *
 * Replaces the counter, so the spell is **never countered**: no "whenever a spell is countered"
 * trigger sees it, and it goes to exile rather than to its owner's graveyard. Exiling is
 * mandatory. [then] is the rest of the replacement and runs immediately, before the countering
 * spell or ability continues to resolve; it reads the exiled card from the pipeline collection
 * [EXILED_CARD] (and as [com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity]).
 * Guile's `then` is a "you may" cast without paying the mana cost — declining leaves the card in
 * exile for good.
 *
 * A spell that can't be countered isn't countered, so this replacement never gets a look at it
 * and it resolves normally. A copy of a spell is exiled and ceases to exist (CR 707.10a), so there
 * is nothing left to play.
 *
 * Only the counters that go through the engine's counter routine are seen — "counter target
 * spell", "counter unless its controller pays", ward, and "counter all spells".
 */
@SerialName("ExileCounteredSpellInstead")
@Serializable
data class ExileCounteredSpellInstead(
    val then: Effect? = null,
    override val appliesTo: EventPattern = EventPattern.CounterSpellEvent()
) : ReplacementEffect {
    override val description: String = buildString {
        // The pattern reads in the trigger's tense ("… counters a spell"); a replacement is "would".
        append("If ${appliesTo.description.replace(" counters a spell", " would counter a spell")}, instead exile that spell")
        then?.let { append(" and ${it.description.replaceFirstChar { c -> c.lowercase() }}") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newThen = then?.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newThen !== then || newAppliesTo !== appliesTo)
            copy(then = newThen, appliesTo = newAppliesTo) else this
    }

    companion object {
        /** The pipeline collection [then] reads the exiled card from. */
        const val EXILED_CARD = "exiledInsteadOfCountered"
    }
}

// =============================================================================
// Extra Turn Replacement Effects
// =============================================================================

/**
 * Skip extra turns as they would begin. "If a player would begin an extra turn, that player skips
 * that turn instead" (Ugin's Nexus); scoped to whose turns by [appliesTo]'s player — "if an
 * opponent would begin an extra turn …" (Trouble in Pairs) is `ExtraTurnEvent(Player.EachOpponent)`,
 * relative to the source's controller.
 *
 * This is a replacement of the turn's *beginning*, not a prevention of its creation: the effect
 * that grants the extra turn still creates it, and the turn is skipped only when it would begin
 * (CR 614.10). If the source has left the battlefield by then, the extra turn happens. A skipped
 * extra turn takes its riders with it (Last Chance's "lose the game" and Kang's power-up lockout
 * are bound to the turn, not to the effect that made it). Consulted by `TurnManager` when the turn
 * would begin. The wire name is the type's former name (`PreventExtraTurns`), from when it blocked
 * extra turns at creation, so persisted games and card JSON keep decoding.
 */
@SerialName("PreventExtraTurns")
@Serializable
data class SkipExtraTurns(
    override val appliesTo: EventPattern = EventPattern.ExtraTurnEvent()
) : ReplacementEffect {
    override val description: String =
        "If ${(appliesTo as? EventPattern.ExtraTurnEvent)?.subjectDescription ?: "a player"} " +
            "would begin an extra turn, that player skips that turn instead"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * Redirect a zone change to a different destination AND execute an additional effect.
 * Example: Ugin's Nexus — "If Ugin's Nexus would be put into a graveyard from
 * the battlefield, instead exile it and take an extra turn after this one."
 *
 * Extends RedirectZoneChange with an additional effect that fires when the replacement applies.
 *
 * @param newDestination The zone to redirect to (e.g., Exile)
 * @param additionalEffect The effect to execute when replacement fires (e.g., TakeExtraTurnEffect)
 * @param selfOnly When true, only applies when the entity being moved IS this permanent
 * @param linkToSource When true and [newDestination] is [Zone.EXILE], the redirected card is linked
 *        to this replacement's source permanent via its `LinkedExileComponent`, so the source can
 *        later reference the cards it exiled (mirrors [RedirectZoneChange.linkToSource]). Enables
 *        "if a creature an opponent controls would die, instead exile it and ...; {cost}: return a
 *        creature card exiled with ~" recursion (The Darkness Crystal). Ignored for non-exile
 *        destinations.
 * @param riderTiming Whether [additionalEffect] is part of the replacement itself ("instead exile
 *        it and you gain 2 life") or a reflexive triggered ability that goes on the stack after it
 *        ("exile it instead. When you do, create a 1/1 green Saproling creature token" — CR 603.12).
 * @param appliesTo The zone change event this replacement intercepts
 */
@SerialName("RedirectZoneChangeWithEffect")
@Serializable
data class RedirectZoneChangeWith(
    val newDestination: Zone,
    val additionalEffect: Effect,
    val selfOnly: Boolean = false,
    val linkToSource: Boolean = false,
    val riderTiming: ReplacementRiderTiming = ReplacementRiderTiming.WITH_REPLACEMENT,
    override val appliesTo: EventPattern
) : ReplacementEffect {
    override val description: String = when (riderTiming) {
        ReplacementRiderTiming.WITH_REPLACEMENT ->
            "If ${appliesTo.description}, instead put it into ${newDestination.displayName} and ${additionalEffect.description}"
        ReplacementRiderTiming.WHEN_YOU_DO ->
            "If ${appliesTo.description}, instead put it into ${newDestination.displayName}. " +
                "When you do, ${additionalEffect.description.replaceFirstChar { it.lowercase() }}"
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newAdditionalEffect = additionalEffect.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newAdditionalEffect !== additionalEffect)
            copy(appliesTo = newAppliesTo, additionalEffect = newAdditionalEffect)
        else this
    }
}

/**
 * "If <permanent> would be destroyed, instead <effect>" — the destruction doesn't happen and
 * [replacementEffect] runs in its place (CR 614.1a). Crackling Emergence / Harmonious Emergence:
 * "If enchanted land would be destroyed, instead sacrifice this Aura and that land gains
 * indestructible until end of turn."
 *
 * Applies to every destruction — a destroy effect, a board wipe, or the lethal-damage / deathtouch
 * state-based actions — but not to a sacrifice or any other way of dying (the Emergence rulings).
 * [replacementEffect] is the rest of the replacement: it uses no stack and runs before anything
 * else happens — at the end of the destroying instruction, or inside the same state-based-action
 * pass. Its source is this permanent ("this Aura"); the permanent that would have been destroyed is
 * [com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity] ("that land").
 *
 * Not [RedirectZoneChangeWith]: that one still moves the permanent somewhere, and matches a zone
 * change, which a sacrifice also is. Not the umbra armor keyword ([com.wingedsheep.sdk.core.Keyword.UMBRA_ARMOR]):
 * a keyword's replacement is fixed by the rules (CR 702.89a), this one is whatever the card prints.
 *
 * @param replacementEffect what happens instead
 * @param appliesTo which permanents' destruction this replaces, relative to this permanent
 */
@SerialName("ReplaceDestructionWith")
@Serializable
data class ReplaceDestructionWith(
    val replacementEffect: Effect,
    override val appliesTo: EventPattern.DestroyEvent
) : ReplacementEffect {
    override val description: String =
        "If ${appliesTo.description}, instead ${replacementEffect.description.replaceFirstChar { it.lowercase() }}"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer) as EventPattern.DestroyEvent
        val newEffect = replacementEffect.applyTextReplacement(replacer)
        return if (newAppliesTo !== appliesTo || newEffect !== replacementEffect)
            copy(appliesTo = newAppliesTo, replacementEffect = newEffect)
        else this
    }
}

/**
 * "If you would lose the game, instead <effect>" — the loss doesn't happen and [replacementEffect]
 * runs in its place (CR 614.1a). Exquisite Archangel: "If you would lose the game, instead exile
 * this creature and your life total becomes equal to your starting life total."
 *
 * Replaces every way a matching player would lose (CR 104.3): 0 or less life, an attempted draw
 * from an empty library, poison, commander damage, and "loses the game" effects. It never sees a
 * concession (the player leaves the game, CR 104.3a) nor an opponent winning. A "can't lose the
 * game" effect wins over it: there is no loss to replace. The rest uses no stack and runs before
 * anything else — inside the same state-based-action pass, or at the end of the losing
 * instruction; its source is this permanent and "you" is its controller. Simultaneous reasons to
 * lose in one pass (0 life *and* ten poison) are one event, replaced once; a reason that still
 * holds afterwards (the poison) makes the player lose at the next check unless another
 * replacement applies. Where players lose as a team (Two-Headed Giant, CR 810.8a) it protects the
 * whole team.
 *
 * Not [ReplaceLifeReductionToZero]: that one watches the life total and so never sees a poison or
 * empty-library loss. Not [GrantCantLoseGame]: that one stops the loss outright, every time, and
 * runs nothing.
 *
 * @param replacementEffect what happens instead
 * @param appliesTo whose loss this replaces: `Player.You` (default; the whole team where players
 *        lose as a team), `Player.EachOpponent`, or `Player.Each` / `Player.Any`. Other player
 *        references never apply.
 */
@SerialName("ReplaceGameLossWith")
@Serializable
data class ReplaceGameLossWith(
    val replacementEffect: Effect,
    override val appliesTo: EventPattern.PlayerLostGameEvent = EventPattern.PlayerLostGameEvent(Player.You)
) : ReplacementEffect {
    override val description: String = buildString {
        append("If ")
        when (appliesTo.player) {
            Player.You -> append("you")
            Player.EachOpponent -> append("an opponent")
            else -> append("a player")
        }
        append(" would lose the game, instead ")
        append(replacementEffect.description.replaceFirstChar { it.lowercase() })
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newEffect = replacementEffect.applyTextReplacement(replacer)
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        return if (newEffect !== replacementEffect || newAppliesTo !== appliesTo)
            copy(replacementEffect = newEffect, appliesTo = newAppliesTo) else this
    }
}

/**
 * "If <permanent> would be destroyed, regenerate it" — static regeneration (CR 701.19b). Each time a
 * matching permanent would be destroyed, instead remove all damage marked on it, its controller taps
 * it, and it's removed from combat. Mossbridge Troll, Clergy of the Holy Nimbus.
 *
 * Unlike a regeneration shield ([com.wingedsheep.sdk.scripting.effects.RegenerateEffect]) nothing is
 * spent: it applies to every destruction for as long as the ability exists. It *is* regeneration, so
 * "can't be regenerated" (a CantBeRegenerated effect, or a Wrath-style "they can't be regenerated")
 * switches it off, and it reaches every destruction a shield does — destroy effects, board wipes and
 * the lethal-damage / deathtouch state-based actions.
 *
 * Not [ReplaceDestructionWith]: that one's "instead" is whatever the card prints and runs as a rider
 * after the destroying instruction, which "can't be regenerated" doesn't touch; regeneration is fixed
 * by the rules and gated by it. Not RegenerateEffect: a shield is one-shot and lasts until end of turn.
 *
 * @param appliesTo which permanents regenerate, relative to this permanent (default: itself)
 */
@SerialName("RegenerateInsteadOfDestruction")
@Serializable
data class RegenerateInsteadOfDestruction(
    override val appliesTo: EventPattern.DestroyEvent =
        EventPattern.DestroyEvent(GameObjectFilter.Any.sourceItself())
) : ReplacementEffect {
    override val description: String = "If ${appliesTo.description}, regenerate it"

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer) as EventPattern.DestroyEvent
        return if (newAppliesTo !== appliesTo) copy(appliesTo = newAppliesTo) else this
    }
}

/**
 * When the rider of a [RedirectZoneChangeWith] happens relative to the replaced zone change.
 */
@Serializable
enum class ReplacementRiderTiming {
    /**
     * The rider is part of the replacement: it happens immediately, with no stack and no priority
     * between the move and the rider (CR 614.1). Ugin's Nexus, Darigaaz Reincarnated, The Darkness
     * Crystal, Kalitas, Traitor of Ghet. Any effect can be the rider.
     */
    WITH_REPLACEMENT,

    /**
     * "When you do, …" — a reflexive triggered ability (CR 603.12) that triggers each time the
     * replacement applies and goes on the stack the next time a player would receive priority.
     * Any effect can be the rider; it may be responded to. Head of the Hunt, Nemata, Primeval Warden.
     */
    WHEN_YOU_DO,
}

// =============================================================================
// Token Creation Replacement Effects
// =============================================================================

/**
 * Replace token creation with creating token copies of the permanent this source is attached to.
 *
 * Works for both Equipment (attached creature) and Auras (enchanted artifact / creature / etc.).
 * The source must have an [com.wingedsheep.engine.state.components.battlefield.AttachedToComponent]
 * — the engine looks at that to find the permanent to copy.
 *
 * Examples:
 * - Mirrormind Crown — "As long as this Equipment is attached to a creature, the first time
 *   you would create one or more tokens each turn, you may instead create that many tokens
 *   that are copies of equipped creature."
 *     `ReplaceTokenCreationWithCopy(attachmentVerb = "equipped")`
 * - Moonlit Meditation — "Enchant artifact or creature you control. The first time you would
 *   create one or more tokens each turn, you may instead create that many tokens that are
 *   copies of enchanted permanent."
 *     `ReplaceTokenCreationWithCopy(attachmentVerb = "enchanted")`
 *
 * @param optional If true, the player may choose whether to apply the replacement ("you may")
 * @param oncePerTurn If true, only applies to the first token creation each turn
 * @param attachmentVerb Word used in the description for the attached permanent
 *        (e.g. "equipped", "enchanted", "fortified"). Display-only — behavior is driven
 *        entirely by the source's [com.wingedsheep.engine.state.components.battlefield.AttachedToComponent]
 *        and validated at cast / attach time by auraTarget / equipmentTarget.
 */
@SerialName("ReplaceTokenCreationWithCopy")
@Serializable
data class ReplaceTokenCreationWithCopy(
    override val optional: Boolean = true,
    val oncePerTurn: Boolean = true,
    val attachmentVerb: String = "attached",
    override val appliesTo: EventPattern = EventPattern.TokenCreationEvent(),
    /** With a filter, choose the permanent to copy as the event is replaced, without targeting. */
    val chooseCopy: GameObjectFilter? = null,
    override val restrictions: List<Condition> = emptyList(),
) : ReplacementEffect {
    override val description: String = buildString {
        if (oncePerTurn) append("The first time ")
        else append("If ")
        append("you would create one or more tokens")
        if (oncePerTurn) append(" each turn")
        append(", ")
        if (optional) append("you may instead ")
        else append("instead ")
        append("create that many tokens that are copies of ")
        if (chooseCopy != null) append("a chosen ${chooseCopy.description}")
        else append("$attachmentVerb permanent")
    }

    override fun applyTextReplacement(replacer: TextReplacer): ReplacementEffect {
        val newAppliesTo = appliesTo.applyTextReplacement(replacer)
        val newFilter = chooseCopy?.applyTextReplacement(replacer)
        val newRestrictions = restrictions.map { it.applyTextReplacement(replacer) }
        return if (newAppliesTo !== appliesTo || newFilter != chooseCopy || newRestrictions != restrictions)
            copy(appliesTo = newAppliesTo, chooseCopy = newFilter, restrictions = newRestrictions) else this
    }
}

// =============================================================================
// Generic Replacement Effect
// =============================================================================
