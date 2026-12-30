package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.util.numberToWord
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Which side of a control change an [EventPattern.ControlChangeEvent] ability watches, relative to
 * the ability's controller.
 */
@Serializable
enum class ControlChangeDirection {
    /** "When you **gain** control …": the ability's controller is the *new* controller. */
    GAINED,

    /** "When you **lose** control …": the ability's controller was the *old* controller. */
    LOST
}

/**
 * Which reveal outcome an [EventPattern.ExploredEvent] trigger requires (CR 701.44a).
 *
 * - [ANY] — fires on every explore, regardless of what was revealed (or if the library was empty,
 *   CR 701.44b: the permanent still explored). Backs "whenever a creature you control explores".
 * - [LAND] — fires only when the revealed card was a land (went to hand). Backs "explores a land card".
 * - [NONLAND] — fires only when the revealed card was a nonland (the +1/+1-counter branch). Backs
 *   "explores a nonland card".
 */
@Serializable
enum class ExploreReveal { ANY, LAND, NONLAND }

/**
 * Whether an activated ability's cost must include the {T} symbol — the activation-cost axis of
 * [EventPattern.AbilityActivatedEvent] (an activation) and of
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.HasActivatedAbilities] (an object that has
 * such an ability).
 *
 * - [WITH] — "an ability … with {T} in its activation cost" (Imprison, Magewright's Stone).
 * - [WITHOUT] — "an ability … without {T} in its activation cost" (Haunting Wind, Powerleech,
 *   Artifact Possession).
 */
@Serializable
enum class TapSymbolInCost { WITH, WITHOUT }

/**
 * What made a triggered ability trigger — the cause axis of [EventPattern.AbilityTriggeredEvent].
 *
 * - [ATTACK] — its source creature attacking ("whenever this creature attacks"; Firebender Ascension).
 * - [PERMANENT_ENTERING] — a permanent entering the battlefield (Strict Proctor).
 * - [FINAL_SAGA_CHAPTER] — lore counters reaching a Saga's final chapter number: the triggered
 *   ability is that Saga's final chapter ability (CR 714.2e; Historian's Boon).
 */
@Serializable
enum class AbilityTriggerCause { ATTACK, PERMANENT_ENTERING, FINAL_SAGA_CHAPTER, TURNED_FACE_UP }

/**
 * What makes a player's life total change, the cause axis of [EventPattern.LifeGainEvent] and
 * [EventPattern.LifeLossEvent].
 */
@Serializable
enum class LifeChangeCause {
    /** Anything at all. */
    Any,

    /**
     * A spell or ability that player controls: "if a spell or ability would cause its controller to gain life"
     * (Rain of Gore), "whenever a spell or ability you control causes you to lose exactly 1 life" (Sahir). It covers
     * what the spell or ability instructs, a life total it sets, and lifelink on damage it deals. It excludes what
     * another player's spell or ability does to them, lifelink on combat damage (a turn-based action, not a spell
     * or ability), and life gained or paid as a cost. A loss from damage never counts, whatever dealt it: a
     * deals-damage trigger reads that.
     */
    OwnSpellOrAbility,
}

/**
 * Represents a game event type used by both replacement effects and triggered abilities.
 *
 * This is compositional - events are specified by combining an event type
 * with filters, rather than having pre-baked scenarios.
 *
 * Example:
 * ```kotlin
 * // "Combat damage from red sources to creatures you control"
 * EventPattern.DamageEvent(
 *     recipient = Recipient.CreatureYouControl,
 *     source = GameObjectFilter.Any.withColor(Color.RED),
 *     damageType = DamageType.Combat
 * )
 * ```
 *
 * Supporting filter types are organized in the events/ subdirectory:
 * - EventFilters.kt - Recipient, DamageType, AmountFilter and the per-event predicate sets
 * - Zone.kt - Zone enumeration
 */
@Serializable
sealed interface EventPattern : TextReplaceable<EventPattern> {
    val description: String

    /**
     * [player] put a sticker on something: of [kind] when given, never of [excludeKind], and only on
     * a creature with [onCreature].
     */
    @Serializable
    @SerialName("StickerPlaced")
    data class StickerPlaced(
        val player: Player,
        val kind: com.wingedsheep.sdk.model.StickerKind? = null,
        val onCreature: Boolean = false,
        val excludeKind: com.wingedsheep.sdk.model.StickerKind? = null,
    ) : EventPattern {
        override val description: String get() = "Whenever ${player.description} put a sticker" +
            (kind?.let { " (${it.label})" } ?: "") + (if (onCreature) " on a creature" else "")
    }

    @Serializable
    @SerialName("VariantEvent")
    data class Variant(val kind: VariantEventKind) : EventPattern {
        override val description: String get() = kind.description
    }

    /** Matches when any constituent event pattern matches. */
    @SerialName("AnyOfEvents")
    @Serializable
    data class AnyOf(
        val events: List<EventPattern>,
        /** Empty for a common binding. Otherwise each atom has its own source relationship. */
        val bindings: List<TriggerBinding> = emptyList()
    ) : EventPattern {
        fun bindingAt(index: Int, common: TriggerBinding): TriggerBinding = bindings.getOrElse(index) { common }

        init {
            require(bindings.isEmpty() || bindings.size == events.size)
            require(events.size >= 2) { "AnyOf requires at least two event patterns" }
        }

        override val description: String = events.joinToString(" or ") { it.description }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val replaced = events.applyTextReplacement(replacer)
            return if (replaced == events) this else copy(events = replaced)
        }
    }

    // =========================================================================
    // Damage Events (Replacement Effect)
    // =========================================================================

    /**
     * When damage would be dealt (used by replacement effects).
     *
     * Examples:
     * - "damage would be dealt to you" → DamageEvent(recipient = Recipient.You)
     * - "combat damage would be dealt" → DamageEvent(damageType = DamageType.Combat)
     * - "damage from red sources" → DamageEvent(source = GameObjectFilter.Any.withColor(RED))
     */
    @SerialName("DamageEvent")
    @Serializable
    data class DamageEvent(
        val recipient: Recipient = Recipient.Any,
        val source: GameObjectFilter = GameObjectFilter.Any,
        val damageType: DamageType = DamageType.Any,
        val amount: AmountFilter = AmountFilter.Any
    ) : EventPattern {
        override val description: String = buildString {
            if (amount != AmountFilter.Any) {
                append(amount.description)
                append(" ")
            }
            if (damageType != DamageType.Any) {
                append(damageType.description)
                append(" ")
            }
            append("damage would be dealt to ")
            append(recipient.description)
            if (source != GameObjectFilter.Any) {
                append(" from ")
                append(source.description)
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newRecipient = recipient.applyTextReplacement(replacer)
            val newSource = source.applyTextReplacement(replacer)
            return if (newRecipient === recipient && newSource === source) this
            else copy(recipient = newRecipient, source = newSource)
        }
    }

    // =========================================================================
    // Zone Change Events
    // =========================================================================

    /**
     * When an object changes zones.
     *
     * Used by both replacement effects ("would enter/die") and triggers ("enters/dies").
     * When [to] is null, matches any destination zone (e.g., "leaves the battlefield").
     *
     * Examples:
     * - "a card would be put into a graveyard" → ZoneChangeEvent(to = Zone.GRAVEYARD)
     * - "a creature would enter the battlefield" → ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.BATTLEFIELD)
     * - "a creature would die" → ZoneChangeEvent(filter = GameObjectFilter.Creature, from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD)
     * - "leaves the battlefield" → ZoneChangeEvent(from = Zone.BATTLEFIELD, to = null)
     */
    @SerialName("ZoneChangeEvent")
    @Serializable
    data class ZoneChangeEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val from: Zone? = null,
        val to: Zone? = null,
        val excludeTo: Zone? = null,
        /**
         * When true, the trigger fires only if the battlefield exit was **not** a sacrifice
         * (CR 701.21) — Urza's Miter: "...is put into a graveyard from the battlefield, if it
         * wasn't sacrificed...". Only meaningful for `from = BATTLEFIELD` patterns; the matcher
         * reads the triggering event's sacrifice flag.
         */
        val excludeSacrifice: Boolean = false,
        /**
         * When true, the trigger fires only if this object left the battlefield because it was
         * exiled as a material to pay a Craft cost (CR 702.167) — "When this creature is exiled
         * from the battlefield while you're activating a craft ability" (Market Gnome). Only
         * meaningful for `from = BATTLEFIELD, to = EXILE` patterns; the matcher reads the
         * triggering event's craft-material flag, which the Craft cost payment stamps onto the
         * exile of each chosen material (and only those — an unrelated exile leaves it `false`).
         */
        val requireCraftMaterial: Boolean = false,
        /**
         * When true, the trigger fires only if this object left the battlefield because it was
         * sacrificed to pay an emerge cost (CR 702.119a) — "When you sacrifice this creature while
         * casting a spell with emerge" (Foul Emissary). The craft sibling of
         * [requireCraftMaterial]: the matcher reads the triggering event's emerge-sacrifice flag,
         * which the emerge cast's cost payment stamps on the sacrifice of the chosen creature (and
         * only that one — any other sacrifice leaves it `false`). Leave [to] null: the sacrifice
         * still happened when a replacement sends the creature somewhere other than the graveyard.
         */
        val requireEmergeSacrifice: Boolean = false,
        /** Require destruction by a resolving spell or ability controlled by an opponent. */
        val destroyedByOpponent: Boolean = false,
        /**
         * Require either a sacrifice (cost or effect) or destruction by a spell or ability, even if the
         * destination changes. State-based destruction (lethal damage) isn't seen, so don't use this for creatures.
         */
        val sacrificedOrDestroyed: Boolean = false,
        /** A resolving opposing spell or ability directly caused this departure, including a forced sacrifice. */
        val movedByOpponentEffect: Boolean = false,
        /** Require the departing battlefield object to match a record on this source. */
        val recordedAs: String? = null,
        /** Origins to omit from an otherwise unrestricted change, including entry from no zone. */
        @Serializable(with = ExcludedZoneSerializer::class)
        val excludeFrom: Set<Zone> = emptySet(),
        /** One trigger for cards entering the same destination in a simultaneous instruction. */
        val batch: Boolean = false,
    ) : EventPattern {
        override val description: String = buildString {
            append(describeObjectForEvent(filter))
            if (excludeTo != null && from != null) {
                append(" would leave ${from.displayName} without ${if (excludeTo == Zone.GRAVEYARD) "dying" else "going to ${excludeTo.displayName}"}")
            } else if (to != null) {
                append(" would ")
                when (to) {
                    Zone.GRAVEYARD -> {
                        if (from == Zone.BATTLEFIELD) append("die")
                        else append("be put into a graveyard")
                    }
                    Zone.BATTLEFIELD -> append("enter the battlefield")
                    Zone.EXILE -> append("be exiled")
                    Zone.HAND -> append("be returned to a hand")
                    Zone.LIBRARY -> append("be put into a library")
                    Zone.STACK -> append("be put on the stack")
                    Zone.COMMAND -> append("be put into the command zone")
                    // No card is ever moved *to* the sideboard mid-game (it is "outside the game",
                    // CR 400.11); this branch only exists for `when` exhaustiveness.
                    Zone.SIDEBOARD -> append("be put into a sideboard")
                    Zone.ANTE -> append("be anted")
                }
                if (excludeFrom.isNotEmpty()) {
                    append(" from anywhere other than ")
                    append(excludeFrom.joinToString(" or ") { it.displayName })
                }
                if (from != null && to != Zone.GRAVEYARD) {
                    append(" from ${from.displayName}")
                }
            } else if (from != null) {
                append(" would leave ${from.displayName}")
            }
            if (requireCraftMaterial) append(" while you're activating a craft ability")
            if (requireEmergeSacrifice) append(" because it was sacrificed while casting a spell with emerge")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Replacement-only: a permanent matching [filter] would be **destroyed** (CR 701.8) — by a
     * "destroy" effect or by the lethal-damage / deathtouch state-based actions (CR 704.5g, 704.5h).
     * Narrower than [ZoneChangeEvent] to the graveyard: a sacrifice, a 0-toughness death (CR
     * 704.5f) or a legend-rule move is not a destruction and never matches. The filter is evaluated
     * relative to the replacement's source, so `attachedToBySource()` reads "enchanted permanent".
     * An indestructible permanent is never destroyed, so it never matches either.
     */
    @SerialName("DestroyEvent")
    @Serializable
    data class DestroyEvent(val filter: GameObjectFilter = GameObjectFilter.Any) : EventPattern {
        override val description: String = "${describeObjectForEvent(filter)} would be destroyed"

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    // =========================================================================
    // Counter Events
    // =========================================================================

    /**
     * When counters would be placed on a permanent.
     *
     * Examples:
     * - "counters would be placed" → CounterPlacementEvent()
     * - "+1/+1 counters on creatures you control" → CounterPlacementEvent(counterType = CounterType.PLUS_ONE_PLUS_ONE, recipient = Recipient.CreatureYouControl)
     */
    @SerialName("CounterPlacementEvent")
    @Serializable
    data class CounterPlacementEvent(
        val counterType: CounterType? = null,
        val recipient: Recipient = Recipient.Any
    ) : EventPattern {
        override val description: String = buildString {
            if (counterType != null) {
                append(counterType.printed)
                append(" ")
            }
            append("counters would be placed on ")
            append(recipient.description)
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newRecipient = recipient.applyTextReplacement(replacer)
            return if (newRecipient === recipient) this
            else copy(recipient = newRecipient)
        }
    }

    // =========================================================================
    // Token Events
    // =========================================================================

    /**
     * When tokens would be created.
     *
     * Examples:
     * - "tokens under your control" → TokenCreationEvent(controller = Player.You)
     * - "tokens under an opponent's control" → TokenCreationEvent(controller = Player.EachOpponent)
     * - "any tokens" → TokenCreationEvent(controller = Player.Any)
     *
     * [controller] names the player the tokens are created under, read relative to the observing
     * ability's controller — the same [Player] vocabulary as [LifeLossEvent.player].
     */
    @SerialName("TokenCreationEvent")
    @Serializable
    data class TokenCreationEvent(
        val controller: Player = Player.You,
        val tokenFilter: GameObjectFilter? = null,
        val firstTimeEachTurn: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            append("one or more ")
            if (tokenFilter != null) {
                append(tokenFilter.description)
                append(" ")
            }
            append("tokens would be created")
            when (controller) {
                Player.Any, Player.Each -> {}
                Player.You -> append(" under your control")
                Player.EachOpponent -> append(" under an opponent's control")
                else -> append(" under ${controller.description}'s control")
            }
            if (firstTimeEachTurn) append(" for the first time each turn")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val f = tokenFilter ?: return this
            val newFilter = f.applyTextReplacement(replacer)
            return if (newFilter !== f) copy(tokenFilter = newFilter) else this
        }
    }

    // =========================================================================
    // Draw Events
    // =========================================================================

    /**
     * When a player draws a card. Fires once per individual card drawn (CR 121.2),
     * even when several cards are drawn by one effect.
     *
     * Examples:
     * - "you would draw a card" → DrawEvent(player = Player.You)
     * - "an opponent would draw" → DrawEvent(player = Player.EachOpponent)
     *
     * [firstInDrawStep] scopes the pattern by the first card the drawing player draws in
     * each of their own draw steps (CR 504.1's turn-based draw, normally): [DrawStepFirstCard.EXCLUDED]
     * is Orcish Bowmasters' "except the first card they draw in each of their draw steps";
     * [DrawStepFirstCard.ONLY] is Wiretapping's "whenever you draw your first card during each of
     * your draw steps".
     *
     * [cyclingOf] scopes the pattern by the draw's cause: non-null, only a draw a **cycling
     * ability** causes (CR 702.29a, "[Cost], Discard this card: Draw a card") matches, and only
     * when the cycled card matches the filter. The cycled card is the event's referenced object —
     * a replacement's effect reaches it as [com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity]
     * ("the cycled card"), read where it now is (its graveyard, or exile after madness).
     * Unpredictable Cyclone: `DrawEvent(cyclingOf = GameObjectFilter.Nonland)` — "if a cycling
     * ability of another nonland card would cause you to draw a card" (the Cyclone can't be cycled
     * while it is on the battlefield, so "another" needs no filter). Null — the default — is every
     * draw, whatever caused it.
     */
    @SerialName("DrawEvent")
    @Serializable
    data class DrawEvent(
        val player: Player = Player.You,
        val firstInDrawStep: DrawStepFirstCard = DrawStepFirstCard.INCLUDED,
        val cyclingOf: GameObjectFilter? = null,
        /** Apply to the first draw of a turn other than the first in each own draw step. */
        val firstOutsideNormalDraw: Boolean = false,
    ) : EventPattern {
        override val description: String = buildString {
            if (cyclingOf != null) {
                append("a cycling ability of ${articleFor(cyclingOf.description)} card would cause ")
                append(if (player == Player.You) "you" else player.description)
                append(" to draw a card")
                return@buildString
            }
            append(player.description)
            append(" would draw a card")
            if (firstOutsideNormalDraw) append(" for the first time this turn")
            when (firstInDrawStep) {
                DrawStepFirstCard.INCLUDED -> Unit
                DrawStepFirstCard.EXCLUDED -> append(" (except the first each draw step)")
                DrawStepFirstCard.ONLY -> append(" (only the first each of their draw steps)")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val f = cyclingOf ?: return this
            val newFilter = f.applyTextReplacement(replacer)
            return if (newFilter !== f) copy(cyclingOf = newFilter) else this
        }

        private fun articleFor(filterDescription: String): String =
            if (filterDescription.firstOrNull()?.lowercaseChar() in setOf('a', 'e', 'i', 'o', 'u'))
                "an $filterDescription" else "a $filterDescription"
    }

    /**
     * When a player would draw one or more cards. Fires at the beginning of the
     * draw card cycle announcing the total cards drawn.
     *
     * The [amount] parameter is the threshold that triggers the event — "if an opponent
     * would draw N or more cards".
     */
    @SerialName("DrawCardsEvent")
    @Serializable
    data class DrawCardsEvent(
        val player: Player = Player.You,
        val amount: Int = 1
    ) : EventPattern {
        override val description: String = buildString {
            append(player.description)
            append(" would draw ")
            append(numberToWord(amount))
            append(" or more cards")
        }
    }

    /**
     * A player would perform a counted action — mill, scry or surveil, or copy a spell — the
     * family [com.wingedsheep.sdk.scripting.ModifyKeywordActionAmount] resizes; [player] is whose
     * action it is, relative to the replacement's controller. Scry and surveil are replacement-only;
     * [MillEvent] doubles as the mill trigger, as [DiscardEvent] does for discards, and
     * [SpellCopiedEvent] as the "whenever you copy a spell" trigger.
     */
    @Serializable
    sealed interface KeywordActionCountEvent : EventPattern {
        val player: Player
    }

    /**
     * A player mills (CR 701.17) — both a replacement pattern and a trigger, like [DiscardEvent].
     *
     * As a replacement it is the mill *announcement*: [com.wingedsheep.sdk.scripting.ModifyKeywordActionAmount]
     * adjusts the count (The Water Crystal: "If an opponent would mill one or more cards, they mill
     * that many cards plus four instead"). [cardFilter] and [batch] don't apply there.
     *
     * As a trigger it fires on the cards a mill actually moved out of [player]'s library — only a
     * mill instruction counts, never another top-of-library-to-graveyard move (surveil, "put the top
     * card into your graveyard"). [player] is the player who milled, the owner of each milled card.
     * Per card by default: "whenever a player mills a nonland card" fires once for each matching
     * card (Glowing One), binding that card as the triggering entity. [batch] is "one or more
     * [cardFilter] cards are milled": once per mill instruction, however many players it made mill
     * (CR 603.2c — "each player mills a card" is one event), with the matching cards as the
     * trigger's captured collection (Mirelurk Queen, The Wise Mothman). "An opponent mills one or
     * more cards" fires once for each opponent who milled (Lo and Li, Royal Advisors).
     */
    @SerialName("MillEvent")
    @Serializable
    data class MillEvent(
        override val player: Player = Player.You,
        val cardFilter: GameObjectFilter? = null,
        val batch: Boolean = false
    ) : KeywordActionCountEvent {
        // Trigger wording; ModifyKeywordActionAmount spells its own "would mill" announcement.
        override val description: String = buildString {
            append(player.description)
            append(" mills ")
            if (batch) append("one or more ") else append("a ")
            if (cardFilter != null) append(cardFilter.description) else append("card")
            if (batch) append("s")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val f = cardFilter ?: return this
            val newFilter = f.applyTextReplacement(replacer)
            return if (newFilter !== f) copy(cardFilter = newFilter) else this
        }
    }

    /**
     * When a player would scry a number of cards (CR 701.22). Replacement-only:
     * used by [com.wingedsheep.sdk.scripting.ModifyKeywordActionAmount] to adjust the count at the scry
     * announcement (Kenessos, Priest of Thassa: "If you would scry a number of cards, scry that
     * many cards plus one instead"). Never matches a triggered ability — "whenever you scry" is
     * [ScriedEvent].
     */
    @SerialName("ScryEvent")
    @Serializable
    data class ScryEvent(
        override val player: Player = Player.You
    ) : KeywordActionCountEvent {
        override val description: String = "${player.description} would scry a number of cards"
    }

    /**
     * When a player would surveil a number of cards (CR 701.25). Replacement-only, the surveil twin
     * of [ScryEvent]: used by [com.wingedsheep.sdk.scripting.ModifyKeywordActionAmount] to adjust the count
     * at the surveil announcement (Enhanced Surveillance: "You may look at an additional two cards
     * each time you surveil"). Never matches a triggered ability — "whenever you surveil" is
     * [SurveiledEvent].
     */
    @SerialName("SurveilEvent")
    @Serializable
    data class SurveilEvent(
        override val player: Player = Player.You
    ) : KeywordActionCountEvent {
        override val description: String = "${player.description} would surveil a number of cards"
    }

    /**
     * When a player would learn (CR 701.48). Replacement-only: the `appliesTo` of a
     * [com.wingedsheep.sdk.scripting.ReplaceKeywordAction] over the Learn keyword action
     * (Retriever Phoenix: "if you would learn, you may instead return this card to the
     * battlefield"). [player] is matched with the replacement source's controller — or, for a
     * card in a graveyard, its owner — as "you". No printed card triggers on learning, so this
     * never matches a triggered ability.
     */
    @SerialName("LearnEvent")
    @Serializable
    data class LearnEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} would learn"
    }

    /**
     * Fires on a `CardsDrawnEvent` when the drawing player's per-turn draw count
     * crosses the specified threshold (CR 121.2 — each card drawn is an individual
     * draw, so a single multi-card draw fires at most once when the Nth card lands
     * inside that batch). Per-player count is tracked by
     * `CardsDrawnThisTurnComponent` and reset by `TurnManager` at the start of each turn.
     *
     * Used by cards like Knights of Dol Amroth: "Whenever you draw your second card
     * each turn, …".
     *
     * @param nthCard The card number that triggers this (e.g., 2 for "second card")
     * @param player Which player's draw count to track
     */
    @SerialName("NthCardDrawnEvent")
    @Serializable
    data class NthCardDrawnEvent(
        val nthCard: Int,
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = buildString {
            append(player.description)
            append(" draws ")
            append(when (player) {
                Player.You -> "your "
                else -> "their "
            })
            append(when (nthCard) {
                2 -> "second"
                3 -> "third"
                else -> "${nthCard}th"
            })
            append(" card each turn")
        }
    }

    // =========================================================================
    // Life Events
    // =========================================================================

    /**
     * When a player would gain life.
     *
     * [firstTimeEachTurn] restricts the match to the first life-gaining event for that player this
     * turn — "whenever you gain life for the first time each turn" (Leech Collector). [cause] restricts
     * it by what makes the player gain the life ([LifeChangeCause]).
     */
    @SerialName("LifeGainEvent")
    @Serializable
    data class LifeGainEvent(
        val player: Player = Player.You,
        val firstTimeEachTurn: Boolean = false,
        val cause: LifeChangeCause = LifeChangeCause.Any,
        /** A trigger can require that the spell causing the gain match this filter. */
        val causedBySpell: GameObjectFilter? = null
    ) : EventPattern {
        override val description: String = (if (causedBySpell != null)
            "a ${causedBySpell.description} spell causes ${player.description} to gain life"
        else when (cause) {
            LifeChangeCause.Any -> "${player.description} would gain life"
            LifeChangeCause.OwnSpellOrAbility -> when (player) {
                Player.Each, Player.Any -> "a spell or ability would cause its controller to gain life"
                Player.You -> "a spell or ability you control would cause you to gain life"
                else -> "a spell or ability would cause its controller (${player.description}) to gain life"
            }
        }) + if (firstTimeEachTurn) " for the first time each turn" else ""

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val filter = causedBySpell?.applyTextReplacement(replacer)
            return if (filter === causedBySpell) this else copy(causedBySpell = filter)
        }
    }

    /**
     * When a player would lose life.
     *
     * As a trigger it fires once per life-loss event by default. [batch] is the "one or more
     * [players] lose life" reading: once per simultaneous life-loss occurrence, however many matching
     * players lost life in it. [exactAmount] narrows a batch trigger to "one or more [players] each
     * lose exactly N life" (Ob Nixilis, Captive Kingpin): a matching player's simultaneous losses are
     * summed — three 1/1s dealing combat damage at once are one loss of 3 — and the trigger fires
     * once if at least one of them totals exactly N. Without a [cause] only a batch can carry it,
     * because the exact amount is a property of the whole simultaneous loss.
     *
     * [cause] restricts a per-event trigger to what makes the player lose the life ([LifeChangeCause]);
     * [exactAmount] then reads that one loss.
     *
     * [firstTimeEachTurn] restricts a per-event trigger to the losing player's first life-loss event
     * this turn — the life-loss twin of [LifeGainEvent.firstTimeEachTurn]. It is turn history, not a
     * trigger cap: a player who already lost life this turn (even before the watching permanent
     * entered) can't trigger it again until next turn. "Whenever an opponent loses life for the
     * first time during each of their turns" (Valgavoth, Harrower of Souls) pairs it with the
     * `triggerRestriction = Conditions.IsPlayersTurn(Player.TriggeringPlayer)`.
     *
     * As a replacement `appliesTo`, only [player] is read.
     */
    @SerialName("LifeLossEvent")
    @Serializable
    data class LifeLossEvent(
        val player: Player = Player.You,
        val batch: Boolean = false,
        val exactAmount: Int? = null,
        val firstTimeEachTurn: Boolean = false,
        val cause: LifeChangeCause = LifeChangeCause.Any,
    ) : EventPattern {
        init {
            require(exactAmount == null || batch || cause != LifeChangeCause.Any) { "LifeLossEvent.exactAmount needs batch = true or a cause" }
            require(!batch || cause == LifeChangeCause.Any) { "LifeLossEvent.cause is per-event only (batch = false)" }
            require(exactAmount == null || exactAmount > 0) { "LifeLossEvent.exactAmount must be positive" }
            require(!firstTimeEachTurn || !batch) { "LifeLossEvent.firstTimeEachTurn is per-event only (batch = false)" }
        }

        override val description: String = run {
            val players = when (player) {
                Player.EachOpponent -> "one or more opponents"
                Player.Each -> "one or more players"
                else -> player.description
            }
            when {
                cause == LifeChangeCause.OwnSpellOrAbility -> {
                    val amount = if (exactAmount != null) "exactly $exactAmount life" else "life"
                    val loss = when (player) {
                        Player.You -> "a spell or ability you control would cause you to lose $amount"
                        Player.Each, Player.Any -> "a spell or ability would cause its controller to lose $amount"
                        else -> "a spell or ability would cause its controller (${player.description}) to lose $amount"
                    }
                    loss + if (firstTimeEachTurn) " for the first time each turn" else ""
                }
                exactAmount != null -> "$players each lose exactly $exactAmount life"
                batch -> "$players lose life"
                firstTimeEachTurn -> "${player.description} would lose life for the first time each turn"
                else -> "${player.description} would lose life"
            }
        }
    }

    /**
     * When a player would **pay** life — life spent to satisfy a cost (CR 118.8), as opposed to
     * life lost to damage or to a "loses N life" effect. Distinct from [LifeLossEvent]: every life
     * payment reduces a life total, but only a payment is a cost the player chose to pay, and only
     * payments are replaceable by effects worded "if you would pay life" (Ashiok, Wicked
     * Manipulator). Damage and unpayable costs are never this event.
     *
     * As a trigger it is "whenever [player] pay(s) life" (Font of Agonies): once per payment,
     * matched against the life-total change the payment produced (CR 119.4 — paying life is losing
     * that much), so `DynamicAmounts.triggerLifeLost()` reads the amount paid. A [LifeLossEvent]
     * trigger still sees payments too; only this one excludes damage and "loses N life" effects.
     * A payment replaced by something else (Ashiok, Wicked Manipulator) is no longer a life payment
     * and doesn't fire it.
     */
    @SerialName("LifePaymentEvent")
    @Serializable
    data class LifePaymentEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} would pay life"
    }

    /**
     * When a player loses the game (CR 104.3 — life 0, drawing from an empty library, poison,
     * commander damage, or a "loses the game" effect). Fires from the engine's `PlayerLostEvent`,
     * which is emitted by the state-based-action / turn-based checks when a player loses.
     *
     * Use [player] to filter which player's loss is relevant (default [Player.Each] — any player).
     * For "when the chosen player loses the game" (Shinryu, Transcendent Rival) pair
     * [Player.Each] with a `triggerRestriction` comparing the triggering player to the source's
     * chosen opponent, so `Player.TriggeringPlayer` inside the effect resolves to the loser.
     *
     * @property requiredCounter The losing player must have a counter of this kind. A delayed trigger
     *   with one also ends for good once its watched player has no such counter left ("for as long as
     *   they have a contract counter").
     * @property capture The permanents of the losing player to remember as they last existed under
     *   that player's control, before they leave the game (CR 800.4a): "for each artifact and creature
     *   they controlled". The effect reads them as `CollectionSlot.TriggerCaptured`. Delayed triggers only.
     */
    @SerialName("PlayerLostGameEvent")
    @Serializable
    data class PlayerLostGameEvent(
        val player: Player = Player.Each,
        val requiredCounter: CounterType? = null,
        val capture: GameObjectFilter? = null,
    ) : EventPattern {
        override val description: String = "${player.description} loses the game" +
            (requiredCounter?.let { " while they have a ${it.printed} counter" } ?: "")

        override fun applyTextReplacement(replacer: TextReplacer): PlayerLostGameEvent {
            val newCapture = capture?.applyTextReplacement(replacer)
            return if (newCapture !== capture) copy(capture = newCapture) else this
        }
    }

    @Serializable
    @SerialName("VotingFinished")
    data object VotingFinished : EventPattern {
        override val description: String = "players finish voting"
    }

    /**
     * Whenever the Ring tempts a player (CR 701.54d). Fires after the temptee completes
     * the "the Ring tempts you" action, even if some or all of it was impossible.
     * Used by cards with "Whenever the Ring tempts you, ...".
     */
    @SerialName("RingTemptedEvent")
    @Serializable
    data class RingTemptedEvent(
        val player: Player = Player.You,
        /**
         * When true, only match temptations in which the player actually *chose* a creature as
         * their Ring-bearer (the event's `bearerId` is non-null). Models "Whenever you choose a
         * creature as your Ring-bearer" (Call of the Ring) as distinct from the plain
         * "Whenever the Ring tempts you" (which fires even when no creature could be chosen).
         */
        val requireBearerChosen: Boolean = false
    ) : EventPattern {
        override val description: String =
            if (requireBearerChosen) "${player.description} choose a creature as your Ring-bearer"
            else "the Ring tempts ${player.description}"
    }

    /**
     * Whenever a player ventures into the dungeon (CR 701.49) — once per venture, whether it entered
     * a dungeon's first room or moved the marker on, and for "venture into Undercity" too. "Whenever
     * you venture into the dungeon" (Acererak's kin) and the trigger half of "whenever you venture
     * into the dungeon or take the initiative".
     */
    @SerialName("VenturedIntoDungeonEvent")
    @Serializable
    data class VenturedIntoDungeonEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} venture into the dungeon"
    }

    /**
     * Whenever a player completes a dungeon (CR 309.7) — as the dungeon card is removed from the
     * game, by the state-based action (CR 704.5t) or by venturing from its bottommost room
     * (CR 701.49c). Dungeon Crawler's "Whenever you complete a dungeon".
     */
    @SerialName("DungeonCompletedEvent")
    @Serializable
    data class DungeonCompletedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} complete a dungeon"
    }

    /**
     * Whenever a player takes a single-holder [designation] — "when you take the initiative",
     * "whenever you become the monarch". For the initiative this fires even when the player already
     * had it (CR 726.5); for the monarch it fires only when the title actually moves, since becoming
     * the monarch again changes nothing (CR 725.3).
     */
    @SerialName("DesignationTakenEvent")
    @Serializable
    data class DesignationTakenEvent(
        val designation: com.wingedsheep.sdk.core.PlayerDesignation,
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = when (designation) {
            com.wingedsheep.sdk.core.PlayerDesignation.MONARCH -> "${player.description} become the monarch"
            com.wingedsheep.sdk.core.PlayerDesignation.INITIATIVE -> "${player.description} take the initiative"
        }
    }

    /**
     * Whenever a player scries (CR 701.22). Fires once per scry, after every card chosen
     * for the bottom/top has been moved. Carries the number of cards actually looked at,
     * which equals the scry N parameter unless the library had fewer cards available.
     * Read this count via [com.wingedsheep.sdk.scripting.values.ContextPropertyKey.TRIGGER_SCRY_COUNT]
     * for "for each card looked at" payoffs (e.g. Celeborn the Wise, Elrond Master of Healing).
     */
    @SerialName("ScriedEvent")
    @Serializable
    data class ScriedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} scries"
    }

    /**
     * Whenever a player proliferates (CR 701.34) — "Whenever you proliferate, …" (Scheming
     * Aspirant, Ezuri, Stalker of Spheres, Voidwing Hybrid from the graveyard). Fires once per
     * proliferate, after the chosen permanents and players got their counters — and also when the
     * player chose nothing or nothing had a counter: per the ONE rulings the trigger fires "even if
     * you chose no permanents or players". The targeted "put another counter of each kind on
     * target …" form of `ProliferateEffect` (Powerful Broker) is not proliferating and never fires it.
     */
    @SerialName("ProliferatedEvent")
    @Serializable
    data class ProliferatedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} proliferates"
    }

    /**
     * Whenever a player surveils (CR 701.25). Fires once per surveil, after the kept/graveyard
     * moves have all resolved. Carries the number of cards actually looked at (equals the surveil
     * N parameter unless the library had fewer cards). Read this count via
     * [com.wingedsheep.sdk.scripting.values.ContextPropertyKey.TRIGGER_SCRY_COUNT] ("the number of
     * cards looked at"). A literal "surveil 0" produces no event (CR 701.25c).
     *
     * [firstTimeEachTurn] is "surveils for the first time each turn" (Whispering Snitch): only the
     * player's first surveil event of the turn matches.
     */
    @SerialName("SurveiledEvent")
    @Serializable
    data class SurveiledEvent(
        val player: Player = Player.You,
        val firstTimeEachTurn: Boolean = false
    ) : EventPattern {
        override val description: String = "${player.description} surveils" +
            if (firstTimeEachTurn) " for the first time each turn" else ""
    }

    /**
     * Whenever a player faces a dilemma — "You face a dilemma as you choose one or more modes for a
     * spell or ability" (Star Trek). Fires once per mode choice, not once per mode: casting a modal
     * spell, activating a modal ability, putting a modal triggered ability on the stack, or a mode
     * choice made while an ability resolves. Copies of a spell keep the original's modes without
     * choosing, so they don't face one; neither does a gift-style yes/no choice built on
     * [com.wingedsheep.sdk.scripting.effects.ModalEffect] with `countsAsModalSpell = false`. The
     * per-turn count is `TurnTracker.DILEMMAS_FACED`.
     */
    @SerialName("DilemmaFacedEvent")
    @Serializable
    data class DilemmaFacedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} faces a dilemma"
    }

    /**
     * Whenever a player scries **or** surveils (CR 701.22 / 701.25) — the combined look-at-top
     * trigger used by "Whenever you scry or surveil, …" (Matoya, Archon Elder). Matches either a
     * scry or a surveil event from [player]; the cards-looked-at count is exposed the same way as
     * the individual triggers (TRIGGER_SCRY_COUNT).
     */
    @SerialName("ScriedOrSurveiledEvent")
    @Serializable
    data class ScriedOrSurveiledEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} scries or surveils"
    }

    /**
     * Whenever [player] clashes (CR 701.30) — "Whenever you clash, …" (Entangling Trap, Rebellion
     * of the Flamekin) and, with [requireWin], "Whenever you clash **and win**, …" (Sylvan Echoes).
     * Fires once per clashing player, after the clash has fully ended: both cards revealed, both
     * top-or-bottom decisions made and both moves resolved (the printed reminder text says so
     * outright — "this ability triggers after the clash ends").
     *
     * **Both participants clash, not just the initiator.** A clash names two players — the one
     * whose spell or ability said "clash with an opponent" and the opponent they chose — and the
     * ruling on Entangling Trap and Rebellion of the Flamekin is explicit that "if you clash
     * because of a spell or ability an opponent controls, the ability will still trigger. Likewise,
     * you can still win the clash even if you weren't the player to initiate it." So the engine
     * emits one event per participant and [player] is matched against that participant, exactly as
     * [ForagedEvent] matches the player who *paid* rather than the source's controller.
     *
     * @property requireWin When true the trigger fires only for a participant who **won** the
     *   clash — the "and win" half of Sylvan Echoes' wording, which is a condition on the trigger
     *   itself rather than a gate on its effect. Cards whose payoff differs between winning and
     *   losing ("… If you won, …") leave this false and branch inside the effect instead.
     */
    @SerialName("ClashedEvent")
    @Serializable
    data class ClashedEvent(
        val player: Player = Player.You,
        val requireWin: Boolean = false
    ) : EventPattern {
        override val description: String =
            "${player.description} clashes" + if (requireWin) " and wins" else ""
    }

    /**
     * Whenever [player] discovers (CR 701.57). Fires once per discover, after the whole discover
     * process is complete — including the "cast for free or put into hand" decision (CR 701.57b: a
     * player has "discovered" only after the process finishes, "even if some or all of those
     * actions were impossible"). Carries the discover value N (the mana-value threshold used), read
     * via [com.wingedsheep.sdk.scripting.values.ContextPropertyKey.TRIGGER_DISCOVER_VALUE] so
     * "discover again for the same value" payoffs (Curator of Sun's Creation) can reuse it. The
     * event fires even when the library was empty or held no matching card.
     */
    @SerialName("DiscoveredEvent")
    @Serializable
    data class DiscoveredEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} discovers"
    }

    /**
     * Whenever [player] collects evidence (CR 701.59). Fires once per collection, after the chosen
     * cards have been exiled — and only then: a declined collection, and one that was impossible
     * under CR 701.57b, never fire it, so "whenever you collect evidence" payoffs (Surveillance
     * Monitor's Thopter, Evidence Examiner's Clue) can trust that evidence genuinely changed hands.
     *
     * Fires for **every** context the mechanic appears in — an activated-ability cost (Cryptex), a
     * cast-time additional cost (Extract a Confession), a ward cost (Axebane Ferox), and the
     * resolution-time [com.wingedsheep.sdk.scripting.effects.CollectEvidenceEffect] (Sample
     * Collector) — because all four share one payment implementation. That matters for the printed
     * cards: Surveillance Monitor's own ETB collection triggers its own payoff.
     *
     * Note that this is a *different* fact from the CR 701.57c linkage: this pattern observes any
     * collection by [player], while `Conditions.WasEvidenceCollected` asks only whether *this
     * object's own* optional cast cost was declared.
     */
    @SerialName("EvidenceCollectedEvent")
    @Serializable
    data class EvidenceCollectedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} collects evidence"
    }

    /**
     * Whenever [player] forages — CR 701.59a, "Exile three cards from your graveyard or sacrifice a
     * Food."
     *
     * The sibling of [EvidenceCollectedEvent] in every respect that matters, and modelled on it
     * deliberately. It fires only once the forage has actually been *taken*: forage has no
     * "even if you can't" clause, so a declined or unpayable forage never fires it, and a
     * "whenever you forage" payoff can trust that cards genuinely left the graveyard or a Food
     * genuinely died.
     *
     * Fires for **every** context the keyword action appears in — an activated-ability cost
     * (Camellia, the Seedmiser; Thornvault Forager), a cast-time additional cost (Feed the Cycle),
     * the graveyard-cast permission (Osteomancer Adept) and the resolution-time effect form
     * (`Patterns.Mechanic.forage`, on Bushy Bodyguard and Curious Forager). The three cost contexts
     * share one payment implementation and the effect form carries a marker
     * ([com.wingedsheep.sdk.scripting.effects.EmitForagedEventEffect]) inside each of its two modes,
     * which is the same split waterbend uses: a keyword action that is sometimes a cost and
     * sometimes an effect cannot be observed from one place.
     *
     * The forager is whoever *pays*, not the source's controller — Feed the Cycle can be cast by
     * either player and Ygra's ward is paid by an opponent — so [player] is matched against the
     * paying player carried on the engine event.
     */
    @SerialName("ForagedEvent")
    @Serializable
    data class ForagedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} forages"
    }

    /**
     * Whenever [player] foretells a card — takes the foretell special action, paying {2} and
     * exiling a card from their hand face down (CR 702.143a, 702.143c). Fires once per card
     * foretold, never for casting a foretold card from exile later (Dream Devourer ruling) and never
     * for an effect that makes a card in exile *become* foretold (CR 702.143d) — that isn't the
     * special action.
     */
    @SerialName("ForetoldEvent")
    @Serializable
    data class ForetoldEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} foretells a card"
    }

    /**
     * Whenever [player] investigates — CR 701.16a, "create a Clue token". Fires once per
     * investigate performed by `InvestigateEffect`, so "investigate twice" is two events; a card
     * that only says "create a Clue token" never fires it. The investigate counts even when a
     * replacement changed or removed the Clue it would have created.
     *
     * [firstTimeEachTurn] restricts the match to that player's first investigate this turn —
     * "whenever you investigate for the first time each turn" (Erdwal Illuminator).
     */
    @SerialName("InvestigatedEvent")
    @Serializable
    data class InvestigatedEvent(
        val player: Player = Player.You,
        val firstTimeEachTurn: Boolean = false
    ) : EventPattern {
        override val description: String = "${player.description} investigates" +
            if (firstTimeEachTurn) " for the first time each turn" else ""
    }

    /**
     * Whenever [player] solves a Case (CR 719.3a) — fires as that Case's "To solve" trigger
     * resolves and the designation is stamped, which is exactly what the printed ruling for Case
     * File Auditor says ("triggers whenever a 'to solve' ability you control resolves").
     *
     * The solving player is the Case's controller, carried on the engine event rather than looked
     * up afterwards: a Case whose Solved ability sacrifices it is already gone by the time this
     * payoff is matched.
     *
     * The designation is sticky and one-way (CR 719.3b), so this can only fire once per Case
     * object — a Case that leaves and returns is a new object and can be solved again.
     */
    @SerialName("CaseSolvedEvent")
    @Serializable
    data class CaseSolvedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} solves a Case"
    }

    /**
     * Whenever a permanent matching [filter] explores (CR 701.44), optionally gated by whether the
     * revealed card was a land ([revealedType]). The exploring permanent is the event subject, so
     * "a creature you control explores" is `filter = GameObjectFilter.Creature.youControl()` with a
     * [com.wingedsheep.sdk.scripting.TriggerBinding.ANY] binding (the observer watches every
     * matching permanent, resolving "you" to the observer's controller). Fires once per explore,
     * including the empty-library case (CR 701.44b — the permanent still explored), where
     * [revealedType] `LAND`/`NONLAND` do not match but `ANY` does.
     */
    @SerialName("ExploredEvent")
    @Serializable
    data class ExploredEvent(
        val filter: GameObjectFilter? = null,
        val revealedType: ExploreReveal = ExploreReveal.ANY
    ) : EventPattern {
        override val description: String = when (revealedType) {
            ExploreReveal.ANY -> "a permanent explores"
            ExploreReveal.LAND -> "a permanent explores a land card"
            ExploreReveal.NONLAND -> "a permanent explores a nonland card"
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Whenever a creature matching [filter] fights (CR 701.14) — "whenever a creature you control
     * fights" (Foe-Razer Regent). Fires once for **each** creature that fights, so a fight between
     * two of your creatures triggers a "creature you control" observer twice; the fighter is the
     * triggering entity ("put two +1/+1 counters on **it**"). A fight that doesn't happen (CR
     * 701.14b — a fighter left the battlefield, stopped being a creature, or became an illegal
     * target) fires nothing; one that deals no damage (0 power, prevention) still fires — the
     * creatures fought.
     *
     * Binding SELF = "whenever this creature fights"; ANY = "whenever a [filter] fights"; OTHER
     * excludes the source. Triggers are detected before state-based actions, so a fighter the
     * fight's own damage kills is still matched live in the regular battlefield trigger loop.
     */
    @SerialName("FoughtEvent")
    @Serializable
    data class FoughtEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        /** "One or more" counts simultaneous fighters once, including multiple simultaneous pairs. */
        val batch: Boolean = false
    ) : EventPattern {
        override val description: String = if (batch) "one or more ${filter.description} fight"
            else "${describeObjectForEvent(filter)} fights"

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Whenever a permanent matching [filter] connives (CR 701.50). The conniving permanent is the
     * event subject, so "a creature you control connives" is
     * `filter = GameObjectFilter.Creature.youControl()`, resolving "you" to the observing ability's
     * controller. Fires once per connive, after the draw/discard/counter process completes — CR
     * 701.50f, the permanent "connives" even if some or all of those actions were impossible (empty
     * hand, empty library).
     *
     * Only a *real* connive fires this. Connive-shaped looting that the printed card never calls
     * connive (Teo, Spirited Glider — "draw a card, then discard a card…", built from
     * [com.wingedsheep.sdk.dsl.Effects.ConniveTargeting]) is not a connive and emits nothing.
     *
     * Doubles as the `appliesTo` filter for [com.wingedsheep.sdk.scripting.ModifyKeywordAction]
     * ("if a creature you control would connive, instead …") — see that type.
     */
    @SerialName("ConnivedEvent")
    @Serializable
    data class ConnivedEvent(
        val filter: GameObjectFilter? = null
    ) : EventPattern {
        override val description: String = "a permanent connives"

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Whenever [player] performs one of the four elemental bending keyword actions in [types]
     * (CR 701.65b Airbend / 701.66b Earthbend / 701.67c Waterbend / 702.189b Firebending). Fires
     * once per bend. The default [types] set is all four, backing "Whenever you waterbend,
     * earthbend, firebend, or airbend, …" (Avatar Aang); pass a narrower set for a single-element
     * variant ("whenever you earthbend, …"). See `Triggers.you.bends(types)`.
     */
    @SerialName("BendPerformedEvent")
    @Serializable
    data class BendPerformedEvent(
        val player: Player = Player.You,
        val types: Set<BendType> = BendType.ALL
    ) : EventPattern {
        override val description: String = "${player.description} " + when {
            types == BendType.ALL -> "waterbends, earthbends, firebends, or airbends"
            types.size == 1 -> "${types.first().oracleVerb}s"
            else -> types.joinToString(", ") { "${it.oracleVerb}s" }
        }
    }

    /**
     * Whenever a player manifests dread (CR 701.60). Fires once per manifest-dread, after the
     * chosen card has been manifested and the other card(s) put into the graveyard. Per CR
     * 701.60b the trigger fires "even if some or all of those actions were impossible" (an empty
     * or one-card library), exactly like scry/surveil.
     *
     * The card(s) put into the graveyard this way are exposed to the payoff as the pipeline
     * collection [com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_CAPTURED_COLLECTION],
     * so a payoff that references "a card you put into your graveyard this way" (Paranormal
     * Analyst) can move it out of the graveyard. The collection is empty when the library held
     * fewer than two cards.
     */
    @SerialName("ManifestedDreadEvent")
    @Serializable
    data class ManifestedDreadEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} manifest dread"
    }

    // =========================================================================
    // Extra Turn Events
    // =========================================================================

    /**
     * When a player would begin an extra turn (a turn created by a spell or ability, CR 500.7).
     * Replacement-only, read by [com.wingedsheep.sdk.scripting.SkipExtraTurns]; [player] is
     * relative to the replacement's controller ([Player.Each] for Ugin's Nexus,
     * [Player.EachOpponent] for Trouble in Pairs).
     */
    @SerialName("ExtraTurnEvent")
    @Serializable
    data class ExtraTurnEvent(
        val player: Player = Player.Each
    ) : EventPattern {
        override val description: String = "${player.description} would begin an extra turn"

        /** The player in "if <subject> would begin an extra turn". */
        val subjectDescription: String
            get() = when (player) {
                Player.Each -> "a player"
                Player.EachOpponent, Player.AnOpponent -> "an opponent"
                else -> player.description
            }
    }

    // =========================================================================
    // Counter Events
    // =========================================================================

    /**
     * A spell or ability controlled by [counterer] counters a spell. As a trigger it is "whenever a
     * spell or ability you control counters a spell" (Baral, Chief of Compliance —
     * `Triggers.you.countersASpell()`); as a replacement filter it is the "would counter" of
     * [com.wingedsheep.sdk.scripting.ExileCounteredSpellInstead] (Guile).
     */
    @SerialName("CounterSpellEvent")
    @Serializable
    data class CounterSpellEvent(
        val counterer: Player = Player.You,
        /** A caster filter excludes spell copies put directly on the stack. */
        val caster: Player? = null
    ) : EventPattern {
        override val description: String = if (caster != null) {
            "a spell ${caster.description} cast is countered"
        } else when (counterer) {
            Player.You -> "a spell or ability you control counters a spell"
            else -> "a spell or ability ${counterer.description} controls counters a spell"
        }
    }

    // =========================================================================
    // Discard Events
    // =========================================================================

    /**
     * When a player would discard a card.
     */
    @SerialName("DiscardEvent")
    @Serializable
    data class DiscardEvent(
        val player: Player = Player.You,
        val cardFilter: GameObjectFilter? = null,
        /**
         * Batch ("one or more") semantics — CR 603.2c: an ability triggers only once each time
         * its trigger event occurs. When true, discarding several matching cards in one discard
         * event fires the trigger once per event instead of once per card — "Whenever you
         * discard one or more cards" (Inti, Seneschal of the Sun) vs the per-card "Whenever
         * you discard a card" (Cool but Rude). Sequential discards ("discard a card, then
         * discard a card") are separate events and still fire separately.
         */
        val batch: Boolean = false,
        /**
         * "for the first time each turn" — fires only for the discard event that carries [player]'s
         * *first* card matching [cardFilter] this turn (Veronica, Dissident Scribe: "Whenever you
         * discard one or more nonland cards for the first time each turn"). Turn history, not a cap
         * on this trigger: a matching discard earlier in the turn — even before the source was on the
         * battlefield — closes the window, which is what separates it from `oncePerTurn`. A land
         * discarded first doesn't close a nonland window. Batch-only: no printed card pairs it with
         * the per-card wording.
         */
        val firstTimeEachTurn: Boolean = false,
        /**
         * What must have caused the discard. [ZoneChangeCause.Any] (the default) is every discard;
         * [ZoneChangeCause.DiscardedByOpponentEffect] is "when a spell or ability an opponent controls
         * causes you to discard this card" (Psychic Purge) — a discard caused by a resolving spell or
         * ability whose controller is an opponent of the discarding player (including a discard paid
         * to meet that player's "unless" demand), never a cost of your own, never the cleanup-step
         * hand-size discard. The causing controller is "that player" in the effect:
         * [com.wingedsheep.sdk.scripting.references.Player.ControllerOfCause]. Read by discard
         * triggers and by `OptionalEffectDiscardDestination.appliesTo` (Nephalia Academy); the
         * zone-change replacement form of the same qualifier is `RedirectZoneChange.requiredCause`.
         * [ZoneChangeCause.NotCycled] admits every discard except one paid as a cycling cost.
         */
        val cause: ZoneChangeCause = ZoneChangeCause.Any
    ) : EventPattern {
        init {
            require(!firstTimeEachTurn || batch) {
                "DiscardEvent: firstTimeEachTurn is only defined for the batch (\"one or more\") wording"
            }
        }

        override val description: String = buildString {
            if (cause == ZoneChangeCause.DiscardedByOpponentEffect) {
                append("a spell or ability an opponent controls causes ")
                append(player.description)
                append(" to discard ")
            } else {
                append(player.description)
                append(" would discard ")
            }
            if (batch) append("one or more ")
            if (cardFilter != null) {
                append(cardFilter.description)
            } else {
                append(if (batch) "cards" else "a card")
            }
            if (firstTimeEachTurn) append(" for the first time each turn")
            if (cause == ZoneChangeCause.NotCycled) append(" and it wasn't cycled")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val f = cardFilter ?: return this
            val newFilter = f.applyTextReplacement(replacer)
            return if (newFilter !== f) copy(cardFilter = newFilter) else this
        }
    }

    // =========================================================================
    // Search Events
    // =========================================================================

    /**
     * Whenever [player] searches their library (CR 701.23). Fires once per search, after the found
     * cards have moved and the library has shuffled. Searching is the act of looking through the
     * zone (CR 701.23a) and finding a card is not required (CR 701.23b), so the trigger fires even
     * when no card was found. Scope it with [Player.EachOpponent] for "Whenever an opponent searches
     * their library" (Wan Shi Tong, Librarian) or [Player.You] for "Whenever you search your library".
     *
     * Emitted automatically by the search primitives ([com.wingedsheep.sdk.dsl.LibraryPatterns
     * .searchLibrary] / `searchMultipleZones` / `eachPlayerSearchesLibrary`) — every tutor, fetch,
     * and basic-land search fires it; no card has to opt in.
     */
    @SerialName("SearchLibraryEvent")
    @Serializable
    data class SearchLibraryEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} searches their library"
    }

    /**
     * Whenever a spell or ability causes [player] to shuffle their library (CR 701.24). The
     * search twin of [SearchLibraryEvent], and the shape Psychogenic Probe keys on.
     *
     * Deliberately restricted to spell- and ability-caused shuffles, matching the only printed
     * wording: the game rules also shuffle each library while setting up (CR 103.2) and when a
     * player mulligans (CR 103.5), and neither may fire an ability. The engine tags those two
     * emission sites, so nothing here has to know about them.
     *
     * Every shuffle primitive emits it — `Effects.ShuffleLibrary`, the shuffle leg of every
     * search pipeline, `ZonePlacement.Shuffled` moves, and the shuffle-into-library replacement
     * effects (Darksteel Colossus). Three consequences of CR 701.24 come free from being one
     * event per shuffle: a search-then-shuffle still fires it even though the found cards are
     * held out of the randomization (701.24b), a library holding zero or one cards still fires
     * it (701.24e), and two effects shuffling one library simultaneously fire it twice (701.24f).
     */
    @SerialName("ShuffleLibraryEvent")
    @Serializable
    data class ShuffleLibraryEvent(
        val player: Player = Player.Any
    ) : EventPattern {
        override val description: String =
            if (player == Player.ControllerOfCause) "a spell or ability causes its controller to shuffle their library"
            else "a spell or ability causes ${player.description} to shuffle their library"
    }

    // =========================================================================
    // Trigger-Only Events (below here — used only as trigger filters)
    // =========================================================================

    // ---- Combat Triggers ----

    /**
     * When a creature attacks.
     * Binding SELF = "when this creature attacks", ANY = "whenever a creature attacks".
     * Optional [filter] restricts which attacking creatures trigger this (e.g., nontoken creatures).
     * When filter is null and binding is ANY, triggers for creatures you control (default).
     * When filter is set, triggers for any creature matching the filter regardless of controller
     * (same pattern as [BecomesBlockedEvent]).
     */
    @SerialName("AttackEvent")
    @Serializable
    data class AttackEvent(
        val filter: GameObjectFilter? = null,
        /**
         * Extensible set of attack-time facts the trigger requires (conjunctive).
         * Each predicate is an [AttackPredicate] sealed-case — adding a new
         * attack-time mechanic (Battalion-style attacker-count gates,
         * with-another-matching-creature, …) is one new sealed-case + one
         * matcher branch, not a new field here.
         *
         * On an `ANY`/`OTHER` binding a per-attacker predicate is checked against each attacker
         * the trigger fires for, not against the trigger's source.
         *
         * Current cases: [AttackPredicate.Alone],
         * [AttackPredicate.AttackerCountAtLeast],
         * [AttackPredicate.AttackersTotalPowerAtLeast],
         * [AttackPredicate.FirstTimeEachTurn],
         * [AttackPredicate.DefenderIsPlayer],
         * [AttackPredicate.DefenderHasDesignation],
         * [AttackPredicate.DefenderIsBattle],
         * [AttackPredicate.AloneAgainstPlayer],
         * [AttackPredicate.AttackedAlongsideGreaterPower].
         */
        val requires: Set<AttackPredicate> = emptySet(),
    ) : EventPattern {
        override val description: String = buildString {
            if (filter != null) {
                append("a ${filter.description} attacks")
            } else {
                append("a creature attacks")
            }
            requires.forEach { append(" ").append(it.description) }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val f = filter ?: return this
            val newFilter = f.applyTextReplacement(replacer)
            return if (newFilter !== f) copy(filter = newFilter) else this
        }
    }

    /**
     * When you attack with at least [minAttackers] creatures.
     * Optional [attackerFilter] restricts which attackers count (e.g., Lizards only).
     * When set, the trigger fires only if at least [minAttackers] of the declared
     * attackers match the filter.
     *
     * [player] names whose attack declaration counts, read against the active player the way
     * step triggers are: [Player.You] (the default) is "whenever you attack" — your team's turn;
     * [Player.Each] is any declaration, which is how "whenever two or more creatures attack"
     * (Argent Dais) is spelled, since only the active player (team) declares attackers;
     * [Player.EachOpponent] is "whenever an opponent attacks with …", [Player.EachOtherPlayer]
     * "whenever another player attacks with …". Once per declaration.
     *
     * [attackedPlayer] set is the "… attack **a player**" form (CR 508.3e): "whenever you attack a
     * player" (Echoing Assault), "whenever one or more Halflings you control attack a player"
     * (Meriadoc Brandybuck). Only attackers declared against a *player* count — not a planeswalker
     * or battle — and [minAttackers] / [attackerFilter] are counted per attacked player. It fires
     * once for each player attacked that way, binding that player as the triggering player
     * ("that player", `Player.TriggeringPlayer`), per the cards' rulings. [attackedPlayer] scopes
     * which attacked players count, relative to the trigger's controller: [Player.Each] is any
     * player, [Player.EachOpponent] is "whenever a player attacks **one of your opponents**"
     * (Breena, the Demagogue — where "that attacking player" is then `Player.ActivePlayer`).
     * With [includePlaneswalkers], each planeswalker controlled by a matching player is also a
     * separate defender. Each firing captures only the attackers declared against that defender.
     *
     * Without [attackedPlayer] (null), every firing — battlefield, delayed (Basri Ket's −2) or emblem —
     * captures the declared attackers it counted
     * as its trigger-captured collection, so "create that many …" (Rabble Rousing) reads how many
     * creatures you attacked with, even after one leaves combat. The firing also freezes whom each
     * of them was declared attacking, for `TriggeringAttackersAttackedPlayer` ("if none of those
     * creatures attacked you" — Firemane Commando).
     */
    @SerialName("YouAttackEvent")
    @Serializable
    data class YouAttackEvent(
        val minAttackers: Int = 1,
        val attackerFilter: GameObjectFilter? = null,
        val player: Player = Player.You,
        val attackedPlayer: Player? = null,
        val includePlaneswalkers: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            val count = if (minAttackers <= 1) "one or more " else "$minAttackers or more "
            val attackers = attackerFilter?.description ?: "creatures"
            val defender = if (attackedPlayer == Player.EachOpponent) "one of your opponents" else "a player"
            when {
                attackedPlayer != null && attackerFilter == null && minAttackers <= 1 ->
                    append(if (player == Player.You) "you attack " else "a player attacks ").append(defender)
                attackedPlayer != null -> append(count).append(attackers).append(if (player == Player.You) " you control" else "").append(" attack $defender")
                player == Player.Each -> append(count).append(attackers).append(" attack")
                player == Player.EachOpponent -> append("an opponent attacks with ").append(count).append(attackers)
                player == Player.EachOtherPlayer -> append("another player attacks with ").append(count).append(attackers)
                else -> append("you attack with ").append(count).append(attackers)
            }
            if (includePlaneswalkers) append(" or a planeswalker they control")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newAttackerFilter = attackerFilter?.applyTextReplacement(replacer)
            return if (newAttackerFilter === attackerFilter) this
            else copy(attackerFilter = newAttackerFilter)
        }
    }

    /**
     * When one or more creatures attack the trigger's controller — or, with [attackedPlayer] =
     * EnchantedPlayer, the player the source Aura enchants ("whenever enchanted player is attacked").
     * Defender side of [YouAttackEvent]: fires once per [com.wingedsheep.engine.core.AttackersDeclaredEvent]
     * when at least [minAttackers] declared attackers have the trigger's controller as their defender.
     *
     * Per CR 508.3b and the Orim's Prayer ruling, creatures attacking a planeswalker controlled
     * by the trigger's controller do **not** count toward this trigger — only attackers
     * declared against the player themself. That is the default, and it is what "creatures attack
     * you" prints.
     *
     * [defenders] names which defenders count ([AttackedDefenders]): the player alone (the
     * default), "you **and/or planeswalkers you control**" (Tomik, Wielder of Law — it widens only
     * which attackers *count*; the trigger is still the defending player's), or "whenever an
     * opponent attacks **a planeswalker you control** with one or more creatures" (Oath of Kaya),
     * which fires once for each of the controller's planeswalkers attacked by at least
     * [minAttackers] creatures, binding the attacking player as "that player" and the planeswalker
     * as the triggering entity. Battles are never included: "planeswalkers you control" is
     * literal, and a battle you protect is controlled by its caster, not by you.
     *
     * [unblocked] is the "… attack you **and aren't blocked**" form (Coveted Jewel). It moves the
     * trigger from declare attackers to the end of the trigger controller's block declaration and
     * counts only the attackers with unblocked status then (CR 509.1h). In multiplayer each
     * defending player declares in turn, so it fires once, on the declaration that completes the
     * controller's team. The controller of those attackers is the triggering player ("that player").
     *
     * [attackedPlayer] names whose attack it watches when that isn't the controller's own:
     * [Player.EnchantedPlayer] is "whenever **enchanted player** is attacked" (the Curse of
     * Opulence cycle, CR 303.4 enchant player) — the trigger still belongs to the Curse's
     * controller, but only attackers declared against the player the Curse enchants count. It
     * resolves to nothing, and never fires, while the source isn't attached to a player.
     */
    @SerialName("CreaturesAttackYouEvent")
    @Serializable
    data class CreaturesAttackYouEvent(
        val minAttackers: Int = 1,
        val defenders: AttackedDefenders = AttackedDefenders.YOU,
        val unblocked: Boolean = false,
        val attackedPlayer: Player = Player.You
    ) : EventPattern {
        init {
            require(attackedPlayer == Player.You || attackedPlayer == Player.EnchantedPlayer) {
                "CreaturesAttackYouEvent: attackedPlayer supports You and EnchantedPlayer, not $attackedPlayer"
            }
            require(attackedPlayer == Player.You || (defenders == AttackedDefenders.YOU && !unblocked)) {
                "CreaturesAttackYouEvent: defenders and unblocked are only supported for attackedPlayer = You"
            }
            require(defenders != AttackedDefenders.EACH_PLANESWALKER_YOU_CONTROL || !unblocked) {
                "CreaturesAttackYouEvent: unblocked is not supported with defenders = EACH_PLANESWALKER_YOU_CONTROL"
            }
        }

        override val description: String = buildString {
            if (attackedPlayer == Player.EnchantedPlayer) {
                append(if (minAttackers <= 1) "enchanted player is attacked" else "$minAttackers or more creatures attack enchanted player")
                return@buildString
            }
            if (defenders == AttackedDefenders.EACH_PLANESWALKER_YOU_CONTROL) {
                append("an opponent attacks a planeswalker you control with ")
                append(if (minAttackers <= 1) "one or more creatures" else "$minAttackers or more creatures")
                return@buildString
            }
            append(if (minAttackers <= 1) "one or more creatures attack" else "$minAttackers or more creatures attack")
            append(if (defenders == AttackedDefenders.YOU_AND_PLANESWALKERS_YOU_CONTROL) " you and/or planeswalkers you control" else " you")
            if (unblocked) append(" and aren't blocked")
        }
    }

    /**
     * Whenever [player] plays a land (CR 305.1 — the special land-play action). [fromZone], when
     * set, restricts to lands *played* from that zone: "whenever you play a land from exile" (Pia
     * Nalaar, Consul of Revival) is `fromZone = Zone.EXILE`. [fromZoneOtherThan] is its complement —
     * "whenever you play a land … from anywhere other than your hand" (Shadow of the Goblin) is
     * `fromZoneOtherThan = Zone.HAND`. The two are mutually exclusive, mirroring
     * [com.wingedsheep.sdk.scripting.conditions.PlayerPlayedLandThisTurn].
     *
     * [player] reads the same vocabulary as [SpellCastEvent.player], which is what lets the two sit
     * side by side under an [AnyOf] for "whenever a player plays a land or casts a spell" (the
     * Cemetery cycle): [Player.You] for the controller's own land drop, [Player.Each] for any
     * player's, [Player.EachOpponent] for an opponent's.
     *
     * Matches the engine's `LandPlayedEvent`, which is emitted only for the land-play action, never
     * for a land an effect *puts* onto the battlefield — so this does not over-trigger on fetches,
     * reanimation, or ramp (the gap that a plain `ZoneChangeEvent(→ BATTLEFIELD)` pattern can't close).
     */
    @SerialName("LandPlayedEvent")
    @Serializable
    data class LandPlayedEvent(
        val fromZoneOtherThan: Zone? = null,
        val player: Player = Player.You,
        val fromZone: Zone? = null,
        val excludeSelf: Boolean = false
    ) : EventPattern {
        init {
            require(fromZone == null || fromZoneOtherThan == null) {
                "LandPlayedEvent: fromZone and fromZoneOtherThan are mutually exclusive"
            }
        }

        override val description: String = buildString {
            append(if (player == Player.You) "you play " else "a player plays ")
            append(if (excludeSelf) "another land" else "a land")
            val possessive = if (player == Player.You) "your" else "their"
            if (fromZone != null) append(" from ${if (fromZone == Zone.EXILE) "exile" else "$possessive ${fromZone.name.lowercase()}"}")
            if (fromZoneOtherThan != null) {
                append(" from anywhere other than $possessive ${fromZoneOtherThan.name.lowercase()}")
            }
        }
    }

    /**
     * When one or more creatures attack a player who is an opponent of the trigger's controller.
     * The "your opponents are attacked" counterpart of [CreaturesAttackYouEvent]: fires once per
     * [com.wingedsheep.engine.core.AttackersDeclaredEvent] when at least [minAttackers] declared
     * attackers have one of the controller's opponents as their defender. As with the "you" side,
     * only attackers declared against an opponent *player* count (not against a planeswalker the
     * opponent controls). Party Dude level 3.
     */
    @SerialName("CreaturesAttackYourOpponentEvent")
    @Serializable
    data class CreaturesAttackYourOpponentEvent(
        val minAttackers: Int = 1
    ) : EventPattern {
        override val description: String = if (minAttackers <= 1) {
            "one or more of your opponents are attacked"
        } else {
            "$minAttackers or more creatures attack your opponents"
        }
    }

    /**
     * When a creature blocks.
     * Binding SELF = "when this creature blocks".
     * Binding ANY + filter = "whenever a [filter] blocks" — fires once per matching blocker.
     *
     * [attackerFilter] restricts the blocked attacker (e.g. "blocks a creature with flying").
     * When set with SELF or ATTACHED binding, fires once per blocked attacker matching the filter
     * and sets TriggerContext.triggeringEntityId to that attacker (Skystinger; with ATTACHED the
     * blocker is the equipped/enchanted creature — Shield of the Righteous).
     * With ANY binding, the blocker is the triggering entity once per matching block
     * (Righteous Indignation).
     *
     * [minBlockedAttackers] raises the bar to "blocks *N or more* creatures" (Lairwatch Giant),
     * the blocking-side mirror of [CreaturesAttackYourOpponentEvent.minAttackers]. It fires **once**
     * for the whole combat rather than once per blocked attacker, because "blocks two or more
     * creatures" is one event no matter how many are blocked. SELF binding only — the detector's
     * ANY branch fans out per blocker and has no count to read — and `Triggers.<subject>.blocks(attackerFilter, minBlockedAttackers)` rejects the
     * other combinations rather than silently misfiring.
     *
     * [batch] is the "whenever one or more [filter] block" wording (Tide of War): one trigger per
     * block declaration however many matching creatures block, and none when no matching creature
     * blocks (CR 603.2c). ANY binding only; incompatible with [attackerFilter] and
     * [minBlockedAttackers], which are per-blocker questions.
     */
    @SerialName("BlockEvent")
    @Serializable
    data class BlockEvent(
        val filter: GameObjectFilter? = null,
        val attackerFilter: GameObjectFilter? = null,
        val minBlockedAttackers: Int = 1,
        val batch: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            if (batch) {
                append(if (filter != null) "one or more ${filter.description} block" else "one or more creatures block")
                return@buildString
            }
            append(if (filter != null) "a ${filter.description} blocks" else "a creature blocks")
            if (minBlockedAttackers > 1) {
                append(" $minBlockedAttackers or more creatures")
            } else if (attackerFilter != null) {
                append(" a ${attackerFilter.description}")
            }
        }
        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter?.applyTextReplacement(replacer)
            val newAttackerFilter = attackerFilter?.applyTextReplacement(replacer)
            val filterChanged = newFilter !== filter
            val attackerChanged = newAttackerFilter !== attackerFilter
            return if (filterChanged || attackerChanged) copy(filter = newFilter, attackerFilter = newAttackerFilter) else this
        }
    }

    /**
     * When a creature becomes blocked.
     * Binding SELF / ATTACHED = this / equipped or enchanted creature becomes blocked.
     * With those bindings, a filter matches blockers and fires once per matching blocker
     * ("becomes blocked by a [filter] creature", CR 509.3d).
     * ANY = "whenever a creature you control becomes blocked" (filter=null),
     * ANY + filter = "whenever a [filter] becomes blocked" (any controller).
     */
    @SerialName("BecomesBlockedEvent")
    @Serializable
    data class BecomesBlockedEvent(
        val filter: GameObjectFilter? = null,
        /**
         * SELF / ATTACHED with a blocker [filter] only: fire **once** per blocking event however
         * many matching creatures block — the "becomes blocked by **one or more** [filter]
         * creatures" wording (Hedron Blade; CR 509.3e's "at least a certain number" case) — instead
         * of once per matching blocker. The triggering entity is the creature that became
         * blocked ("it gains deathtouch"), as in the unfiltered form, and every matching blocker is
         * captured (`CollectionSlot.TriggerCaptured`). An effect that later adds a
         * matching blocker can trigger it again.
         */
        val oncePerCombat: Boolean = false
    ) : EventPattern {
        init {
            require(!oncePerCombat || filter != null) {
                "BecomesBlockedEvent.oncePerCombat needs a blocker filter — unfiltered becomes-blocked already fires once"
            }
        }

        override val description: String = buildString {
            if (filter != null) {
                append("a ${filter.description} becomes blocked")
            } else {
                append("a creature becomes blocked")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val f = filter ?: return this
            val newFilter = f.applyTextReplacement(replacer)
            return if (newFilter !== f) copy(filter = newFilter) else this
        }
    }

    /**
     * Synthetic "trigger" event used to wrap a [StateTriggeredAbility]'s effect into a
     * [TriggeredAbility] when the engine enqueues a state trigger onto the stack
     * (CR 603.8). This event is never matched against real game events — the engine
 * polls state-trigger conditions via the [com.wingedsheep.engine.event.StateTriggerPoller]
     * and produces a [com.wingedsheep.engine.event.PendingTrigger] directly.
     */
    @SerialName("StateConditionMetEvent")
    @Serializable
    data object StateConditionMetEvent : EventPattern {
        override val description: String = "the state condition is met"
    }

    /**
     * When an attacking creature reaches the end of the Declare Blockers step with no blockers
     * assigned to it (CR 509.3g — "attacks and isn't blocked").
     *
     * Binding SELF / ATTACHED = "whenever this / enchanted or equipped creature attacks and isn't
     * blocked" (Merchant Ship, Farrel's Mantle); [filter] must be null.
     * ANY / OTHER = "whenever a [filter] attacks and isn't blocked" (Stinkdrinker Bandit's
     * "a Rogue you control"): fires once per unblocked attacker matching [filter] (any creature
     * when null, any controller — put "you control" in the filter), and that attacker is the
     * `TriggeringEntity`, so "it gets +2/+1" targets it.
     *
     * Mirrors [BecomesBlockedEvent]. Detected (not emitted) once per unblocked attacker
     * after blocker declaration is finalized for the current combat.
     */
    @SerialName("BecomesUnblockedEvent")
    @Serializable
    data class BecomesUnblockedEvent(
        val filter: GameObjectFilter? = null,
    ) : EventPattern {
        override val description: String =
            if (filter != null) "a ${filter.description} attacks and isn't blocked"
            else "a creature attacks and isn't blocked"

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When this creature blocks or becomes blocked by a creature matching [partnerFilter].
     * Binding SELF = "when this creature blocks or becomes blocked by [filter]".
     *
     * TriggerContext.triggeringEntityId = the combat partner (the creature that matched the filter).
     * Used for Corrosive Ooze. The trigger's captured collection (`CollectionSlot.TriggerCaptured`)
     * is the pair — this (or the attached) creature, then the partner — fixed as it triggers, so
     * "destroy both creatures" (Dead-Iron Sledge) survives the Equipment moving in response.
     */
    @SerialName("BlocksOrBecomesBlockedByEvent")
    @Serializable
    data class BlocksOrBecomesBlockedByEvent(
        val partnerFilter: GameObjectFilter? = null,
        /**
         * When true, fire **once** for the whole combat instead of once per matching partner —
         * the partner-less printed wording "whenever this creature blocks or becomes blocked"
         * (Spitting Slug), which is a single trigger no matter how many creatures it is paired
         * with. `TriggerContext.triggeringEntityId` is then the first matching partner, so a
         * card that says "it" still has one, and **every** matching partner is captured in the
         * trigger's captured collection (`CollectionSlot.TriggerCaptured`), so "you may exile one
         * of those creatures" (Godsend) chooses among the creatures it was paired with *at the
         * time it triggered* — minus any that left the battlefield since (a new object, CR 400.7,
         * even when flickered back). A card that says "each creature blocking or blocked by this
         * creature" reads the set from live combat state instead
         * (`GameObjectFilter.Creature.blockingOrBlockedBySource()`).
         */
        val oncePerCombat: Boolean = false,
        /** For a global trigger, the creature paired with each candidate partner. */
        val subjectFilter: GameObjectFilter? = null
    ) : EventPattern {
        override val description: String = buildString {
            append(subjectFilter?.let { describeObjectForEvent(it) } ?: "this creature")
            append(" blocks or becomes blocked")
            if (!oncePerCombat || partnerFilter != null) {
                append(" by ")
                if (partnerFilter != null) {
                    append(describeObjectForEvent(partnerFilter))
                } else {
                    append("a creature")
                }
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val partner = partnerFilter?.applyTextReplacement(replacer)
            val subject = subjectFilter?.applyTextReplacement(replacer)
            return if (partner === partnerFilter && subject === subjectFilter) this
            else copy(partnerFilter = partner, subjectFilter = subject)
        }
    }

    // ---- Damage Triggers ----

    /**
     * When a source deals damage.
     * Binding SELF = "when this creature deals damage".
     *
     * Used for triggers on the SOURCE of damage (e.g., "whenever this creature deals combat damage to a player").
     * For triggers on the RECIPIENT ("whenever this creature is dealt damage"), use [DamageReceivedEvent].
     *
     * Fires once per damage event — one combat damage step, or one noncombat damage instruction
     * ("deals 3 damage to target creature and 2 damage to target player"). With [Recipient.Any]
     * that is once per source however many recipients it hits, the damage amount being the total:
     * "whenever an instant or sorcery spell you control deals damage" triggers once per "deals" in
     * the spell's text (Blaze Commando's 2013-04-15 ruling). A restricted [recipient] fires once
     * for each matching one.
     */
    @SerialName("DealsDamageEvent")
    @Serializable
    data class DealsDamageEvent(
        val damageType: DamageType = DamageType.Any,
        val recipient: Recipient = Recipient.Any,
        val sourceFilter: GameObjectFilter? = null,
        /** Extensible, conjunctive facts about the damage event and its source. */
        val requires: Set<com.wingedsheep.sdk.scripting.events.DamagePredicate> = emptySet(),
        /**
         * When true, the trigger fires only on damage that exceeded what was needed to be
         * lethal (CR 120.4a). Combined with the existing damageType / recipient / sourceFilter
         * gates — e.g. Fall of Cair Andros uses
         * `DealsDamageEvent(damageType = NonCombat, recipient = Matching(creatureOpponentControls),
         *  requireExcess = true)` and reads the excess via
         * `ContextPropertyKey.TRIGGER_EXCESS_DAMAGE_AMOUNT`.
         */
        val requireExcess: Boolean = false,
        /**
         * Batch ("one or more") semantics — CR 603.2c: an ability triggers only once each time
         * its trigger event occurs. When true, simultaneous damage to several matching
         * recipients (a sweeper, combat damage to multiple blockers) fires the trigger once per
         * event batch instead of once per damaged recipient — "Whenever one or more creatures
         * your opponents control are dealt excess noncombat damage" (Magmatic Galleon) vs the
         * per-recipient "Whenever a creature is dealt excess noncombat damage" (Fall of Cair
         * Andros). On a `TriggerBinding.SELF` trigger it is the source-side "whenever this deals
         * damage to one or more creatures" (Briarbridge Patrol): once per batch however many
         * matching recipients the source hit, where the unbatched form fires per recipient.
         *
         * With [Recipient.AnyPlayer] it is the source-side "whenever one or more [sources] deal damage
         * to a player" (The Thing, Ben Grimm): once for each player damaged. [Recipient.Opponent] is
         * "… to your opponents" (Malcolm, Keen-Eyed Navigator): once however many were damaged.
         */
        val batch: Boolean = false,
        /** Only damage of exactly this amount ("dealt exactly 2 damage"); null for any amount. */
        val exactAmount: Int? = null,
        /**
         * With [batch], one trigger for each source: "whenever a source you control deals damage, if at
         * least one permanent or player was dealt exactly 2 …" (Matoc, Lavamancer). Two attackers that
         * connect trigger it twice, a sweeper once.
         */
        val perSource: Boolean = false,
    ) : EventPattern {
        init {
            require(!perSource || batch) { "perSource narrows a batch" }
        }

        override val description: String = buildString {
            if (batch) {
                // Recipient-side batch wording: "one or more [recipients] are dealt … damage".
                append("one or more ")
                append(if (recipient != Recipient.Any) recipient.description else "permanents or players")
                append(" are dealt ")
                exactAmount?.let { append("exactly $it ") }
                if (requireExcess) append("excess ")
                if (damageType != DamageType.Any) {
                    append(damageType.description)
                    append(" ")
                }
                append("damage")
                if (sourceFilter != null) {
                    append(" by ")
                    append(describeObjectForEvent(sourceFilter))
                }
            } else {
                if (sourceFilter != null) {
                    append(describeObjectForEvent(sourceFilter))
                    append(" ")
                }
                append("deals ")
                exactAmount?.let { append("exactly $it ") }
                if (requireExcess) append("excess ")
                if (damageType != DamageType.Any) {
                    append(damageType.description)
                    append(" ")
                }
                append("damage")
                if (recipient != Recipient.Any) {
                    append(" to ")
                    append(recipient.description)
                }
            }
            requires.forEach { append(" ").append(it.description) }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newRecipient = recipient.applyTextReplacement(replacer)
            val newFilter = sourceFilter?.applyTextReplacement(replacer)
            return if (newRecipient !== recipient || newFilter !== sourceFilter)
                copy(recipient = newRecipient, sourceFilter = newFilter) else this
        }
    }

    /**
     * When a permanent is dealt damage.
     * Binding SELF = "whenever this creature is dealt damage".
     *
     * [source] picks between the two Oracle wordings, which trigger differently:
     * - `null` — "whenever this is dealt damage" (Fungusaur, Boros Reckoner). Damage dealt to the
     *   recipient simultaneously is one trigger event (CR 603.2c): two blockers' combat damage
     *   (CR 510.2) triggers it once, and "that much damage" is the total. The damaged permanent is
     *   the triggering entity.
     * - a filter — "whenever a [source matching it] deals damage to this" (Nested Ghoul with
     *   [GameObjectFilter.Any], Tephraderm with `Creature`). Triggers once per source, and the
     *   damage source is the triggering entity, so "that source's controller" resolves.
     *
     * [recipient] is the observer form (binding ANY / OTHER): "whenever a creature an opponent
     * controls with a bounty counter on it is dealt damage" (Termination Facilitator). It is matched
     * against the damaged permanent as the damage is dealt, and the damaged permanent is the
     * triggering entity. `null` under ANY means any recipient, players included.
     *
     * [damageType] narrows either wording to combat or noncombat damage: "whenever this is dealt
     * combat damage" (Wall of Essence) is `source = null, damageType = Combat` — still one trigger
     * per combat damage step, "that much" the total.
     */
    @SerialName("DamageReceivedEvent")
    @Serializable
    data class DamageReceivedEvent(
        val source: GameObjectFilter? = null,
        val recipient: GameObjectFilter? = null,
        val damageType: DamageType = DamageType.Any,
    ) : EventPattern {
        override val description: String = buildString {
            val damaged = recipient?.description ?: "this"
            val damage = if (damageType == DamageType.Any) "damage" else "${damageType.description} damage"
            when (source) {
                null -> append("$damaged is dealt $damage")
                GameObjectFilter.Any -> append("a source deals $damage to $damaged")
                else -> append("$damaged is dealt $damage by ${source.description}")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newSource = source?.applyTextReplacement(replacer)
            val newRecipient = recipient?.applyTextReplacement(replacer)
            return if (newSource === source && newRecipient === recipient) this
            else copy(source = newSource, recipient = newRecipient)
        }
    }

    /**
     * Whenever a creature dealt damage this turn by a matching source dies.
     *
     * - [sourceFilter] == null → the Soul Collector shape, bound SELF: "whenever a creature dealt
     *   damage by this creature this turn dies". Detection uses the
     *   DamageDealtToCreaturesThisTurnComponent on the source (this) entity.
     * - [sourceFilter] == null, bound ATTACHED → the Scythe of the Wretched shape: "whenever a creature
     *   dealt damage by *equipped* creature this turn dies". Same tracker, read off the attachment
     *   target instead of off the permanent bearing the trigger. The attachment is resolved when the
     *   creature dies, so the Equipment may have moved since the damage was dealt (its own ruling), and
     *   an unattached Equipment never fires.
     * - [sourceFilter] != null → an observer shape (binding ANY): "whenever a creature dealt damage
     *   this turn by [a source matching the filter] dies" (Shelob, Child of Ungoliant: "by a Spider
     *   you controlled"). The damaging sources are evaluated against the filter using last-known
     *   information from when the damage was dealt (CR 603.10a / 608.2h), so a Spider that died in
     *   the same combat still qualifies. The filter's controller predicate is resolved relative to
     *   the controller of the permanent bearing the trigger.
     * - As an event-based delayed trigger with a `watchedTarget` → "whenever a creature dealt damage by
     *   *that creature* dies this turn" (Touch of Moonglove): the watched creature is the damaging
     *   source, read off the dying creature's last-known damage record; it has no filter-scoped form.
     */
    @SerialName("CreatureDealtDamageBySourceDiesEvent")
    @Serializable
    data class CreatureDealtDamageBySourceDiesEvent(
        val sourceFilter: GameObjectFilter? = null,
        /**
         * Narrows the *dying* creature, orthogonally to [sourceFilter], which narrows the damaging
         * source. Trophy Hunter: "whenever a creature **with flying** dealt damage by this creature
         * this turn dies". Evaluated against the dying creature's last-known information (CR
         * 608.2h) — its ruling is explicit that the check is whether it "currently has flying",
         * i.e. as it left the battlefield, not what its printed card says.
         */
        val dyingFilter: GameObjectFilter? = null
    ) : EventPattern {
        override val description: String = buildString {
            append("whenever a ")
            append(dyingFilter?.description ?: "creature")
            append(" dealt damage ")
            if (sourceFilter == null) append("by this creature this turn dies")
            else append("this turn by ${sourceFilter.description} dies")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newSourceFilter = sourceFilter?.applyTextReplacement(replacer)
            val newDyingFilter = dyingFilter?.applyTextReplacement(replacer)
            return if (newSourceFilter === sourceFilter && newDyingFilter === dyingFilter) this
            else copy(sourceFilter = newSourceFilter, dyingFilter = newDyingFilter)
        }
    }

    /**
     * Observe actual prevention for [player] across all shields. With no player, watch only
     * the linked shield's reaction (including reactions that let the damage through).
     */
    @SerialName("DamagePreventedEvent")
    @Serializable
    data class DamagePreventedEvent(val player: Player? = null) : EventPattern {
        override val description: String = player?.let {
            "whenever damage that would be dealt to ${it.description} is prevented"
        } ?: "when damage is prevented this way"
    }

    /**
     * When a card is played (cast as a spell or played as a land) using a specific
     * "you may play this card" permission — i.e. an impulse-style "exile … you may play
     * that card this turn" grant. Used only as the spec of an event-based delayed
     * triggered ability that the granting permission links to via id, so the rider
     * ("When you play a card this way, …") fires on the stack. Mirrors the link-id
     * scoping of [DamagePreventedEvent]. (Fires of Mount Doom.)
     */
    @SerialName("CardPlayedFromPermissionEvent")
    @Serializable
    data object CardPlayedFromPermissionEvent : EventPattern {
        override val description: String = "when you play a card this way"
    }

    /** Replacement-only interception before a turn begins; separate from beginning a step. */
    @SerialName("TurnBeginEvent")
    @Serializable
    data class TurnBeginEvent(val player: Player = Player.You) : EventPattern {
        override val description: String get() = "if ${player.description} would begin a turn"
    }

    // ---- Phase/Step Triggers ----

    /**
     * At the beginning of a step.
     * [player] controls whose turn it fires on:
     * - Player.You = your upkeep/end step (controllerOnly)
     * - Player.Each = each upkeep/end step
     */
    @SerialName("StepEvent")
    @Serializable
    data class StepEvent(
        val step: Step,
        val player: Player = Player.You,
        /** Only the first upkeep this player actually takes in the game, including additional upkeeps. */
        val firstUpkeepOfGame: Boolean = false
    ) : EventPattern {
        init {
            require(!firstUpkeepOfGame || step == Step.UPKEEP)
        }

        override val description: String = buildString {
            append("at the beginning of ")
            when (player) {
                Player.You -> append("your ")
                Player.Each -> append("each ")
                else -> append("${player.description}'s ")
            }
            append(if (firstUpkeepOfGame) "first upkeep" else step.displayName)
        }
    }

    // ---- Spell/Card Triggers ----

    /**
     * When a spell is cast.
     */
    @SerialName("SpellCastEvent")
    @Serializable
    data class SpellCastEvent(
        val spellFilter: GameObjectFilter = GameObjectFilter.Any,
        val player: Player = Player.You,
        /**
         * Extensible set of cast-time facts the trigger requires (conjunctive).
         * Each predicate is a [SpellCastPredicate] sealed-case — adding a new
         * cast-time mechanic (was-copied, was-overloaded, paid-life-cost, …)
         * is one new sealed-case + one matcher branch, not a new field here.
         *
         * Current cases: [SpellCastPredicate.CastFromZone],
         * [SpellCastPredicate.WasKicked],
         * [SpellCastPredicate.PaidWithManaFromSubtype].
         */
        val requires: Set<SpellCastPredicate> = emptySet(),
    ) : EventPattern {
        override val description: String = buildString {
            append(player.description)
            append(" casts ")
            val wasKicked = SpellCastPredicate.WasKicked in requires
            val isModal = SpellCastPredicate.IsModal in requires
            val isPrepared = SpellCastPredicate.CastAsPrepareSpell in requires
            val prefixedQualifiers = listOfNotNull(
                "kicked".takeIf { wasKicked },
                "modal".takeIf { isModal },
                "prepared".takeIf { isPrepared }
            )
            val filterDesc = spellFilter.description
            val anyPrefix = prefixedQualifiers.isNotEmpty()
            if (anyPrefix) {
                append("a ")
                append(prefixedQualifiers.joinToString(" "))
                append(" ")
                if (filterDesc == "card" || filterDesc.isBlank()) append("spell") else append("$filterDesc spell")
            } else {
                if (filterDesc == "card" || filterDesc.isBlank()) {
                    append("a spell")
                } else {
                    append("a $filterDesc spell")
                }
            }
            // Suffix qualifiers (cast-from-zone, mana-source, …) in registration order.
            requires
                .filter {
                    it !is SpellCastPredicate.WasKicked && it !is SpellCastPredicate.IsModal &&
                        it !is SpellCastPredicate.CastAsPrepareSpell
                }
                .forEach { append(" ").append(it.description) }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newSpellFilter = spellFilter.applyTextReplacement(replacer)
            val rewritten = requires.toList().applyTextReplacement(replacer).toSet()
            val newRequires = if (rewritten == requires) requires else rewritten
            return if (newSpellFilter === spellFilter && newRequires === requires) this
            else copy(spellFilter = newSpellFilter, requires = newRequires)
        }
    }

    /**
     * When a spell is copied — "whenever you copy an instant or sorcery spell". A copy isn't cast
     * (CR 707.10), so this is the separate half of magecraft's "cast or copy"; join the two with
     * `Triggers.or` (or `Triggers.you.castsOrCopies`). [player] is the copy's controller — the
     * player under whose control it was put on the stack (CR 707.10), so a copy an opponent's effect
     * hands you is one *you* copied. A copy that is *cast* (CR 707.12) is a cast, not this event.
     *
     * Also the copy *announcement* for [com.wingedsheep.sdk.scripting.ModifyKeywordActionAmount]:
     * "If you would copy a spell one or more times, instead copy it that many times plus an
     * additional time" (Twinning Staff). There [player] is the copier and [spellFilter] is matched
     * against the spell being copied.
     */
    @SerialName("SpellCopiedEvent")
    @Serializable
    data class SpellCopiedEvent(
        val spellFilter: GameObjectFilter = GameObjectFilter.Any,
        override val player: Player = Player.You,
    ) : KeywordActionCountEvent {
        override val description: String = buildString {
            append(player.description)
            append(" copies ")
            val filterDesc = spellFilter.description
            if (filterDesc == "card" || filterDesc.isBlank()) append("a spell") else append("a $filterDesc spell")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = spellFilter.applyTextReplacement(replacer)
            return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
        }
    }

    /**
     * When a player casts their Nth spell in a turn.
     * Fires on SpellCastEvent when the casting player's per-turn spell count
     * crosses the specified threshold.
     *
     * Used by cards like Hearthborn Battler: "Whenever a player casts their second spell each turn"
     *
     * [spellFilter] narrows *which* spells the count runs over, so the ordinal is per-kind rather
     * than over every spell: The Queen of Dale's "casts their first **noncreature** spell each turn"
     * is `nthSpell = 1, spellFilter = GameObjectFilter.Noncreature`. The count reads the caster's
     * cast history, so it tracks casts and not resolutions — a matching spell already cast this turn
     * closes the window even if it was countered, exactly as `nthOfTypePerTurn` does for cost and
     * flash gates. `null` (the default) counts every spell, the Hearthborn Battler shape.
     *
     * @param nthSpell The spell number that triggers this (e.g., 2 for "second spell")
     * @param player Which player's spell count to track
     * @param spellFilter Restricts the count to matching spells; null counts all of them
     */
    @SerialName("NthSpellCastEvent")
    @Serializable
    data class NthSpellCastEvent(
        val nthSpell: Int,
        val player: Player = Player.Each,
        val spellFilter: GameObjectFilter? = null
    ) : EventPattern {
        override val description: String = buildString {
            append(player.description)
            append(" casts their ")
            append(when (nthSpell) {
                1 -> "first"
                2 -> "second"
                3 -> "third"
                else -> "${nthSpell}th"
            })
            append(" ")
            spellFilter?.let { append(it.description).append(" ") }
            append("spell each turn")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = spellFilter?.applyTextReplacement(replacer)
            return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
        }
    }

    /**
     * When you cast this spell — a "cast trigger" (CR 603.2) that fires on the spell's *own*
     * cast while it is on the stack; the ability travels with the spell. This is distinct from
     * [SpellCastEvent], which observes *other* spells being cast from a permanent on the
     * battlefield. A [CastThisSpellEvent] trigger is detected only via the dedicated self-cast
     * path in the engine's TriggerDetector and is never indexed against battlefield permanents,
     * so it cannot fire once the spell has resolved into a permanent.
     *
     * The controller is always the caster, so there is no player parameter. For an intervening
     * "if" (CR 603.4) such as Sage of the Skies' "if you've cast another spell this turn",
     * attach a `triggerRestriction` to the triggered ability rather than encoding it here.
     */
    @SerialName("CastThisSpellEvent")
    @Serializable
    data object CastThisSpellEvent : EventPattern {
        override val description: String = "you cast this spell"
    }

    /**
     * When you expend N — i.e., you spend your Nth total mana to cast spells
     * during a turn. Triggers at most once per turn per threshold.
     *
     * Used by Bloomburrow cards like Junkblade Bruiser.
     *
     * @param threshold The mana threshold that triggers this (e.g., 4 for "expend 4")
     * @param player Which player's spending to track
     */
    @SerialName("ExpendEvent")
    @Serializable
    data class ExpendEvent(
        val threshold: Int,
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} expends $threshold"
    }

    /**
     * When a player commits a crime (Outlaws of Thunder Junction).
     *
     * Fires when [player] casts a spell, activates an ability, or puts a triggered ability
     * on the stack with at least one initial target that is an opponent, a permanent / spell /
     * ability an opponent controls, or a card in an opponent's graveyard. Fires at most once
     * per spell or ability regardless of how many qualifying targets it has.
     *
     * Used by cards like Forsaken Miner: "Whenever you commit a crime, you may pay {B}…".
     */
    @SerialName("CommitCrimeEvent")
    @Serializable
    data class CommitCrimeEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} commit a crime"
    }

    /**
     * "Whenever day becomes night or night becomes day" (CR 731.1a) — the game *loses* one day/night
     * designation and gains the other. The game's first designation (neither → day, or neither →
     * night) is not a change between the two, so it never fires this.
     *
     * A game-level event with no subject: every permanent with this trigger sees the same change, and
     * a card that functions from another zone (Sunstreak Phoenix in a graveyard) declares that zone
     * via `triggerZone`. The daybound/nightbound transforms the change entails (CR 702.145b/e) happen
     * in the same event batch, so the trigger sees the post-transform board.
     */
    @SerialName("DayNightChangedEvent")
    @Serializable
    data object DayNightChangedEvent : EventPattern {
        override val description: String = "day becomes night or night becomes day"
    }

    /**
     * When this card becomes plotted (Outlaws of Thunder Junction). A Plot card's controller
     * pays the plot cost and exiles it from hand face up as a special action — the card is then
     * marked plotted (CR 718). This is a SELF-scoped trigger: it fires only for the very card
     * that became plotted, while it sits in exile.
     *
     * Used by cards like Aloe Alchemist: "When this card becomes plotted, target creature gets
     * +3/+2 and gains trample until end of turn."
     */
    @SerialName("BecomesPlottedEvent")
    @Serializable
    data object BecomesPlottedEvent : EventPattern {
        override val description: String = "this card becomes plotted"
    }

    /**
     * When a permanent becomes saddled (CR 702.171b) — a Saddle ability resolved on it.
     *
     * Binding SELF = "whenever this creature becomes saddled" (the Mount itself, Stubborn
     * Burrowfiend); ANY = "whenever a [filter] becomes saddled". The Mount stays on the battlefield
     * while saddled, so this matches in the regular battlefield trigger loop (unlike the
     * exile-resident plotted/door designations).
     *
     * [firstTimeEachTurn] restricts to the first time the permanent became saddled this turn —
     * Saddle may be activated again while already saddled, but the "first time each turn"
     * intervening-if only fires on the first resolution per turn.
     */
    @SerialName("BecameSaddledEvent")
    @Serializable
    data class BecameSaddledEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val firstTimeEachTurn: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            append(describeObjectForEvent(filter))
            append(" becomes saddled")
            if (firstTimeEachTurn) append(" for the first time each turn")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When a Vehicle becomes crewed — "whenever [this Vehicle] becomes crewed" means "whenever a
     * crew ability of [this Vehicle] resolves" (CR 702.122e).
     *
     * Binding SELF = "whenever this Vehicle becomes crewed" (Mobilizer Mech); ANY = "whenever a
     * [filter] becomes crewed". [firstTimeEachTurn] restricts to the first crew ability that
     * resolved on the Vehicle this turn — crew may be activated again on an already-crewed Vehicle.
     */
    @SerialName("BecameCrewedEvent")
    @Serializable
    data class BecameCrewedEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val firstTimeEachTurn: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            append(describeObjectForEvent(filter))
            append(" becomes crewed")
            if (firstTimeEachTurn) append(" for the first time each turn")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When a permanent becomes renowned (CR 702.112b) — a renown trigger resolved on it.
     *
     * Binding SELF = "when this creature becomes renowned" (Relic Seeker); ANY = "whenever a
     * [filter] becomes renowned" (Valeron Wardens: "Whenever a creature you control becomes
     * renowned, draw a card"). The renowned creature stays on the battlefield, so this matches in
     * the regular battlefield trigger loop, the same as the saddled designation.
     *
     * Fires once per permanent by construction: the designation is sticky and renown's own
     * intervening-`if` stops an already-renowned creature from triggering again (CR 702.112c), so
     * there is no "first time each turn" axis to carry.
     */
    @SerialName("BecameRenownedEvent")
    @Serializable
    data class BecameRenownedEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any
    ) : EventPattern {
        override val description: String = describeObjectForEvent(filter) + " becomes renowned"

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When the cost of a permanent's [keyword] ability is paid — "when this creature's echo cost is
     * paid" (Shah of Naar Isle). It watches the *payment*, whatever was paid, so a cost of {0}
     * counts and a declined or unaffordable one never does.
     *
     * Binding SELF = "this creature's [keyword] cost"; ANY with a [filter] = any matching
     * permanent's. [paidBy] narrows it to a payment that player made ("whenever **you** pay this
     * enchantment's cumulative upkeep", Hibernation's End), which matters once the permanent has
     * changed controllers with its upkeep trigger on the stack. Only keywords whose builder announces
     * its payment ever fire it: [Keyword.ECHO] (through
     * [com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect.keyword]) and [Keyword.CUMULATIVE_UPKEEP].
     */
    @SerialName("KeywordCostPaidEvent")
    @Serializable
    data class KeywordCostPaidEvent(
        val keyword: Keyword,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val paidBy: Player? = null
    ) : EventPattern {
        override val description: String =
            describeObjectForEvent(filter) + "'s ${keyword.displayName.lowercase()} cost is paid" +
                (paidBy?.let { " by ${it.description}" } ?: "")

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When a permanent becomes monstrous (CR 701.37b) — a monstrosity ability resolved on a
     * permanent that wasn't yet monstrous.
     *
     * Binding SELF = "when this creature becomes monstrous" (Ember Swallower); ANY = "whenever a [filter] becomes monstrous". The permanent stays on the
     * battlefield, so this matches in the regular battlefield trigger loop like [BecameRenownedEvent].
     * Fires once per permanent: the designation is sticky and monstrosity does nothing to a
     * permanent that is already monstrous.
     */
    @SerialName("BecameMonstrousEvent")
    @Serializable
    data class BecameMonstrousEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any
    ) : EventPattern {
        override val description: String = describeObjectForEvent(filter) + " becomes monstrous"

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When an Aura, Equipment, or Fortification becomes attached to a permanent or player
     * (CR 603.2f — "becomes" triggers fire only at the moment of attaching, not on a state that
     * already exists, and not on phasing in/out per CR 702.26j).
     *
     * The triggering entity is the *attachment* (the aura/equipment that became attached); the
     * permanent it attached to is carried as the attached-to entity in the trigger context
     * ([com.wingedsheep.sdk.scripting.targets.EffectTarget.AttachedToTriggeringPermanent]).
     *
     * Binding SELF = "whenever this Equipment/Aura becomes attached to a creature" (Assimilation
     * Aegis). Binding ANY with [attachmentFilter] / [attachmentController] = "whenever a [filter]
     * you control becomes attached to …" (Eriette, the Beguiler).
     *
     * @property attachmentFilter restricts which attachment qualifies (e.g. Aura, Equipment).
     * @property attachmentController restricts who must control the attachment (e.g. [Player.You]).
     * @property attachedToFilter restricts what it must attach to (e.g. a nonland permanent an
     *   opponent controls). The attached-to permanent is matched against this filter, with the
     *   triggering attachment available as the comparison reference for relative predicates
     *   (e.g. mana value at most the Aura's mana value).
     */
    @SerialName("BecomesAttachedEvent")
    @Serializable
    data class BecomesAttachedEvent(
        val attachmentFilter: GameObjectFilter = GameObjectFilter.Any,
        val attachmentController: Player = Player.Any,
        val attachedToFilter: GameObjectFilter = GameObjectFilter.Any,
    ) : EventPattern {
        override val description: String = buildString {
            append(describeObjectForEvent(attachmentFilter))
            if (attachmentController == Player.You) append(" you control")
            append(" becomes attached")
            if (attachedToFilter != GameObjectFilter.Any) {
                append(" to ${describeObjectForEvent(attachedToFilter)}")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newAttachment = attachmentFilter.applyTextReplacement(replacer)
            val newAttachedTo = attachedToFilter.applyTextReplacement(replacer)
            return if (newAttachment !== attachmentFilter || newAttachedTo !== attachedToFilter) {
                copy(attachmentFilter = newAttachment, attachedToFilter = newAttachedTo)
            } else this
        }
    }

    /**
     * When an Aura, Equipment, or Fortification becomes **unattached** from a permanent — the
     * mirror of [BecomesAttachedEvent].
     *
     * Fires on every way an attachment stops being attached to its host while that attachment
     * existed attached a moment earlier (CR 701.3d): an explicit "unattach it" effect, equipping it
     * to a *different* permanent, the attachment leaving the battlefield, the host leaving the
     * battlefield, and the CR 704.5n state-based unattach when the pairing becomes illegal (the
     * host stops being a creature, the Equipment itself becomes a creature, protection). It does
     * **not** fire for an attachment that was never attached.
     *
     * The triggering entity is the *attachment*; the permanent it came off is carried as the
     * attached-to entity in the trigger context
     * ([com.wingedsheep.sdk.scripting.targets.EffectTarget.AttachedToTriggeringPermanent]) —
     * "that permanent" in the payoff.
     *
     * Because the unattach can be *caused* by the attachment leaving the battlefield, the ability
     * fires from the attachment's last-known existence (CR 603.6e/603.10), exactly like a
     * leaves-the-battlefield trigger. The former host may likewise be gone by resolution, in which
     * case a payoff that acts on it simply does nothing — Stitcher's Graft's ruling spells this out:
     * "It also becomes unattached if the equipped creature leaves the battlefield, but the triggered
     * ability won't do anything in that case."
     *
     * Binding SELF = "whenever this Equipment becomes unattached from a permanent" (Stitcher's
     * Graft). Binding ANY with [attachmentFilter] / [attachmentController] = "whenever an Aura you
     * control becomes unattached …".
     *
     * @property attachmentFilter restricts which attachment qualifies (e.g. Aura, Equipment).
     * @property attachmentController restricts who must control the attachment (e.g. [Player.You]).
     * @property unattachedFromFilter restricts what it must have come off. Matched against the
     *   former host with the triggering attachment exposed as the comparison reference, mirroring
     *   [BecomesAttachedEvent.attachedToFilter]. Evaluated against the host's *current* state, so a
     *   host that left the battlefield matches only [GameObjectFilter.Any].
     */
    @SerialName("BecomesUnattachedEvent")
    @Serializable
    data class BecomesUnattachedEvent(
        val attachmentFilter: GameObjectFilter = GameObjectFilter.Any,
        val attachmentController: Player = Player.Any,
        val unattachedFromFilter: GameObjectFilter = GameObjectFilter.Any,
    ) : EventPattern {
        override val description: String = buildString {
            append(describeObjectForEvent(attachmentFilter))
            if (attachmentController == Player.You) append(" you control")
            append(" becomes unattached")
            if (unattachedFromFilter != GameObjectFilter.Any) {
                append(" from ${describeObjectForEvent(unattachedFromFilter)}")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newAttachment = attachmentFilter.applyTextReplacement(replacer)
            val newUnattachedFrom = unattachedFromFilter.applyTextReplacement(replacer)
            return if (newAttachment !== attachmentFilter || newUnattachedFrom !== unattachedFromFilter) {
                copy(attachmentFilter = newAttachment, unattachedFromFilter = newUnattachedFrom)
            } else this
        }
    }

    /**
     * When a player chooses one or more targets.
     *
     * Fires when [player] casts a spell, activates an ability, or puts a triggered ability
     * on the stack with at least one chosen target. Fires at most once per spell or ability
     * regardless of how many targets it has. The triggering entity is the spell/ability on
     * the stack, so an effect resolving from this trigger can read and change those targets
     * (Psychic Battle).
     */
    @SerialName("TargetsChosenEvent")
    @Serializable
    data class TargetsChosenEvent(
        val player: Player = Player.Each
    ) : EventPattern {
        override val description: String = "${player.description} chooses one or more targets"
    }

    /**
     * When a card is cycled.
     *
     * [firstTimeEachTurn] narrows it to that player's first cycle of the turn ("whenever you cycle
     * another card for the first time each turn", Valiant Rescuer). The count is per player, not
     * per observer: a card cycled earlier in the turn uses up the first time even if this
     * permanent wasn't on the battlefield yet.
     */
    @SerialName("CycleEvent")
    @Serializable
    data class CycleEvent(
        val player: Player = Player.You,
        val firstTimeEachTurn: Boolean = false
    ) : EventPattern {
        override val description: String = "${player.description} cycles a card" +
            if (firstTimeEachTurn) " for the first time each turn" else ""
    }

    // ---- Gift Triggers ----

    /**
     * When a player gives a gift (Bloomburrow gift mechanic).
     * Used by cards like Jolly Gerbils: "Whenever you give a gift, draw a card."
     */
    @SerialName("GiftGivenEvent")
    @Serializable
    data class GiftGivenEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} gives a gift"
    }

    // ---- Room Triggers (DSK) ----

    /**
     * Whenever a player fully unlocks a Room (Duskmourn mechanic).
     * A Room is fully unlocked when both of its doors have been unlocked.
     *
     * Used by Eerie abilities: "Whenever an enchantment you control enters and
     * whenever you fully unlock a Room, [effect]."
     *
     * [player] filters whose Room is unlocked (default: you).
     */
    @SerialName("RoomFullyUnlockedEvent")
    @Serializable
    data class RoomFullyUnlockedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} fully unlock a Room"
    }

    /**
     * A door of a Room becomes unlocked (CR 709.5h). Fires whenever a face is given the
     * "unlocked" designation, either at ETB (the cast face) or via the unlock special action.
     *
     * Used by face-scoped triggered abilities authored as "When you unlock this door, …".
     * The matcher is face-aware: a SELF-bound trigger matches only when the unlocked face
     * is the face the ability was authored on.
     */
    @SerialName("DoorUnlockedEvent")
    @Serializable
    data class DoorUnlockedEvent(
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = "${player.description} unlock a door"
    }

    // ---- Targeting Triggers ----

    /**
     * When a permanent (or, opt-in, a spell on the stack or a player) becomes the target of a spell
     * or ability.
     * Binding SELF = "when this creature becomes the target",
     * ANY = "whenever a creature you control becomes the target".
     *
     * The [targetFilter] restricts what type of object can trigger this
     * (e.g., Cleric creatures you control).
     *
     * By default this matches **permanent** targets only — "a creature you control" means a creature
     * on the battlefield (Pawpatch Recruit, Daru Spiritualist), not a creature spell on the stack.
     * Set [includeSpellTargets] for the rarer "... or a creature spell you control" wording, which
     * also fires when a spell on the stack is targeted; the [targetFilter] is then matched against
     * the spell's card data, so a creature spell matches a `Creature` filter (Surrak, Elusive Hunter:
     * "a creature you control or a creature spell you control becomes the target").
     *
     * Players are the third target kind and are likewise opt-in, via [playerTargets] — *which*
     * targeted players count, as a [Player] reference read relative to the trigger's controller:
     * `Player.Any` is "a player or permanent becomes the target" (Loki, God of Mischief), `Player.You`
     * is "**you** or another permanent you control becomes the target" (Valkmira, Protector's
     * Shield). Null (the default) means no player matches, so the many permanent-only triggers in
     * the pool stay unaffected by the engine emitting target events for players. The player half and
     * the object half are independent: [targetFilter] (and the binding) narrow only targeted
     * objects, [playerTargets] only targeted players — a player has no card data for a filter to read.
     *
     * [byYou] restricts to spells or abilities controlled by the trigger's controller.
     * [firstTimeEachTurn] restricts to the first time each turn. Its window follows the controller
     * axis: with [byYou] (Valiant) it is the first time a spell or ability *you control* targets it,
     * so an opponent's earlier targeting doesn't close it; unrestricted (Angelic Cub) it is the
     * first time *any* spell or ability targets it this turn.
     * [spellsOnly] restricts to "becomes the target of a **spell**" wording (King of the
     * Oathbreakers), ignoring abilities; [abilitiesOnly] is its mirror — "becomes the target of an
     * **ability**" (Loki, God of Mischief), ignoring spells. The default (neither) matches both.
     * They are mutually exclusive: asking for both would match nothing, and throws — as does the
     * equally contradictory [byYou] + [byOpponent] pair.
     *
     * [sourceFilter] is the finer-grained sibling of that pair: where [spellsOnly] says only *that*
     * a spell did the targeting, [sourceFilter] says **which kind** of spell or ability did it —
     * "becomes the target of an **Aura** spell" (Brine Comber). It is matched against the targeting
     * object's card data, so it reads the spell's printed types off the stack; a targeted-by-ability
     * event whose source is a permanent reads that permanent instead. Pair it with [spellsOnly] when
     * the printed wording says "spell", since a permanent's *ability* would otherwise match the same
     * card types (an Aura already on the battlefield targeting with an activated ability).
     *
     * [backupAbilitiesOnly] is the ability-side counterpart of [sourceFilter]: "becomes the target
     * of a **backup** ability" (Mirror-Shield Hoplite). An ability on the stack has no card data
     * for a filter to read, so the kind of ability is a marker it carries instead —
     * [TriggeredAbility.isBackup]. It implies [abilitiesOnly].
     *
     * [targetsOnlyIt] narrows to a spell or ability that targets the matched object **and no other
     * object or player** — "becomes the target of an ability that targets only it" (Agrus Kos,
     * Eternal Soldier). Every instance of the word "target" on the targeting object must point at
     * the matched object; several instances all pointed at it still match (the Agrus Kos ruling),
     * one more pointed anywhere else does not. The becomes-target sibling of
     * [com.wingedsheep.sdk.scripting.events.SpellCastPredicate.TargetsOnlySource].
     *
     * [batch] is the "**one or more** … become the target" template (CR 603.2c): the trigger fires
     * **once per targeting spell or ability**, however many of the matching objects and players it
     * targets — "Whenever you and/or one or more permanents you control become the target of a
     * spell or ability an opponent controls" (Leyline of Combustion) fires once for a spell that
     * targets you and two of your creatures. Every other axis still narrows which targets count;
     * a batch only needs one of them. Handled by the dedicated batch pass (the per-event path
     * skips it); ANY binding only. The first matching target is bound as the triggering entity,
     * and the targeting object as [com.wingedsheep.sdk.scripting.targets.EffectTarget.TargetingSource]
     * / [Player.ControllerOfCause].
     *
     * [includeObjectTargets] `false` drops the object half entirely, leaving a **player-only**
     * trigger — "whenever **you** become the target of a spell or ability an opponent controls"
     * (Amulet of Safekeeping), built by `Triggers.you.becomesTarget(...)`. It needs [playerTargets],
     * and [targetFilter] / [includeSpellTargets] / [targetsOnlyIt] / [batch] have nothing left to narrow.
     *
     * Note that [spellsOnly] / [abilitiesOnly] / [sourceFilter] narrow *what did the targeting*,
     * while [includeSpellTargets] / [playerTargets] widen *what got targeted*; the two axes
     * are independent.
     */
    @SerialName("BecomesTargetEvent")
    @Serializable
    data class BecomesTargetEvent(
        val targetFilter: GameObjectFilter = GameObjectFilter.Any,
        val byYou: Boolean = false,
        val byOpponent: Boolean = false,
        val firstTimeEachTurn: Boolean = false,
        val includeSpellTargets: Boolean = false,
        val spellsOnly: Boolean = false,
        val playerTargets: Player? = null,
        val abilitiesOnly: Boolean = false,
        val sourceFilter: GameObjectFilter? = null,
        val backupAbilitiesOnly: Boolean = false,
        val targetsOnlyIt: Boolean = false,
        val batch: Boolean = false,
        val includeObjectTargets: Boolean = true,
        /** With [abilitiesOnly], only an activated ability: "whenever you … activate an ability that targets" (Bill Potts). */
        val activatedOnly: Boolean = false
    ) : EventPattern {
        init {
            require(includeObjectTargets || playerTargets != null) {
                "BecomesTargetEvent with includeObjectTargets = false needs playerTargets — nothing would match"
            }
            require(includeObjectTargets || (targetFilter == GameObjectFilter.Any && !includeSpellTargets && !targetsOnlyIt && !batch)) {
                "A player-only BecomesTargetEvent has no object half for targetFilter/includeSpellTargets/targetsOnlyIt/batch to narrow"
            }
            require(!activatedOnly || abilitiesOnly) { "activatedOnly narrows abilitiesOnly" }
            require(!(spellsOnly && (abilitiesOnly || backupAbilitiesOnly))) {
                "BecomesTargetEvent cannot be both spellsOnly and abilitiesOnly — nothing would match"
            }
            require(!(byYou && byOpponent)) {
                "BecomesTargetEvent cannot be both byYou and byOpponent — nothing would match"
            }
        }

        override val description: String = buildString {
            when {
                // Player-only (Amulet of Safekeeping): "you become", "an opponent becomes".
                !includeObjectTargets -> append(
                    when (playerTargets) {
                        Player.You -> "you"
                        Player.EachOpponent -> "an opponent"
                        else -> "a player"
                    }
                )
                // "you and/or one or more permanents you control become the target" (Leyline of
                // Combustion) — the batch template names the objects in the plural.
                batch -> {
                    if (playerTargets != null) append("${playerTargets.description} and/or ")
                    append("one or more ")
                    append(
                        if (targetFilter == GameObjectFilter.Any) "permanents"
                        else describeObjectsForEvent(targetFilter)
                    )
                }
                playerTargets == null -> append(describeObjectForEvent(targetFilter))
                // "a player or permanent" (Loki) — deliberately not the generic
                // `describeObjectForEvent(Any)` phrasing ("a card or permanent").
                else -> {
                    append(playerTargets.description)
                    append(" or ")
                    if (targetFilter == GameObjectFilter.Any) append(if (playerTargets == Player.Any) "permanent" else "a permanent")
                    else append(describeObjectForEvent(targetFilter))
                }
            }
            // `sourceFilter` names the targeting object, so it supplies the noun the "of …"
            // phrase would otherwise fill with the bare word "spell"/"ability": "becomes the
            // target of an Aura spell". Its own article agrees with the filter's leading word.
            //
            // A subtype already implies its card type, and Magic drops the type word when one is
            // present — "an Aura spell", never "an Aura enchantment spell". So the printed noun is
            // the subtype alone whenever the filter carries one; the filter itself keeps both
            // predicates, because matching still wants the card type.
            val sourceNoun = sourceFilter?.let { f ->
                val kind = when {
                    spellsOnly -> "spell"
                    abilitiesOnly -> "ability"
                    else -> "spell or ability"
                }
                val subtype = f.cardPredicates
                    .filterIsInstance<com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype>()
                    .singleOrNull()
                    ?.takeIf { f.controllerPredicate == null && f.statePredicates.isEmpty() && f.anyOf.isEmpty() }
                "${f.indefiniteArticle} ${subtype?.description ?: f.description} $kind"
            }
            val plural = batch || (!includeObjectTargets && playerTargets == Player.You)
            val verb = if (plural) " become the target of" else " becomes the target of"
            when {
                sourceNoun != null -> append("$verb $sourceNoun")
                backupAbilitiesOnly -> append("$verb a backup ability")
                spellsOnly -> append("$verb a spell")
                abilitiesOnly -> append(if (activatedOnly) "$verb an activated ability" else "$verb an ability")
                else -> append("$verb a spell or ability")
            }
            if (byYou) append(" you control")
            if (byOpponent) append(" an opponent controls")
            if (targetsOnlyIt) append(" that targets only it")
            if (firstTimeEachTurn) append(" for the first time each turn")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = targetFilter.applyTextReplacement(replacer)
            val newSourceFilter = sourceFilter?.applyTextReplacement(replacer)
            return if (newFilter !== targetFilter || newSourceFilter !== sourceFilter)
                copy(targetFilter = newFilter, sourceFilter = newSourceFilter) else this
        }
    }

    // ---- State Change Triggers ----

    /**
     * When a permanent becomes tapped.
     * Binding SELF = "whenever this becomes tapped".
     * [filter] optionally restricts which permanents count (e.g. only creatures or
     * lands) — used with [TriggerBinding.ANY] for "whenever a creature or land becomes
     * tapped" effects (Temporal Distortion). Null = any permanent.
     */
    @SerialName("TapEvent")
    @Serializable
    data class TapEvent(
        val filter: GameObjectFilter? = null,
        /**
         * Batch ("one or more … become tapped") semantics (CR 603.2c). When true the trigger fires
         * at most **once** per simultaneous tap batch regardless of how many matching permanents
         * were tapped together (Deeproot Pilgrimage), instead of once per tapped permanent. Handled
         * by the dedicated batch pass; the per-event path skips it. ANY-binding only.
         */
        val batch: Boolean = false,
        /**
         * Who must have done the tapping, relative to the trigger's controller — the difference
         * between the passive "**a** creature becomes tapped" (null, any tap from any cause) and
         * the active "whenever **you tap** a creature an opponent controls"
         * ([com.wingedsheep.sdk.scripting.references.Player.You], Wilds of Eldraine's Hylda of the
         * Icy Crown / Icewrought Sentry / Solitary Sanctuary / Sharae of Numbing Depths).
         *
         * The tapper is the controller of the spell, ability, or cost payment that caused the
         * permanent to become tapped; a permanent tapped as a turn-based action or to pay its own
         * controller's cost is tapped by its controller. Per the Hylda ruling, a spell *you* control
         * that instructs an **opponent** to tap a creature they control makes *them* the tapper, so
         * a `You` pattern does not fire (Tangle Wire).
         *
         * "An **untapped** creature" needs no separate axis: tapping is a transition (CR 701.26a —
         * "only untapped permanents can be tapped"), so an already-tapped permanent emits no tap
         * event at all.
         */
        val tapper: Player? = null,
        /**
         * *Why* the permanent had to become tapped — the difference between the cause-agnostic
         * "whenever this becomes tapped" (null, the default, any cause) and "whenever this becomes
         * tapped **to pay a teamwork cost**" ([TapReason.TEAMWORK], Agent Maria Hill).
         *
         * Orthogonal to [tapper], which says *who* caused the tap: a teamwork tap and an attack tap
         * are both performed by the permanent's own controller, so only the reason separates them.
         * Only the causes the engine classifies can be asked for — everything else reports
         * [TapReason.UNSPECIFIED] and is matched only by a null here. See [TapReason].
         *
         * **Use `null`, never [TapReason.UNSPECIFIED], for "any cause".** Asking for `UNSPECIFIED`
         * is a legal but meaningless predicate: it matches only the taps the engine has *not*
         * classified, so its meaning would quietly shrink the day a new cause is named, and it
         * renders as no clause at all in [description]. No printed card wants it.
         */
        val reason: TapReason? = null,
        /**
         * A cause that does **not** count — the negative of [reason]: "whenever a creature an
         * opponent controls becomes tapped, **if it isn't being declared as an attacker**" is
         * `exceptReason = TapReason.ATTACK` (Verity Circle). Null, the default, excludes nothing.
         *
         * The clause reads like an intervening "if" but names the tap's own cause, which is fixed
         * the moment the tap happens, so it is checked against the event only — there is nothing to
         * re-check at resolution. Mutually exclusive with [reason]: asking for one cause already
         * excludes every other, so pairing them is either redundant or never matches.
         */
        val exceptReason: TapReason? = null,
        /**
         * Restrict to the **first time each permanent became tapped this turn** — the per-permanent
         * "if it's the first time that creature has become tapped this turn" rider (Captain America,
         * Living Legend).
         *
         * Per-*permanent*, not per-*ability*: with several creatures tapping in the same turn the
         * trigger fires once for each of them, and a creature that untaps and taps again that turn
         * fires it no second time. That is exactly what `oncePerTurn` on the ability cannot express —
         * `oncePerTurn` caps the *ability* at one firing per turn, so it would answer only the first
         * creature. The two are composable and mean different things; reach for this one whenever the
         * printed "first time" clause names the object rather than the ability.
         *
         * The window is a *becomes tapped* window, not a *was tapped* one: a permanent that **entered
         * the battlefield tapped** never became tapped (CR 701.26a — only untapped permanents can be
         * tapped), so tapping it later that turn is still its first time.
         *
         * **Per-permanent only — cannot be combined with [batch].** No printed card pairs the "one or
         * more … become tapped" wording with a first-time clause, and the two plausible readings of
         * that combination (narrow the batch to its first-time taps, versus fire only on the turn's
         * first tap *batch*) are not obviously distinguishable without one. Rather than ship a guess
         * that a future card would silently inherit, the combination is rejected outright; the first
         * real card decides the reading, and this `require` is where that decision gets recorded.
         *
         * This clause is a printed intervening "if" (CR 603.4), so a card using it wants **both**
         * checks: this rider for the check made when the trigger event occurs, and
         * `interveningIf = Conditions.TriggeringPermanentBecameTappedOnlyOnceThisTurn` for the check
         * made again at resolution. This one alone leaves the second check unimplemented.
         */
        val firstTimeEachTurn: Boolean = false
    ) : EventPattern {
        init {
            require(!(batch && firstTimeEachTurn)) {
                "TapEvent: firstTimeEachTurn is per-permanent and has no settled batch reading; " +
                    "see the field's documentation"
            }
            require(reason == null || exceptReason == null) {
                "TapEvent: reason and exceptReason are mutually exclusive"
            }
        }

        /**
         * Whether a tap made for [tapCause] passes this pattern's cause axes ([reason] /
         * [exceptReason]). The one check every tap match site (per-event, ATTACHED, batch) shares.
         */
        fun matchesCause(tapCause: TapReason): Boolean =
            (reason == null || tapCause == reason) && (exceptReason == null || tapCause != exceptReason)

        override val description: String = buildString {
            if (tapper != null) {
                append(tapper.description.replaceFirstChar { it.uppercase() })
                append(if (batch) " tap one or more " else " tap a ")
                append(filter?.description ?: "permanent")
            } else {
                append(if (batch) "one or more " else "a ")
                append(filter?.description ?: "permanent")
                append(if (batch) " become tapped" else " becomes tapped")
            }
            if (reason != null && reason != TapReason.UNSPECIFIED) {
                append(" ")
                append(reason.description)
            }
            if (firstTimeEachTurn) append(" for the first time each turn")
            if (exceptReason != null && exceptReason != TapReason.UNSPECIFIED) {
                append(", ")
                append(exceptReason.exceptDescription)
            }
        }
        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When a player taps a permanent for mana (a mana ability with {T} in its cost resolves).
     *
     * Models the "Whenever a player taps a [permanent] for mana" family: lands (Manabarbs,
     * Forbidden Orchard, C.A.M.P.) and any other mana source — an artifact (Treasure Nabber's
     * "whenever an opponent taps an artifact for mana"), a creature, a Treasure. [player] restricts
     * whose tap fires the trigger (relative to the trigger's controller — `Each` for any player,
     * `EachOpponent`, `You`). [permanentFilter] restricts which permanents count, read against the
     * tapped permanent's projected characteristics; `null` is any permanent, so a land family
     * names its type (`GameObjectFilter.Land`, optionally narrowed — only basic lands).
     *
     * Fires however the permanent was tapped to pay — a manual activation or the auto-payer — but
     * only for a mana ability with {T} in its cost (CR 106.12). [TriggerBinding.SELF] is "whenever
     * you tap this land for mana" (Forbidden Orchard); the tapped permanent is the triggering
     * entity, so the resolving effect can act on it ("gain control of that artifact"). A non-mana
     * rider: it uses the stack. A trigger that *adds* mana is a triggered mana ability
     * (CR 605.1b) — author that as `AdditionalManaOnSourceTap`.
     */
    @SerialName("PermanentTappedForMana")
    @Serializable
    data class PermanentTappedForMana(
        val player: Player = Player.Each,
        val permanentFilter: GameObjectFilter? = null
    ) : EventPattern {
        override val description: String = buildString {
            append(player.description.replaceFirstChar { it.uppercase() })
            append(" taps a ")
            append(permanentFilter?.description ?: "permanent")
            append(" for mana")
        }
        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = permanentFilter?.applyTextReplacement(replacer)
            return if (newFilter !== permanentFilter) copy(permanentFilter = newFilter) else this
        }
    }

    /**
     * When a mana ability of this permanent resolves — "Whenever a mana ability of this creature
     * resolves" (the ability Tyvar the Bellicose grants). Binding SELF only.
     *
     * Fires for *every* mana ability of the permanent, whether or not its cost has {T} and whoever
     * activated it, and however it was activated — manually or by the auto-payer. The resolving
     * effect reads the amount of mana the ability produced through
     * [com.wingedsheep.sdk.scripting.values.ContextPropertyKey.TRIGGER_MANA_PRODUCED]; mana a
     * separate triggered mana ability adds on top (Mana Flare, Elvish Guidance) is that ability's,
     * not this permanent's, and isn't counted.
     *
     * Not [PermanentTappedForMana]: that one is "tapped for mana" (CR 106.12 — only a mana ability with
     * {T} in its cost), and any permanent. Not [AbilityActivatedEvent]: activation and resolution are
     * different moments, and activation carries no amount of mana. A non-mana rider: the trigger
     * uses the stack.
     */
    @SerialName("ManaAbilityResolved")
    @Serializable
    data object ManaAbilityResolved : EventPattern {
        override val description: String = "a mana ability of this permanent resolves"
    }

    /** A mentor ability resolved with a legal target, even if its counter was prevented. */
    @Serializable
    @SerialName("Mentored")
    data object Mentored : EventPattern {
        override val description: String = "equipped creature mentors a creature"
    }

    /**
     * When a permanent becomes untapped.
     * Binding SELF = "whenever this becomes untapped".
     *
     * [batch] = true is the untap analogue of [TapEvent] batch semantics (CR 603.2c): the trigger
     * fires at most **once** per simultaneous untap batch regardless of how many matching permanents
     * were untapped together — the untap step untaps all of a player's permanents at once — instead
     * of once per untapped permanent. Handled by the dedicated batch pass
     * (`TriggerDetector.detectUntapBatchTriggers`); the per-event path skips it. ANY-binding only.
     * The untapped permanents are exposed to the payoff as the trigger's captured collection, so a
     * "put that many counters" effect can read the count. [filter] optionally restricts which
     * untapped permanents count (e.g. "permanents you control" — The Millennium Calendar).
     */
    @SerialName("UntapEvent")
    @Serializable
    data class UntapEvent(
        val filter: GameObjectFilter? = null,
        val batch: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            append(if (batch) "one or more " else "a ")
            append(filter?.description ?: "permanent")
            append(if (batch) " become untapped" else " becomes untapped")
        }
        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When a permanent phases in (Rule 702.26).
     * Binding SELF = "whenever this permanent phases in",
     * ANY = "whenever a permanent matching [filter] phases in".
     *
     * [filter] optionally restricts which permanents count (e.g. "a Spirit you control" —
     * King of the Oathbreakers). Null = any permanent. A permanent phases in during its
     * controller's untap step; the phase-in trigger then fires with the permanent back on
     * the battlefield (same object, with its counters and attachments preserved).
     */
    @SerialName("PhasesInEvent")
    @Serializable
    data class PhasesInEvent(
        val filter: GameObjectFilter? = null
    ) : EventPattern {
        override val description: String = buildString {
            append(filter?.let { describeObjectForEvent(it) } ?: "a permanent")
            append(" phases in")
        }
        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /** A permanent's own phase-out trigger uses its abilities immediately before phasing out. */
    @Serializable
    @SerialName("PhasesOutEvent")
    data object PhasesOutEvent : EventPattern {
        override val description: String = "this permanent phases out"
    }

    /**
     * When a permanent is turned face up.
     * Binding SELF = "when this is turned face up".
     */
    @SerialName("TurnFaceUpEvent")
    @Serializable
    data object TurnFaceUpEvent : EventPattern {
        override val description: String = "this is turned face up"
    }

    /**
     * When a mutating creature spell merges with a permanent (CR 702.140d). Binding SELF =
     * "whenever this creature mutates": the merged permanent — whichever of its cards carries the
     * ability, top or under — is the one that mutated. [filter] narrows *which* permanent under a
     * non-SELF binding ("whenever a creature you control mutates" — Essence Symbiote), matched
     * against the merged permanent's characteristics; that permanent is the triggering entity.
     */
    @SerialName("MutateEvent")
    @Serializable
    data class MutateEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any
    ) : EventPattern {
        override val description: String =
            if (filter == GameObjectFilter.Any) "this creature mutates" else "a ${filter.description} mutates"

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When a creature is turned face up.
     * [player] filters whose creature: [Player.You] (default), [Player.Any], etc.
     * [filter] narrows *which* creature, evaluated against the permanent's post-flip
     * (face-up) characteristics — "whenever a Detective you control is turned face up"
     * (Perimeter Enforcer) is `filter = Creature.withSubtype(Subtype.DETECTIVE)`.
     * Defaults to [GameObjectFilter.Any], i.e. any creature turned face up.
     */
    @SerialName("CreatureTurnedFaceUpEvent")
    @Serializable
    data class CreatureTurnedFaceUpEvent(
        val player: Player = Player.You,
        val filter: GameObjectFilter = GameObjectFilter.Any
    ) : EventPattern {
        override val description: String = buildString {
            append(if (filter == GameObjectFilter.Any) "a creature " else "a ${filter.description} ")
            when (player) {
                is Player.You -> append("you control ")
                is Player.Any -> {}
                else -> append("${player.description} controls ")
            }
            append("is turned face up")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter === filter) this
            else copy(filter = newFilter)
        }
    }

    /**
     * When a permanent transforms (CR 701.27).
     * [intoBackFace] filters direction: true = to back, false = to front, null = either.
     * [filter] narrows *which* permanent under a non-SELF binding ("a permanent you control
     * transforms into a Phyrexian" — Norn's Inquisitor). It is matched against the permanent's
     * characteristics *after* it turned over, so "transforms into a Phyrexian" is a filter on the
     * new face; its "you control" resolves against the trigger's controller.
     */
    @SerialName("TransformEvent")
    @Serializable
    data class TransformEvent(
        val intoBackFace: Boolean? = null,
        val filter: GameObjectFilter = GameObjectFilter.Any
    ) : EventPattern {
        override val description: String = buildString {
            append(if (filter == GameObjectFilter.Any) "this transforms" else "a ${filter.description} transforms")
            when (intoBackFace) {
                true -> append(" into its back face")
                false -> append(" into its front face")
                null -> {}
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When control of a permanent changes, in a given [direction] relative to the ability's
     * controller (CR 800.4 / 720). The [direction] selects which side of the control change the
     * ability watches:
     *  - [ControlChangeDirection.GAINED] (default): "when you **gain** control of this from another
     *    player" — the new controller is the ability's controller. With [TriggerBinding.SELF] this
     *    is the resident self-trigger (Risky Move). For an event-based **delayed** trigger scoped to
     *    a watched permanent, it fires when that permanent's controller becomes the trigger's
     *    controller.
     *  - [ControlChangeDirection.LOST]: "when you **lose** control of [the watched permanent]" — the
     *    *old* controller was the ability's controller. Used as the reflexive delayed trigger on
     *    Stolen Uniform ("When you lose control of that Equipment this turn …"). A delayed trigger
     *    of this shape fires on any control change away from you: another player steals the
     *    permanent, or your "until end of turn" steal ends in the cleanup step (Ogre Geargrabber).
     *
     * [requireOpponent] (LOST only) additionally requires the *new* controller to be an opponent of
     * the ability's controller, modelling "whenever an **opponent** gains control of a permanent from
     * you". Combined with [TriggerBinding.ANY] this is a resident, battlefield-wide watcher: it fires
     * once for every permanent the ability's controller loses to an opponent — including the source of
     * the ability itself when that source is the permanent being stolen (look-back-in-time, CR 603.10),
     * so the *old* controller is still the one who receives the trigger (Zidane, Tantalus Thief).
     *
     * The default is [ControlChangeDirection.GAINED] so existing GAIN-control self-triggers keep
     * their meaning.
     */
    @SerialName("ControlChangeEvent")
    @Serializable
    data class ControlChangeEvent(
        val direction: ControlChangeDirection = ControlChangeDirection.GAINED,
        val requireOpponent: Boolean = false
    ) : EventPattern {
        override val description: String = when (direction) {
            ControlChangeDirection.GAINED -> "you gain control of this permanent"
            ControlChangeDirection.LOST ->
                if (requireOpponent) "an opponent gains control of a permanent from you"
                else "you lose control of this permanent"
        }
    }

    // ---- Counter Triggers ----

    /**
     * When one or more counters of a specific type are placed on a permanent.
     *
     * Examples:
     * - "Whenever you put one or more +1/+1 counters on a creature you control"
     *   → CountersPlacedEvent(counterType = CounterType.PLUS_ONE_PLUS_ONE, filter = GameObjectFilter.Creature.youControl())
     * - "Whenever you put one or more +1/+1 counters on one or more other Heroes you control"
     *   → CountersPlacedEvent(counterType = CounterType.PLUS_ONE_PLUS_ONE, placedBy = Player.You,
     *     filter = GameObjectFilter.Creature.youControl().withSubtype(Subtype.HERO), batch = true)
     *     with [TriggerBinding.OTHER]
     *
     * @property counterType The counter type to match, or `null` for counters of any kind.
     * @property filter Filter for the permanent receiving counters
     */
    @SerialName("CountersPlacedEvent")
    @Serializable
    data class CountersPlacedEvent(
        val counterType: CounterType?,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        /**
         * When true, the trigger fires only the first time counters are put on the affected
         * permanent this turn (per CR intervening-if "if it's the first time counters have been
         * put on that creature this turn", e.g. Stalwart Successor). Matched against the engine
         * event's own "first counters this turn" flag, mirroring how Valiant uses
         * `firstTimeEachTurn` on [BecomesTargetEvent]. The window is scoped like the trigger: with
         * a null [counterType] it is any kind; with one it is that kind only ("the first time
         * **+1/+1** counters have been put on that permanent this turn" — Botanical Brawler), so a
         * counter of another kind earlier in the turn doesn't close it.
         */
        val firstTimeEachTurn: Boolean = false,
        /**
         * Which player must have *put* the counters, per CR 122.6/122.6a — distinct from [filter],
         * which constrains the permanent *receiving* them. `null` (default) matches any placer, so
         * "counters put on a creature you control" is expressed purely via the recipient filter.
         * Set to [Player.You] for "Whenever **you** put one or more counters on a creature" where
         * the recipient is unrestricted (Earth Kingdom General) — a placement by an opponent then
         * doesn't fire it. The placer is the controller of the effect that put the counters, or
         * (for a permanent entering with counters) that permanent's controller (CR 122.6a).
         * A placement the engine can't attribute to a placer never matches a non-null selector.
         */
        val placedBy: Player? = null,
        /**
         * Batch ("one or more counters on **one or more** permanents") semantics — CR 603.2c: an
         * ability triggers only once each time its trigger event occurs, and a single effect that
         * puts counters on several permanents at once is one such event.
         *
         * The two multiplicity shapes this flag selects, both of which the printed text writes as
         * "one or more counters" (the counters on a *single* permanent are always one event, so
         * that half needs no flag):
         *  - `false` (default): the *per-permanent* template "Whenever one or more counters are put
         *    on **a** creature you control" (Stalwart Successor, Exemplar of Light) — fires once for
         *    EACH permanent that received counters, so an effect hitting three creatures fires it
         *    three times.
         *  - `true`: the *batch* template "Whenever you put one or more counters on **one or more**
         *    creatures you control" (Invisible Woman, Sue Storm) — fires at most **once** per
         *    placement batch no matter how many permanents received counters or how many counters
         *    each got.
         *
         * Handled by the dedicated batch pass (`TriggerDetector.detectCountersPlacedBatchTriggers`);
         * the per-event path skips it. Every other axis ([counterType], [placedBy],
         * [firstTimeEachTurn], [filter], and the ability's [TriggerBinding]) *narrows* the batch
         * rather than discarding it: a batch that also placed counters on non-matching permanents
         * still fires, once, on its matching ones alone. Separate resolutions are separate batches,
         * so two effects each placing counters this turn fire it twice. The matching recipients are
         * exposed as the trigger's captured collection, as [UntapEvent.batch] does.
         *
         * Note that [firstTimeEachTurn] defaults to `false` here but to `!batch` in the
         * `Triggers.a(...).getsCounters(firstTimeEachTurn = true)` facade: a batch template essentially never carries a
         * printed "for the first time this turn" rider, so the facade stops handing one to it. The
         * combination remains expressible on both — it just has to be asked for.
         *
         * Mirrors [TapEvent.batch] / [UntapEvent.batch] / [DealsDamageEvent.batch], except that
         * those three are ANY-binding only while this one also honors [TriggerBinding.SELF]
         * ("counters put on this permanent") and [TriggerBinding.OTHER] ("on one or more **other**
         * Heroes you control").
         */
        val batch: Boolean = false,
        /**
         * Whether a *player* receiving counters (poison from toxic, a proliferated player, "that
         * player gets a poison counter") also satisfies the recipient — the "on a permanent **or
         * player**" template (All Will Be One). [filter] constrains only the permanent half; a
         * player recipient is matched by this flag alone. `false` (default) keeps every
         * permanent-worded trigger blind to counters on players, whatever its filter.
         */
        val includePlayers: Boolean = false,
        /**
         * The *player* who must receive the counters — the "Whenever **you** get one or more {E}"
         * template (Aether Revolt), authored as `Triggers.you.getsCounters(CounterType.ENERGY)`.
         * When set, only a player recipient matching this selector satisfies the pattern; a
         * permanent recipient never does, so [filter] and [includePlayers] must stay at their
         * defaults. Distinct from [placedBy], which names who *put* the counters: an opponent's
         * effect giving you energy still fires a `recipient = Player.You` trigger.
         */
        val recipient: Player? = null,
        /**
         * The *per-counter* template "Whenever **a** -1/-1 counter is put on a creature"
         * (Flourishing Defenses) — the ability triggers once for **each counter** placed, not once
         * per recipient: a creature entering with two -1/-1 counters triggers it twice. Each
         * firing carries a counter count of 1. Applied after the per-recipient fold
         * (`TriggerDetector.expandPerCounterTriggers`), so a recipient's simultaneous placements
         * are summed first and then fanned out. Not combinable with [batch] or [firstTimeEachTurn].
         */
        val perCounter: Boolean = false,
        /**
         * The *ordinal* template "When the **twelfth** hour counter is put on this artifact"
         * (Midnight Clock): the trigger fires only for the placement that takes the recipient's
         * count of [counterType] from below [nth] to [nth] or more — so a single placement that
         * jumps from eleven to thirteen still fires it, a thirteenth counter doesn't, and a count
         * that is reset and climbs back fires it again. `null` (default) is no ordinal. Requires a
         * named [counterType]; not combinable with [batch], [perCounter] or [firstTimeEachTurn].
         */
        val nth: Int? = null
    ) : EventPattern {
        init {
            require(recipient == null || (filter == GameObjectFilter.Any && !includePlayers)) {
                "CountersPlacedEvent.recipient names a player recipient; filter and includePlayers describe permanents"
            }
            require(!(perCounter && (batch || firstTimeEachTurn))) {
                "CountersPlacedEvent.perCounter fires once per counter; batch and firstTimeEachTurn fire at most once"
            }
            require(nth == null || (nth >= 1 && counterType != null && !batch && !perCounter && !firstTimeEachTurn)) {
                "CountersPlacedEvent.nth needs a named counterType and excludes batch, perCounter and firstTimeEachTurn"
            }
        }

        override val description: String = buildString {
            val typeLabel = counterType?.let { "${it.printed} " } ?: ""
            if (nth != null) {
                append("the ${ordinalWord(nth)} ${typeLabel}counter is put on ")
                append(describeObjectForEvent(filter))
                return@buildString
            }
            // "a -1/-1 counter" for the per-counter template, "one or more -1/-1 counters" otherwise.
            val counters = if (perCounter) "a ${typeLabel}counter" else "one or more ${typeLabel}counters"
            if (recipient != null) {
                append("${recipient.description} get $counters")
                return@buildString
            }
            if (placedBy != null) {
                append("${placedBy.description} put $counters on ")
            } else {
                append(if (perCounter) "$counters is put on " else "$counters are placed on ")
            }
            // Batch wording names the recipients in the plural ("… on one or more Heroes you
            // control"); the per-permanent wording names a single one ("… on a creature you
            // control"). Both keep the controller as a suffix rather than the prefix
            // `filter.description` would put it in ("… on one or more you control Hero creature").
            if (batch) {
                append("one or more ")
                append(describeObjectsForEvent(filter))
            } else {
                append(describeObjectForEvent(filter))
            }
            if (includePlayers) append(" or player")
            if (firstTimeEachTurn) append(" for the first time this turn")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter === filter) this
            else copy(filter = newFilter)
        }
    }

    /**
     * When one or more counters of a specific type are **removed** from a permanent — the mirror of
     * [CountersPlacedEvent].
     *
     * Set [lastRemoved] for the "when the **last** counter is removed" templating that the
     * counter-countdown mechanics share (CR 310.12b's Siege defeat trigger, and the vanishing /
     * suspend family's "when the last time counter is removed from this permanent"). It's a
     * property of the removal, not a separate event: the trigger fires only when the removal left
     * the permanent with none of that counter type on it, so removing 2 of 5 defense counters is
     * silent while the removal that takes the count to 0 fires exactly once. A removal of 0
     * counters never fires it.
     *
     * Examples:
     * - "When the last defense counter is removed from this permanent"
     *   → CountersRemovedEvent(counterType = CounterType.DEFENSE, lastRemoved = true) with
     *     [TriggerBinding.SELF]
     * - "Whenever one or more +1/+1 counters are removed from a creature you control"
     *   → CountersRemovedEvent(counterType = CounterType.PLUS_ONE_PLUS_ONE, filter =
     *     GameObjectFilter.Creature.youControl())
     *
     * @property counterType The counter type to match, or `null` for counters of any kind.
     * @property filter Filter for the permanent the counters were removed from.
     * @property lastRemoved When true, fires only for the removal that takes the permanent's count
     *   of [counterType] to zero.
     */
    @SerialName("CountersRemovedEvent")
    @Serializable
    data class CountersRemovedEvent(
        val counterType: CounterType?,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val lastRemoved: Boolean = false,
        /**
         * When true, match only removals a `PreventDamageByRemovingCounter` replacement performed —
         * the "**this way**" of Magma Pummeler's "When one or more counters are removed from this
         * creature this way, it deals that much damage to any target". Without it the trigger would
         * also fire for a counter paid as a cost or removed by an opponent.
         */
        val byDamagePrevention: Boolean = false,
        /**
         * Which player must have *removed* the counters — the mirror of
         * [CountersPlacedEvent.placedBy]. `null` (default) matches any remover. [Player.You] is
         * "When **you** remove the last intervention counter" (Divine Intervention): the remover is
         * the controller of the effect that removed them, or the player who paid the cost, so a
         * removal by an opponent's effect doesn't fire it. A removal the engine can't attribute to a
         * player (a state-based action, damage to a battle) never matches a non-null selector.
         */
        val removedBy: Player? = null,
        /**
         * The *per-counter* template "Whenever **a** +1/+1 counter is removed from Protean Hydra" —
         * the mirror of [CountersPlacedEvent.perCounter]: the ability triggers once for **each
         * counter** removed, so damage that strips three counters at once triggers it three times.
         * Each firing carries a counter count of 1 (`TriggerDetector.expandPerCounterTriggers`).
         * Not combinable with [lastRemoved], which fires at most once per removal.
         */
        val perCounter: Boolean = false,
    ) : EventPattern {
        init {
            require(!(perCounter && lastRemoved)) {
                "CountersRemovedEvent.perCounter fires once per counter; lastRemoved fires at most once"
            }
        }

        override val description: String = buildString {
            val typeLabel = counterType?.let { "${it.printed} " } ?: ""
            val from = describeObjectForEvent(filter)
            // "you remove", "those players remove", but "an opponent removes".
            val remover = removedBy?.let {
                val plural = it.description == "you" || it.description.startsWith("those ")
                "${it.description} remove${if (plural) "" else "s"}"
            }
            when {
                remover != null && perCounter -> append("$remover a ${typeLabel}counter from $from")
                perCounter -> append("a ${typeLabel}counter is removed from $from")
                remover != null && lastRemoved -> append("$remover the last ${typeLabel}counter from $from")
                remover != null -> append("$remover one or more ${typeLabel}counters from $from")
                lastRemoved -> append("the last ${typeLabel}counter is removed from $from")
                else -> append("one or more ${typeLabel}counters are removed from $from")
            }
            if (byDamagePrevention) append(" this way")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter === filter) this
            else copy(filter = newFilter)
        }
    }

    // ---- Draw/Reveal Triggers ----

    /**
     * When a spell or ability is put onto the stack.
     * Used for cards like Grip of Chaos: "Whenever a spell or ability is put onto the stack,
     * if it has a single target, reselect its target at random."
     *
     * Matches engine events: SpellCastEvent, AbilityActivatedEvent, AbilityTriggeredEvent.
     */
    @SerialName("SpellOrAbilityOnStackEvent")
    @Serializable
    data object SpellOrAbilityOnStackEvent : EventPattern {
        override val description: String = "a spell or ability is put onto the stack"
    }

    /**
     * When a player activates an activated ability.
     *
     * By default this matches "activates an ability that isn't a mana ability": mana abilities
     * resolve without using the stack (CR 605.3), so the engine emits its `AbilityActivatedEvent`
     * for non-mana activated abilities — including planeswalker loyalty abilities (CR 606), which
     * are activated abilities. [player] scopes whose activations count ([Player.EachOpponent] for
     * "an opponent activates …", [Player.You] for your own, etc.).
     *
     * Used by Flamescroll Celebrant: "Whenever an opponent activates an ability that isn't a mana
     * ability, this creature deals 1 damage to that player."
     *
     * [targetMatch] optionally narrows the trigger to abilities that target a particular kind of
     * object or player. When non-null, the activated ability must have at least one chosen target
     * satisfying it — a non-targeting ability never fires. Ertha Jo, Frontier Mentor uses
     * [com.wingedsheep.sdk.scripting.events.Recipient.CreatureOrPlayer] for
     * "Whenever you activate an ability that targets a creature or player".
     *
     * [sourceFilter] optionally restricts which permanent the activated ability must belong to
     * (e.g. [GameObjectFilter.Artifact], or `Artifact.opponentControls()`). Null = any source.
     *
     * [tapInCost] narrows by whether the activation cost includes the {T} symbol. It is orthogonal
     * to the mana-ability gate: the Antiquities "without {T} in its activation cost" wording (Haunting
     * Wind, Powerleech, Artifact Possession) counts mana abilities without {T} too, so those cards
     * pair [TapSymbolInCost.WITHOUT] with [includeManaAbilities]; Imprison's "with {T} in its
     * activation cost that isn't a mana ability" is [TapSymbolInCost.WITH] under the default gate.
     * The engine emits an `AbilityActivatedEvent` for every activated ability, mana or not, with
     * `costsTap` set from its cost. Null (the default) imposes nothing.
     *
     * [onceOnlyKind] narrows to one "activate only once" keyword's abilities — exhaust (CR 702.177),
     * power-up (CR 702.193) or boast (CR 702.142), read off `ActivatedAbility.onceOnlyKind`. On its
     * own it is the plain wording — "Whenever you activate an exhaust ability" (Adrenaline Jockey,
     * Rangers' Refueler), "Whenever you activate a boast ability" (Frenzied Raider) — which counts
     * such a *mana* ability too (an exhaust mana ability exists). [excludeManaAbilities] adds back
     * the "isn't a mana ability" clause for Pit Automaton, whose Oracle text was updated to
     * "an exhaust ability that isn't a mana ability" so its copy payoff can't grab a mana ability.
     *
     * [includeManaAbilities] drops the default "isn't a mana ability" gate entirely: the trigger
     * fires for *every* activated ability, mana or not. This is the unqualified Oracle wording —
     * Elrond, Moon-Reader's "whenever you activate an ability of a creature", whose ruling states
     * that a creature's "{T}: Add {G}" does cause it to trigger. Note this is the opposite axis to
     * [excludeManaAbilities], which subtracts mana abilities from the *exhaust* semantic; this one
     * adds them to the default semantic. A trigger that sets it must not itself be able to produce
     * mana, or CR 605.1b would make it a mana ability.
     *
     * [requireLoyalty] narrows to loyalty abilities (CR 606) — "whenever you activate a loyalty
     * ability" (Way of the Paradox), "whenever an opponent activates a loyalty ability" (Gideon the
     * Oathless). Loyalty abilities are never mana abilities, so the default gate is unaffected.
     *
     * [minLoyaltyRemoved] further narrows a [requireLoyalty] trigger to activations whose cost
     * removed at least that many loyalty counters — a [−N] cost with N ≥ the threshold, or a [−X]
     * cost with X chosen at least that high (Way of the Mind Sculptor: "if you removed two or more
     * loyalty counters to activate it"). A [+N] or [0] cost removes none. The number is a fact of
     * the activation, fixed once the cost is paid, so checking it as the trigger is matched is the
     * same as checking it again on resolution. 0 (the default) imposes nothing.
     *
     * [keywords] narrows to activations of the named keyword abilities — the activated ability's own
     * `ActivatedAbility.keyword` marker must be one of them. "Whenever you activate a ninjutsu ability"
     * (Satoru Umezawa) is `keywords = setOf(Keyword.NINJUTSU)`; it counts a ninjutsu ability activated
     * from hand or (commander ninjutsu) the command zone, printed or granted, and nothing else.
     * "Whenever you activate an eternalize or embalm ability" (Vizier of the Anointed) names two.
     * Empty (the default) imposes nothing.
     */
    @SerialName("AbilityActivatedEvent")
    @Serializable
    data class AbilityActivatedEvent(
        val player: Player = Player.You,
        val targetMatch: com.wingedsheep.sdk.scripting.events.Recipient? = null,
        val sourceFilter: GameObjectFilter? = null,
        val tapInCost: TapSymbolInCost? = null,
        val onceOnlyKind: OnceOnlyAbilityKind? = null,
        val excludeManaAbilities: Boolean = false,
        val includeManaAbilities: Boolean = false,
        val requireLoyalty: Boolean = false,
        val minLoyaltyRemoved: Int = 0,
        val keywords: Set<com.wingedsheep.sdk.core.Keyword> = emptySet(),
        /** Mana from a permanent of this subtype was spent on this activation ("with mana from a Treasure"). */
        val paidWithManaFrom: com.wingedsheep.sdk.core.Subtype? = null,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val requireXInCost: Boolean = false,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val requireSacrificeInCost: Boolean = false,
        /** The actual mana spent on this activation after cost adjustments. */
        val minimumManaSpent: Int = 0,
    ) : EventPattern {
        override val description: String = activationDescription() + manaSpentDescription()

        private fun manaSpentDescription(): String = buildString {
            if (paidWithManaFrom != null) append(" with mana from a ${paidWithManaFrom.value}")
            if (minimumManaSpent > 0) append(", if at least $minimumManaSpent mana was spent to activate it")
        }

        private fun activationDescription(): String = buildString {
            if (keywords.isNotEmpty()) {
                val names = keywords.map { it.displayName.lowercase() }
                append(player.description)
                append(" activates ")
                append(if (names.first().first() in "aeiou") "an " else "a ")
                append(names.joinToString(" or "))
                append(" ability")
                return@buildString
            }
            if (requireLoyalty) {
                append(player.description)
                append(" activates a loyalty ability")
                if (minLoyaltyRemoved > 0) {
                    append(", if ")
                    append(player.description)
                    append(" removed ")
                    append(if (minLoyaltyRemoved == 1) "one or more loyalty counters" else "$minLoyaltyRemoved or more loyalty counters")
                    append(" to activate it")
                }
                return@buildString
            }
            // The clause that narrows *which* abilities count, appended after "...ability".
            // Empty for the unqualified [includeManaAbilities] wording, where the source filter
            // alone does the narrowing ("you activate a creature's ability" — Elrond).
            val qualifier = when {
                targetMatch != null -> "targets a " + targetMatch.description
                onceOnlyKind != null && excludeManaAbilities ->
                    "is ${onceOnlyKind.article} ${onceOnlyKind.displayName} ability that isn't a mana ability"
                onceOnlyKind != null -> "is ${onceOnlyKind.article} ${onceOnlyKind.displayName} ability"
                requireSacrificeInCost -> "isn't a mana ability and was activated by sacrificing one or more permanents"
                requireXInCost -> "has {X} in its activation cost"
                tapInCost == TapSymbolInCost.WITHOUT && includeManaAbilities ->
                    "doesn't have {T} in its activation cost"
                tapInCost == TapSymbolInCost.WITHOUT -> "doesn't have {T} in its activation cost and isn't a mana ability"
                tapInCost == TapSymbolInCost.WITH && includeManaAbilities -> "has {T} in its activation cost"
                tapInCost == TapSymbolInCost.WITH -> "has {T} in its activation cost and isn't a mana ability"
                includeManaAbilities -> ""
                else -> "isn't a mana ability"
            }
            append(player.description)
            append(" activates ")
            if (sourceFilter != null) {
                append("a ")
                append(sourceFilter.description)
                append("'s ability")
            } else {
                append("an ability")
            }
            if (qualifier.isNotEmpty()) {
                append(" that ")
                append(qualifier)
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = sourceFilter?.applyTextReplacement(replacer)
            val newTargetMatch = targetMatch?.applyTextReplacement(replacer)
            return if (newFilter !== sourceFilter || newTargetMatch !== targetMatch)
                copy(sourceFilter = newFilter, targetMatch = newTargetMatch) else this
        }
    }

    /**
     * When a triggered ability is put onto the stack (CR 603.3), scoped by whose ability it is and
     * — optionally — by what caused it to trigger.
     *
     * [player] scopes whose triggered ability counts (its controller): [Player.You] for your own,
     * [Player.EachOpponent] for an opponent's, etc.
     *
     * [cause] narrows by what made the ability trigger (CR 603.3b's "abilities that trigger on
     * another ability triggering"). Only stamped causes are re-detected when the engine places a
     * wave of triggers, so a null cause sees just the abilities put on the stack after a decision —
     * no card uses that form; give a cause. The engine stamps the cause on
     * the emitted `AbilityTriggeredEvent` when it puts the ability on the stack:
     *  - [AbilityTriggerCause.ATTACK] — Firebender Ascension's "a creature you control attacking
     *    causes a triggered ability of that creature to trigger": a per-attacker "whenever this
     *    creature attacks" ability (a SELF-bound [AttackEvent]) of the declared attacker. A
     *    non-attack trigger (an ETB, a dies, a "deals combat damage") never matches.
     *  - [AbilityTriggerCause.PERMANENT_ENTERING] — Strict Proctor's "a permanent entering causes a
     *    triggered ability to trigger": an enters-the-battlefield shaped trigger (a [ZoneChangeEvent]
     *    to the battlefield, or a [PermanentsEnteredEvent] batch) — the entering permanent's own,
     *    another permanent's "whenever a [...] enters", or a graveyard card's landfall.
     *  - [AbilityTriggerCause.FINAL_SAGA_CHAPTER] — Historian's Boon's "the final chapter ability of
     *    a Saga you control triggers" (CR 714.2e): the Saga's final chapter ability, whether lore
     *    counters arrived one at a time or several at once (read ahead, proliferate).
     * The triggering ability is exposed as the triggering entity, so a copy or counter effect
     * reaches it via [com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity].
     *
     * [sourceFilter] optionally restricts which permanent the triggered ability must belong to.
     * Null = any source (the [player] scope alone applies).
     */
    @SerialName("AbilityTriggeredEvent")
    @Serializable
    data class AbilityTriggeredEvent(
        val player: Player = Player.You,
        val cause: AbilityTriggerCause? = null,
        val sourceFilter: GameObjectFilter? = null,
        /** With [AbilityTriggerCause.PERMANENT_ENTERING], only an ability of the permanent that entered (Aboleth Spawn). */
        val ofEntering: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            if (cause == AbilityTriggerCause.ATTACK) {
                append("a creature ")
                append(player.description)
                append(" control attacking causes a triggered ability of that creature to trigger")
            } else if (cause == AbilityTriggerCause.PERMANENT_ENTERING) {
                append("a permanent entering causes a triggered ability ")
                if (player != Player.Each) {
                    append(player.description)
                    append(" control ")
                }
                append("to trigger")
            } else if (cause == AbilityTriggerCause.FINAL_SAGA_CHAPTER) {
                append("the final chapter ability of a Saga ")
                append(player.description)
                append(" control triggers")
            } else {
                append(player.description)
                append(" put a triggered ability ")
                if (sourceFilter != null) {
                    append("of a ")
                    append(sourceFilter.description)
                    append(" ")
                }
                append("onto the stack")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = sourceFilter?.applyTextReplacement(replacer)
            return if (newFilter !== sourceFilter) copy(sourceFilter = newFilter) else this
        }
    }

    /**
     * When a card is revealed from the first draw of a turn.
     * Triggered by the RevealFirstDrawEachTurn static ability.
     *
     * [cardFilter] restricts what type of card triggers this:
     * - null = any card revealed triggers this
     * - GameObjectFilter.Creature = only creature cards trigger this
     *
     * Used for Primitive Etchings: "Whenever you reveal a creature card this way, draw a card."
     */
    @SerialName("CardRevealedFromDrawEvent")
    @Serializable
    data class CardRevealedFromDrawEvent(
        val cardFilter: GameObjectFilter? = null,
        val player: Player = Player.You
    ) : EventPattern {
        override val description: String = buildString {
            append(if (player == Player.You) "you reveal " else "the chosen opponent reveals ")
            if (cardFilter != null) {
                append(describeObjectForEvent(cardFilter))
            } else {
                append("a card")
            }
            append(" this way")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val f = cardFilter ?: return this
            val newFilter = f.applyTextReplacement(replacer)
            return if (newFilter !== f) copy(cardFilter = newFilter) else this
        }
    }

    /** Whenever this creature crews a Vehicle. */
    @SerialName("CrewsEvent")
    @Serializable
    data object CrewsEvent : EventPattern {
        override val description: String = "this creature crews a Vehicle"
    }

    /** Whenever this creature saddles a Mount. */
    @SerialName("SaddlesEvent")
    @Serializable
    data object SaddlesEvent : EventPattern {
        override val description: String = "this creature saddles a Mount"
    }

    // =========================================================================
    // Batched Zone Change Events (Triggers)
    // =========================================================================

    /**
     * Whenever one or more cards matching [filter] are put into your graveyard from your library.
     *
     * This is a **batching trigger** — it fires at most once per event batch, regardless of
     * how many matching cards were moved. Used by Sidisi, Brood Tyrant and similar cards.
     *
     * Detection is handled specially by TriggerDetector: after processing individual events,
     * it groups all library-to-graveyard ZoneChangeEvents, checks if any match the filter,
     * and fires the trigger once per qualifying controller.
     *
     * Examples:
     * - "Whenever one or more creature cards are put into your graveyard from your library"
     *   → CardsPutIntoGraveyardFromLibraryEvent(filter = GameObjectFilter.Creature)
     */
    @SerialName("CardsPutIntoGraveyardFromLibraryEvent")
    @Serializable
    data class CardsPutIntoGraveyardFromLibraryEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any
    ) : EventPattern {
        override val description: String = buildString {
            append("one or more ")
            if (filter != GameObjectFilter.Any) {
                append(filter.cardPredicates.joinToString(" ") { it.description })
                append(" ")
            }
            append("cards are put into your graveyard from your library")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Whenever one or more cards matching [filter] are put into a graveyard from anywhere —
     * yours by default; [player] picks whose.
     *
     * This is a **batching trigger** — it fires at most once per event batch, regardless of
     * how many matching cards entered the graveyard, and regardless of which zone they came
     * from. Used by Moonshadow and similar cards.
     *
     * Detection is handled specially by TriggerDetector: after processing individual events,
     * it groups all to-graveyard ZoneChangeEvents by owner, checks if any match the filter,
     * and fires the trigger once per qualifying controller.
     *
     * Examples:
     * - "Whenever one or more permanent cards are put into your graveyard from anywhere"
     *   → CardsPutIntoGraveyardEvent(filter = GameObjectFilter.Permanent)
     * - "Whenever one or more land cards are put into your graveyard from anywhere for the first
     *   time each turn" → CardsPutIntoGraveyardEvent(filter = Land, firstTimeEachTurn = true)
     *   (Crawling Sensation)
     *
     * [firstTimeEachTurn] fires only for the batch that carries the turn's *first* matching card
     * into your graveyard. It is turn history, not a cap on this trigger: a land that hit your
     * graveyard earlier in the turn — even before the source was on the battlefield — closes the
     * window, which is what separates it from `oncePerTurn`.
     *
     * [player] is whose graveyard: [Player.You] ("your graveyard", the default) or [Player.Any]
     * ("graveyards" — Dennick, Pious Apparition's "one or more creature cards are put into
     * graveyards from anywhere", one trigger per batch however many graveyards it touched).
     */
    @SerialName("CardsPutIntoGraveyardEvent")
    @Serializable
    data class CardsPutIntoGraveyardEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val firstTimeEachTurn: Boolean = false,
        val player: Player = Player.You
    ) : EventPattern {
        init {
            require(player == Player.You || player == Player.Any) {
                "CardsPutIntoGraveyardEvent: player must be You or Any, was $player"
            }
            require(!firstTimeEachTurn || player == Player.You) {
                "CardsPutIntoGraveyardEvent: firstTimeEachTurn is only modelled for your graveyard"
            }
        }

        override val description: String = buildString {
            append("one or more ")
            if (filter != GameObjectFilter.Any) {
                append(filter.cardPredicates.joinToString(" ") { it.description })
                append(" ")
            }
            append(
                if (player == Player.Any) "cards are put into graveyards from anywhere"
                else "cards are put into your graveyard from anywhere"
            )
            if (firstTimeEachTurn) append(" for the first time each turn")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Whenever one or more cards matching [filter] leave your graveyard.
     *
     * This is a **batching trigger** — it fires at most once per event batch, regardless of
     * how many matching cards left the graveyard. "Leave your graveyard" covers any move out
     * of the graveyard: cast/played from it, exiled (e.g. Renew, Delve, Escape), reanimated to
     * the battlefield, returned to hand or library, etc.
     *
     * Detection is handled specially by TriggerDetector: after processing individual events,
     * it groups all from-graveyard zone changes by the owner of that graveyard and fires the
     * trigger at most once per qualifying controller.
     *
     * The common "during your turn" timing restriction is expressed on the card via
     * `triggerRestriction = Conditions.IsYourTurn` rather than baked into the event, and the
     * "this ability triggers only once each turn" restriction via `oncePerTurn = true`.
     *
     * Examples:
     * - "Whenever one or more cards leave your graveyard during your turn, …"
     *   → CardsLeftYourGraveyardEvent() + triggerRestriction = Conditions.IsYourTurn
     *   (Attuned Hunter, Kishla Skimmer, Kheru Goldkeeper)
     */
    @SerialName("CardsLeftYourGraveyardEvent")
    @Serializable
    data class CardsLeftYourGraveyardEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any
    ) : EventPattern {
        override val description: String = buildString {
            append("one or more ")
            if (filter != GameObjectFilter.Any) {
                append(filter.cardPredicates.joinToString(" ") { it.description })
                append(" ")
            }
            append("cards leave your graveyard")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    // =========================================================================
    // Exile Batching Triggers
    // =========================================================================

    /**
     * Whenever one or more cards matching [filter] are put into exile from any of [fromZones].
     *
     * This is a **batching trigger** (CR 603.2c) — it fires at most once per event batch,
     * regardless of how many cards were exiled or which of the watched zones each came from.
     * Unlike [CardsPutIntoGraveyardEvent] / [CardsLeftYourGraveyardEvent] it is **not** scoped
     * to a single player's zone: "from graveyards and/or the battlefield" means *any* graveyard and
     * *any* player's permanents, so every controller with this trigger sees the same batch.
     *
     * By default only cards fire it — tokens are not cards (CR 111.6), so a token exiled from the
     * battlefield never satisfies it even though it briefly occupies the exile zone before CR 111.7
     * sweeps it. [includeTokens] flips that for the wordings whose battlefield noun is *permanents*
     * rather than *cards*; see its own doc.
     *
     * [filter]'s **controller predicate is honored**, so the batch can be narrowed to one player's
     * objects: `GameObjectFilter.Creature.youControl()` reads as "creatures you control and/or
     * creature cards in your graveyard", because ownership is what "your graveyard" means and
     * control is what "you control" means. The detector tests the *last known* controller for a
     * battlefield exit (the permanent is already in exile by then, CR 603.10) and the owner for a
     * card leaving any other zone — a graveyard/hand/library card has no controller.
     *
     * The matching exiled objects are handed to the resolving ability as its captured collection
     * ([com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_CAPTURED_COLLECTION]), so a
     * payoff can say "from among **them**". Note CR 111.7 has already swept any token out of that
     * collection by the time the ability resolves, and a card that has since left exile is likewise
     * no longer choosable (Kaya, Spirits' Justice's ruling) — filter the collection with
     * `GameObjectFilter.Any.currentlyIn(Zone.EXILE)` when the payoff must still find the card in exile.
     *
     * The common "during your turn" timing restriction is expressed on the card via
     * `triggerRestriction = Conditions.IsYourTurn` rather than baked into the event.
     *
     * Examples:
     * - "Whenever one or more cards are put into exile from graveyards and/or the battlefield
     *   during your turn, …" → `CardsPutIntoExileEvent()` + `triggerRestriction = Conditions.IsYourTurn`
     *   (Ketramose, the New Dawn)
     * - "Whenever one or more creatures you control and/or creature cards in your graveyard are put
     *   into exile, …" → `CardsPutIntoExileEvent(filter = GameObjectFilter.Creature.youControl(),
     *   includeTokens = true)` (Kaya, Spirits' Justice)
     *
     * @param includeTokens When true, a **token** put into exile satisfies the trigger too. The axis
     *   is the printed noun, not a convenience: "one or more **cards** are put into exile" excludes
     *   tokens outright (CR 111.6), while "one or more **creatures you control** … are put into
     *   exile" counts a token creature like any other creature. CR 111.7's "applicable triggered
     *   abilities will trigger before the token ceases to exist" is what makes the token-inclusive
     *   reading detectable at all.
     */
    @SerialName("CardsPutIntoExileEvent")
    @Serializable
    data class CardsPutIntoExileEvent(
        val fromZones: Set<Zone> = setOf(Zone.GRAVEYARD, Zone.BATTLEFIELD),
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val includeTokens: Boolean = false,
        /** In these zones only departures from the observing player's own zone qualify. */
        val fromYourZones: Set<Zone> = emptySet(),
        /** For these origins only an exile by the observing player's spell or ability qualifies. */
        val exiledByYourEffectFrom: Set<Zone> = emptySet(),
    ) : EventPattern {
        override val description: String = buildString {
            append("one or more ")
            if (filter != GameObjectFilter.Any) {
                append(filter.cardPredicates.joinToString(" ") { it.description })
                append(" ")
            }
            append(if (includeTokens) "permanents" else "cards")
            val controllerClause = filter.controllerPredicate?.description.orEmpty()
            if (controllerClause.isNotEmpty()) {
                append(" ")
                append(controllerClause)
            }
            append(" are put into exile from ")
            append(
                fromZones.sortedBy { it.ordinal }.joinToString(" and/or ") { zone ->
                    when (zone) {
                        Zone.GRAVEYARD -> "graveyards"
                        Zone.BATTLEFIELD -> "the battlefield"
                        Zone.HAND -> "hands"
                        Zone.LIBRARY -> "libraries"
                        Zone.STACK -> "the stack"
                        else -> zone.displayName
                    }
                }
            )
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    // =========================================================================
    // Sacrifice Triggers
    // =========================================================================

    /**
     * Whenever you sacrifice one or more permanents matching a filter.
     *
     * Two multiplicity shapes, selected by [perPermanent] — the templating axis matters (CR 603.2c:
     * "an ability… can trigger repeatedly if one event contains multiple occurrences"):
     *  - [perPermanent] = false (default): the *batch* template "Whenever you sacrifice **one or
     *    more** permanents" — fires at most once per event batch regardless of how many permanents
     *    were sacrificed (Scavenger's Talent, Zodiark).
     *  - [perPermanent] = true: the *per-permanent* template "Whenever you sacrifice **a/another**
     *    permanent" — fires once for EACH matching permanent sacrificed, even when several are
     *    sacrificed simultaneously (Mazirek, Savra, Zhao). Combine with [TriggerBinding.OTHER] for
     *    "another" (excludes the source) or [TriggerBinding.ANY] for "a" (includes the source).
     *
     * [sacrificedBy] scopes *whose* sacrifices are watched, independently of who controls the
     * source. Only three values are meaningful, and the detector reads exactly these:
     *  - [Player.You] (default): the controller's own sacrifices ("Whenever *you* sacrifice…").
     *  - [Player.Each]: every player's ("Whenever *a player* sacrifices…", Zodiark, Umbral God).
     *  - [Player.EachOpponent]: only the controller's opponents' ("Whenever *an opponent*
     *    sacrifices…", Vengeful Tracker).
     *
     * For the two multi-player scopes the trigger fires once per watched player (batch) or once per
     * that player's matching permanent (per-permanent). The sacrificing player is bound as the
     * trigger's [Player.TriggeringPlayer], so payoffs can hit "them" specifically.
     *
     * Examples:
     *   → PermanentsSacrificedEvent(filter = GameObjectFilter.Food)
     *     "Whenever you sacrifice one or more Foods"
     *   → PermanentsSacrificedEvent(perPermanent = true)  // with OTHER binding
     *     "Whenever you sacrifice another permanent"
     *   → PermanentsSacrificedEvent(filter = GameObjectFilter.Creature, sacrificedBy = Player.Each)
     *     "Whenever a player sacrifices one or more creatures"
     *   → PermanentsSacrificedEvent(filter = GameObjectFilter.Artifact, perPermanent = true,
     *                               sacrificedBy = Player.EachOpponent)
     *     "Whenever an opponent sacrifices an artifact"
     */
    @SerialName("PermanentsSacrificedEvent")
    @Serializable
    data class PermanentsSacrificedEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val sacrificedBy: Player = Player.You,
        val perPermanent: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            val who = when (sacrificedBy) {
                Player.Each -> "a player sacrifices "
                Player.EachOpponent -> "an opponent sacrifices "
                else -> "you sacrifice "
            }
            append(who)
            // "another" is relative to the source permanent, so it only reads right when the
            // sacrificing player is the source's own controller; other scopes take a plain article.
            val article = if (sacrificedBy == Player.You) "another " else "a "
            append(if (perPermanent) article else "one or more ")
            if (filter != GameObjectFilter.Any) {
                append(filter.cardPredicates.joinToString(" ") { it.description })
                if (!perPermanent) append("s")
            } else {
                append(if (perPermanent) "permanent" else "permanents")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Whenever a creature exploits a creature (CR 702.110b) — a creature "exploits a creature"
     * when the controller of its exploit ability sacrifices a creature as that ability resolves.
     * Fires once per exploit (one reflexive resolution ⇒ at most one sacrifice ⇒ one event);
     * declining the optional sacrifice produces no event.
     *
     * The *exploiter* identity is selected by the ability's [TriggerBinding] against the event's
     * exploiter, exactly like other per-object triggers:
     *  - [TriggerBinding.SELF] — "when **this** creature exploits a creature" (Stitched Assistant,
     *    Fell Stinger). Note these cards bake their self-payoff into the exploit reflexive itself so
     *    it survives self-sacrifice; the SELF-bound pattern exists for the general case.
     *  - [TriggerBinding.ANY] — "whenever **a creature you control** exploits a creature" (Skull
     *    Skaab); includes the source's own exploit.
     *  - [TriggerBinding.OTHER] — "whenever **another** creature you control exploits a creature".
     *
     * [player] scopes the exploiter's *controller* (default [Player.You] = "a creature you control
     * exploits …"). [requireNontokenExploited] gates on the sacrificed creature being a **nontoken**
     * (Skull Skaab's "exploits a nontoken creature"). This is a boolean rather than a full
     * [GameObjectFilter] because the exploited creature is gone by the time the event is observed —
     * only its last-known token-ness is available (mirrors [RingTemptedEvent.requireBearerChosen]).
     */
    @SerialName("ExploitedEvent")
    @Serializable
    data class ExploitedEvent(
        val player: Player = Player.You,
        val requireNontokenExploited: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            val who = if (player == Player.You) "a creature you control" else "a creature"
            append(who)
            append(" exploits ")
            append(if (requireNontokenExploited) "a nontoken creature" else "a creature")
        }
    }

    @Serializable
    @SerialName("RandomChoice")
    data class RandomChoiceEvent(val player: Player) : EventPattern {
        override val description: String = "${player.description} discards, selects targets, or chooses modes at random"
    }

    /**
     * An actual coin toss, ignoring extra results discarded by replacement effects. A flip that only
     * cares about heads or tails is neither won nor lost (CR 705.2), so it matches only a null [won].
     */
    @SerialName("CoinFlippedEvent")
    @Serializable
    data class CoinFlippedEvent(val player: Player, val won: Boolean? = null) : EventPattern {
        override val description: String = player.description + when (won) {
            null -> " flip a coin"
            true -> " win a coin flip"
            false -> " lose a coin flip"
        }
    }

    /** A numerical die roll — each individual die, or (`batch`) each roll instruction for one roller;
     * scopes on its roller and, per die, its final result.
     * Unlike TrainedEvent (a creature action) and ScriedEvent (a library action), this
     * observes a player's random numerical outcome, with an optional result interval.
     */
    @SerialName("DieRolledEvent")
    @Serializable
    data class DieRolledEvent(
        val player: Player = Player.Any,
        val minimumResult: Int? = null,
        val maximumResult: Int? = null,
        /**
         * "Whenever you roll one or more dice" (Feywild Trickster, Brazen Dwarf): fire **once per
         * roll instruction** rather than once per die. The whole instruction's results are bound
         * to the trigger (`DynamicAmounts.triggerHighestDieResult()` reads "if any of those results
         * was N or higher" — Farideh, Devil's Chosen). A batch trigger takes no result interval.
         */
        val batch: Boolean = false,
        /**
         * "Whenever you roll a natural 20" (Critical Hit): match the face the die displays (CR 706.2),
         * before any modifier, rather than its result. Composes with the result interval.
         */
        val naturalResult: Int? = null,
        val highestNatural: Boolean = false,
        val ordinalThisTurn: Int? = null,
        val visitRoll: Boolean = false,
    ) : EventPattern {
        init {
            require(player in setOf(Player.You, Player.EachOpponent, Player.Each, Player.Any)) {
                "Die-roll triggers require you, an opponent, or any player"
            }
            require(ordinalThisTurn == null || (!batch && ordinalThisTurn > 0))
            require(naturalResult == null || naturalResult >= 1) { "A die's natural result is at least 1" }
            require(minimumResult == null || maximumResult == null || minimumResult <= maximumResult) {
                "A die-result interval must not be inverted"
            }
            require(!batch || (minimumResult == null && maximumResult == null && naturalResult == null && !highestNatural)) {
                "A one-or-more-dice trigger fires on the whole roll, not on a result interval or natural result"
            }
        }
        override val description: String = when {
            visitRoll -> "${player.description} rolls to visit Attractions"
            ordinalThisTurn != null -> "${player.description} rolls die number $ordinalThisTurn this turn"
            batch -> "${player.description} rolls one or more dice"
            highestNatural -> "${player.description} rolls the highest natural result"
            naturalResult != null -> "${player.description} rolls a natural $naturalResult"
            else -> "${player.description} rolls a die"
        }
    }

    /**
     * When a creature trains (CR 702.149c) — "'When this creature trains' means 'When a resolving
     * training ability puts one or more +1/+1 counters on this creature.'" The training payoff of
     * Savior of Ollenbock ("Whenever this creature trains, exile up to one other target creature …").
     *
     * Emitted by the training ability's own resolution (the tail of the `training()` composite,
     * `com.wingedsheep.sdk.dsl.training`), **only when the +1/+1 counter actually lands** — a
     * Solemnity-type "can't have counters put on it" prohibition means the ability trains nothing
     * and no event fires, faithful to "puts one or more +1/+1 counters." Distinct from the raw
     * [CountersPlacedEvent]: that fires for a +1/+1 counter from *any* source; this fires only for
     * the counter a *resolving training ability* placed (the Option A distinction — see
     * `EmitKeywordCounterEventEffect`).
     *
     * A parameterless [EventPattern] whose subject is selected by the ability's [TriggerBinding]
     * against the trained creature, exactly like [CountersPlacedEvent] / [ExploitedEvent]:
     *  - [com.wingedsheep.sdk.scripting.TriggerBinding.SELF] — "when **this** creature trains"
     *    (Savior of Ollenbock). The trained creature is the ability's own source.
     *  - [com.wingedsheep.sdk.scripting.TriggerBinding.OTHER] — "when **another** creature you
     *    control trains" (none printed yet; supported for the next card).
     *  - [com.wingedsheep.sdk.scripting.TriggerBinding.ANY] — no subject restriction.
     *
     * CR 702.149c defines only the SELF form, so this carries no player field; a controller-scoped
     * "a creature you control trains" variant would add one when a card needs it (mirroring the
     * deliberately-narrow [BecomesBlockedEvent]).
     */
    @SerialName("TrainedEvent")
    @Serializable
    data object TrainedEvent : EventPattern {
        override val description: String = "this creature trains"
    }

    /**
     * When a creature evolves (CR 702.100b) — "A creature 'evolves' when one or more +1/+1 counters
     * are put on it as a result of its evolve ability resolving." Watchful Radstag's "Whenever this
     * creature evolves, create a token that's a copy of it."
     *
     * The evolve twin of [TrainedEvent]: emitted by the evolve ability's own resolution (the tail of
     * `evolveTriggeredAbility()`), only when the +1/+1 counter actually lands, so +1/+1 counters from
     * any other source don't fire it. The subject is selected by the ability's [TriggerBinding]
     * (SELF for "this creature evolves", OTHER / ANY otherwise).
     */
    @SerialName("EvolvedEvent")
    @Serializable
    data object EvolvedEvent : EventPattern {
        override val description: String = "this creature evolves"
    }

    /**
     * This creature enlists another creature. Unlike [ExertedEvent], this records
     * another creature's payment; [TapEvent] alone cannot identify which ability it paid.
     * The enlisted creature is available as TriggeringEntity. The keyword's linked boost is
     * generated separately, once for each paid instance (CR 702.154c–d).
     */
    @SerialName("EnlistedEvent")
    @Serializable
    data object EnlistedEvent : EventPattern {
        override val description: String = "this creature enlists a creature"
    }

    /**
     * A permanent is exerted (CR 701.43a) — "whenever you exert a creature" (Vizier of the True,
     * Resolute Survivors) and, with [asItAttacks], the "When you do" after "you may exert this
     * creature as it attacks" (CR 701.43d), linked to [com.wingedsheep.sdk.scripting.ExertAsItAttacks]
     * (CR 607.2h).
     *
     * The exerted permanent is selected by the ability's [TriggerBinding] (SELF for "this creature",
     * ANY for "a creature") and must match [filter]; [exertedBy] is the player who exerted it,
     * relative to the trigger's controller. [asItAttacks] restricts it to an exert chosen as an
     * optional cost to attack, never one paid as an activated ability's `Costs.Exert`. Re-exerting
     * an already-exerted permanent (CR 701.43b) is still an exert and fires it again.
     */
    @SerialName("ExertedEvent")
    @Serializable
    data class ExertedEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val exertedBy: Player = Player.You,
        val asItAttacks: Boolean = false,
    ) : EventPattern {
        override val description: String = if (asItAttacks) {
            "you exert this creature as it attacks"
        } else {
            val who = when (exertedBy) {
                Player.Each -> "a player exerts"
                Player.EachOpponent -> "an opponent exerts"
                else -> "you exert"
            }
            "$who ${if (filter == GameObjectFilter.Any) "a permanent" else "a ${filter.description}"}"
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * When a permanent is championed with this permanent (CR 702.72c) — "a permanent is
     * 'championed' by another permanent if the latter exiles the former as the direct result of a
     * champion ability." Mistbind Clique's "When a Faerie is championed with this creature, tap all
     * lands target player controls."
     *
     * Emitted by the champion ability's own resolution (the `then` branch of the gate the
     * `champion()` helper builds, `com.wingedsheep.sdk.dsl.champion`) and **only when a permanent
     * was actually exiled** — declining the choice sacrifices the champion instead and fires
     * nothing, faithful to "as the direct result of a champion ability". Distinct from the raw
     * [ZoneChangeEvent] the same exile also emits: that fires for any exile, this only for one a
     * *resolving champion ability* performed (the same Option A distinction as [TrainedEvent]).
     *
     * A parameterless [EventPattern] whose subject is the **championing** permanent, selected by
     * the watching ability's [com.wingedsheep.sdk.scripting.TriggerBinding], exactly like
     * [TrainedEvent] and [ExploitedEvent]:
     *  - [com.wingedsheep.sdk.scripting.TriggerBinding.SELF] — "championed with **this** creature"
     *    (Mistbind Clique). The champion is the ability's own source.
     *  - [com.wingedsheep.sdk.scripting.TriggerBinding.OTHER] — "championed with another permanent
     *    you control" (none printed; supported for the next card).
     *  - [com.wingedsheep.sdk.scripting.TriggerBinding.ANY] — no subject restriction.
     *
     * It carries no filter for the *championed* permanent's quality: the champion ability can only
     * ever exile something matching its own quality, so the printed "a Faerie is championed with
     * this creature" is already guaranteed by the champion clause above it. A card that needed a
     * narrower quality than its own champion quality would add the filter then, mirroring
     * [TrainedEvent]'s deliberately narrow shape.
     */
    @SerialName("ChampionedEvent")
    @Serializable
    data object ChampionedEvent : EventPattern {
        override val description: String = "a permanent is championed with this permanent"
    }

    // =========================================================================
    // Combat Damage Batch Triggers
    // =========================================================================

    /**
     * Whenever one or more creatures matching [sourceFilter] you control deal combat damage
     * to a player. Batching trigger — fires at most once per event batch regardless of how
     * many matching creatures connected.
     *
     * It fires once per damaged recipient: each player (and, with [orBattle], each battle) dealt
     * combat damage by one or more matching creatures. The matching creatures that hit that
     * recipient are the trigger's captured collection ("one of those Dragons").
     *
     * [toOneOrMorePlayers] is the "… deal combat damage to **one or more players**" form
     * (Contaminant Grafter): it fires once per combat-damage batch however many players (and, with
     * [orBattle], battles) were hit, capturing every matching creature that hit any of them. It binds
     * no triggering player — there is no single "that player" — so its effect must not read
     * `Player.TriggeringPlayer`. Each combat damage step (first strike, then regular) is its own
     * batch, so a first-strike step and the regular step can each fire it once. The players it hit
     * are seeded into the resolving ability's pipeline as the well-known collection
     * `IterationSpace.TRIGGER_DAMAGED_PLAYERS`: "the number of opponents dealt damage this way" is
     * its `_count`, "those players" is `Player.InCollection` over it.
     *
     * [toOpponents] narrows the damaged players to the observer's opponents — "… to **an opponent**"
     * (Parapet Thrasher) per player, "… to **one or more of your opponents**" (Hordewing Skaab) with
     * [toOneOrMorePlayers]. Damage to any other player neither fires the trigger nor counts.
     *
     * Examples:
     *   → OneOrMoreDealCombatDamageToPlayerEvent(sourceFilter = GameObjectFilter.Creature.withSubtype("Bird"))
     *     "Whenever one or more Birds you control deal combat damage to a player"
     *   → OneOrMoreDealCombatDamageToPlayerEvent(GameObjectFilter.Creature.withSubtype("Dragon"), orBattle = true)
     *     "Whenever one or more Dragons you control deal combat damage to a player or battle"
     *     (Zurgo and Ojutai)
     *   → OneOrMoreDealCombatDamageToPlayerEvent(toOneOrMorePlayers = true)
     *     "Whenever one or more creatures you control deal combat damage to one or more players"
     *     (Contaminant Grafter)
     *   → OneOrMoreDealCombatDamageToPlayerEvent(Creature.withSubtype("Zombie"), toOneOrMorePlayers = true, toOpponents = true)
     *     "Whenever one or more Zombies you control deal combat damage to one or more of your opponents"
     *     (Hordewing Skaab)
     */
    @SerialName("OneOrMoreDealCombatDamageToPlayerEvent")
    @Serializable
    data class OneOrMoreDealCombatDamageToPlayerEvent(
        val sourceFilter: GameObjectFilter = GameObjectFilter.Companion.Creature,
        /** Also count combat damage dealt to a battle — "to a player or battle". */
        val orBattle: Boolean = false,
        /** Fire once per batch across every damaged player — "to one or more players". */
        val toOneOrMorePlayers: Boolean = false,
        /** Only the observer's opponents count as damaged players — "to an opponent". */
        val toOpponents: Boolean = false,
        /** Observe qualifying damage from any controller, including opponents. */
        val anyController: Boolean = false
    ) : EventPattern {
        init {
            require(!(toOpponents && orBattle)) { "toOpponents has no battle form" }
        }

        override val description: String = buildString {
            append("one or more ")
            append(describeObjectForEvent(sourceFilter))
            if (!anyController) append(" you control")
            append(" deal combat damage to ")
            append(
                when {
                    toOneOrMorePlayers && toOpponents -> "one or more of your opponents"
                    toOneOrMorePlayers -> "one or more players"
                    toOpponents -> "an opponent"
                    else -> "a player"
                }
            )
            if (orBattle) append(if (toOneOrMorePlayers) " or battles" else " or battle")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = sourceFilter.applyTextReplacement(replacer)
            return if (newFilter !== sourceFilter) copy(sourceFilter = newFilter) else this
        }
    }

    /**
     * Whenever one or more creatures matching [sourceFilter] deal combat damage to *you* (the
     * trigger's controller). Defensive batching counterpart of
     * [OneOrMoreDealCombatDamageToPlayerEvent] — fires at most once per combat-damage batch
     * regardless of how many creatures connected with you.
     *
     * By default it binds only an arbitrary matching source as the triggering entity.
     *
     * [perSourceController] splits the batch by **who controls the damaging creatures**: it fires
     * once for each player controlling one or more matching creatures that dealt you combat damage
     * in the batch, binding that player as the triggering player (`Player.TriggeringPlayer`, "that
     * opponent") and capturing that player's matching creatures. A creature killed by the same
     * damage counts for its controller at the time it dealt the damage (last-known information).
     *
     * [orPlaneswalkersYouControl] widens the recipients to "you **or a planeswalker you control**":
     * the batch is split by **recipient** — one firing for you, and one more for each planeswalker
     * you control that was dealt combat damage (Vengeful Pharaoh's ruling: damage to you and to a
     * planeswalker you control at once triggers it twice). A planeswalker the same damage destroyed
     * still counts, judged by its controller when it was dealt the damage (last-known information).
     * A planeswalker firing binds that planeswalker as the damage recipient; the firing for you
     * binds only a triggering (damaging) entity, as the default does.
     *
     * Examples:
     *   → OneOrMoreDealCombatDamageToYouEvent()
     *     "Whenever one or more creatures deal combat damage to you" (Witch-king of Angmar)
     *   → OneOrMoreDealCombatDamageToYouEvent(Creature.opponentControls(), perSourceController = true)
     *     "Whenever one or more creatures an opponent controls deal combat damage to you, that
     *     opponent gets a poison counter" (Norn's Decree)
     *   → OneOrMoreDealCombatDamageToYouEvent(orPlaneswalkersYouControl = true)
     *     "Whenever combat damage is dealt to you or a planeswalker you control" (Vengeful Pharaoh)
     */
    @SerialName("OneOrMoreDealCombatDamageToYouEvent")
    @Serializable
    data class OneOrMoreDealCombatDamageToYouEvent(
        val sourceFilter: GameObjectFilter = GameObjectFilter.Companion.Creature,
        /** Fire once per controller of the damaging creatures, binding that controller. */
        val perSourceController: Boolean = false,
        /** Also fire once for each planeswalker you control dealt combat damage in the batch. */
        val orPlaneswalkersYouControl: Boolean = false
    ) : EventPattern {
        init {
            require(!(perSourceController && orPlaneswalkersYouControl)) {
                "perSourceController splits by damaging player, orPlaneswalkersYouControl by recipient — pick one"
            }
        }

        override val description: String = buildString {
            append("one or more ")
            append(describeObjectForEvent(sourceFilter))
            append(" deal combat damage to you")
            if (orPlaneswalkersYouControl) append(" or a planeswalker you control")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = sourceFilter.applyTextReplacement(replacer)
            return if (newFilter !== sourceFilter) copy(sourceFilter = newFilter) else this
        }
    }

    /**
     * Whenever one or more of *your opponents* (the trigger controller's opponents, CR 102.3) are
     * dealt combat damage. Batching trigger keyed on the *damaged players* rather than the sources:
     * it fires at most once per combat-damage batch however many opponents were hit and whatever
     * dealt the damage — unlike [OneOrMoreDealCombatDamageToPlayerEvent], which fires once per
     * damaged player and only counts sources you control.
     *
     * Examples:
     *   → OpponentsDealtCombatDamageEvent + `triggerRestriction = Conditions.IsYourTurn`
     *     "When one or more of your opponents are dealt combat damage during your turn"
     *     (Fblthp, Impossibly Lost)
     */
    @SerialName("OpponentsDealtCombatDamageEvent")
    @Serializable
    data object OpponentsDealtCombatDamageEvent : EventPattern {
        override val description: String = "one or more of your opponents are dealt combat damage"
    }

    // =========================================================================
    // Leave Battlefield Without Dying Batch Triggers
    // =========================================================================

    /**
     * Whenever one or more creatures you control leave the battlefield without dying.
     * Batching trigger — fires at most once per event batch regardless of how many
     * creatures left. "Without dying" means moving to any zone other than graveyard
     * (e.g., exiled, returned to hand, put on library).
     *
     * Examples:
     *   → LeaveBattlefieldWithoutDyingEvent()
     *     "Whenever one or more creatures you control leave the battlefield without dying"
     *   → LeaveBattlefieldWithoutDyingEvent(filter = GameObjectFilter.Creature)
     *     Same, with explicit creature filter
     */
    @SerialName("LeaveBattlefieldWithoutDyingEvent")
    @Serializable
    data class LeaveBattlefieldWithoutDyingEvent(
        val filter: GameObjectFilter = GameObjectFilter.Companion.Creature,
        val excludeSelf: Boolean = false,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val includeDeaths: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            append("one or more ")
            if (excludeSelf) append("other ")
            append(describeObjectForEvent(filter))
            append(" you control leave the battlefield")
            if (!includeDeaths) append(" without dying")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    // =========================================================================
    // Death Batch Triggers
    // =========================================================================

    /**
     * Whenever one or more creatures you control die.
     *
     * "Die" means a creature is put into a graveyard from the battlefield (CR 700.4).
     * This is a **batching trigger** — it fires at most once per event batch, regardless
     * of how many matching creatures died simultaneously. A board wipe that destroys
     * several of your creatures at once fires this once, not once per creature — the key
     * difference from the per-creature [ZoneChangeEvent] death shape (one event each),
     * which over-counts on mass removal.
     *
     * [excludeSelf] models the "other" in "one or more *other* creatures you control die":
     * the trigger's own source death does not count toward the batch.
     *
     * The [filter] decides which permanent types count — it is not creature-only. With a
     * noncreature filter this is "one or more [filter] are put into a graveyard from the
     * battlefield": `GameObjectFilter.CreatureOrArtifact` is Seer of Stolen Sight's "one or more
     * artifacts and/or creatures you control are put into a graveyard from the battlefield", and a
     * dying noncreature artifact token counts. The filter is matched against each permanent's
     * last-known information, by the same matcher as the per-object zone-change trigger.
     *
     * Detection is handled specially by TriggerDetector: after processing individual events,
     * it groups battlefield→graveyard zone changes by each creature's last-known controller,
     * checks the creature filter, and fires the trigger at most once per qualifying controller.
     *
     * Examples:
     * - "Whenever one or more other creatures you control die, put a +1/+1 counter on this creature."
     *   → CreaturesYouControlDiedEvent(excludeSelf = true)   (Vengeful Townsfolk)
     */
    @SerialName("CreaturesYouControlDiedEvent")
    @Serializable
    data class CreaturesYouControlDiedEvent(
        val filter: GameObjectFilter = GameObjectFilter.Companion.Creature,
        val excludeSelf: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            append("one or more ")
            if (excludeSelf) append("other ")
            append(describeObjectForEvent(filter))
            // The filter's controller predicate scopes the trigger (you control / an opponent
            // controls); a null predicate keeps the historical "you control" wording.
            append(
                when (filter.controllerPredicate) {
                    com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent ->
                        " an opponent controls"
                    com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByAny -> ""
                    else -> " you control"
                }
            )
            // "Die" is creature vocabulary (CR 700.4); anything wider is spelled out.
            val creaturesOnly = filter.anyOf.isEmpty() &&
                com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature in filter.cardPredicates
            append(if (creaturesOnly) " die" else " are put into a graveyard from the battlefield")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    // =========================================================================
    // Enter Battlefield Batch Triggers
    // =========================================================================

    /**
     * Whenever one or more permanents matching a filter you control enter the battlefield.
     * Batching trigger — fires at most once per event batch regardless of how many
     * permanents entered.
     *
     * Examples:
     *   → PermanentsEnteredEvent(filter = GameObjectFilter.Noncreature and GameObjectFilter.Nonland)
     *     "Whenever one or more noncreature, nonland permanents you control enter"
     *   → PermanentsEnteredEvent()
     *     "Whenever one or more permanents you control enter"
     */
    @SerialName("PermanentsEnteredEvent")
    @Serializable
    data class PermanentsEnteredEvent(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        /**
         * "One or more OTHER …" — the trigger's own source never counts toward the batch,
         * so the ability doesn't fire off its source's own entry (Valley Questcaller).
         * Contrast Satoru, the Infiltrator ("Satoru and/or one or more other creatures"),
         * which deliberately counts itself and leaves this false.
         */
        val excludeSource: Boolean = false,
        /** Created tokens enter from nowhere. Copies of permanent spells enter from the stack. */
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val createdOnly: Boolean = false,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val excludePlayedLands: Boolean = false
    ) : EventPattern {
        override val description: String = buildString {
            if (createdOnly) append("you create ")
            append("one or more ")
            if (excludeSource) append("other ")
            append(describeObjectForEvent(filter))
            if (createdOnly) append(" tokens") else append(" you control enter the battlefield")
            if (excludePlayedLands) append(" without being played")
        }

        override fun applyTextReplacement(replacer: TextReplacer): EventPattern {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    // =========================================================================
    // Saga Chapter Resolution
    // =========================================================================

    /**
     * Whenever a Saga chapter ability resolves. With [finalChapterOnly] = true (the default),
     * only the Saga's *final* chapter ability matches — "Whenever the final chapter ability of a
     * Saga you control resolves" (Tom Bombadil). With it false, any chapter ability matches.
     *
     * The Saga must be controlled by the trigger source's controller ([player] = Player.You).
     * Saga chapter abilities are detected from lore-counter additions and put on the stack by the
     * engine; when one resolves it emits a SagaChapterResolvedEvent that this pattern matches.
     * The Saga is the triggering entity, with last-known information from the moment its chapter
     * began resolving — "that Saga's mana value" survives the CR 714.4 sacrifice (Narci, Fable Singer).
     *
     * Pair with `oncePerTurn = true` on the triggered ability for "This ability triggers only once
     * each turn."
     */
    @SerialName("SagaChapterResolvedEvent")
    @Serializable
    data class SagaChapterResolvedEvent(
        val player: Player = Player.You,
        val finalChapterOnly: Boolean = true
    ) : EventPattern {
        override val description: String = buildString {
            append("the ")
            if (finalChapterOnly) append("final chapter ") else append("chapter ")
            append("ability of a Saga ")
            append(if (player == Player.You) "you control" else "${player.description} controls")
            append(" resolves")
        }
    }
}

/**
 * Builds a natural-language description of a [GameObjectFilter] for use in
 * event descriptions. Adds an article and places controller after the noun.
 *
 * Examples:
 *   GameObjectFilter.Any                        -> "a card or permanent"
 *   GameObjectFilter.Creature                   -> "a creature"
 *   GameObjectFilter.Creature.youControl()      -> "a creature you control"
 *   GameObjectFilter.NonlandPermanent            -> "a nonland permanent"
 *   GameObjectFilter.Token                       -> "a token"
 */
internal fun describeObjectForEvent(filter: GameObjectFilter): String {
    val baseParts = buildString {
        filter.statePredicates.forEach { append(it.description); append(" ") }
        filter.cardPredicates.forEach { append(it.description); append(" ") }
    }.trim()

    val controllerSuffix = filter.controllerPredicate
        ?.description
        ?.takeIf { it.isNotEmpty() }
        ?.let { " $it" }
        ?: ""

    if (baseParts.isEmpty()) {
        return "a card or permanent$controllerSuffix"
    }

    // "this land" (StatePredicate.IsSource) is already determined — no article in front of it.
    if (baseParts.startsWith("this ")) return "$baseParts$controllerSuffix"

    val article = if (baseParts.first().lowercaseChar() in "aeiou") "an" else "a"

    return "$article $baseParts$controllerSuffix"
}

/**
 * Head nouns whose MTG plural the regular rules in [pluralizeHeadNoun] get wrong. Curated from the
 * `Subtype` catalog rather than derived: English pluralization can't be inferred from spelling
 * (`Rhino` → `Rhinos` but `Hero` → `Heroes`; `Fox` → `Foxes` but `Fish` → `Fish`), and a wrong
 * guess ships as player-visible text.
 *
 * **Only entries that differ from what the regular rules already produce are listed** — `Cyclops`,
 * `Fungus`, `Pegasus` and `Plains` are absent because the "already ends in -s" rule leaves them
 * alone, which is right for all four. Subtypes WotC writes as invariant plurals (`Fish`, `Merfolk`,
 * `Myr`, `Eldrazi`, …) map to themselves.
 *
 * This list is deliberately incomplete: it covers the head nouns reachable from today's `Subtype`
 * catalog. Extend it when a new wording needs one, and add the case to
 * `DescribeObjectsForEventTest`.
 */
private val IRREGULAR_PLURAL_HEAD_NOUNS: Map<String, String> = mapOf(
    // -f / -fe → -ves
    "Elf" to "Elves",
    "Wolf" to "Wolves",
    "Werewolf" to "Werewolves",
    "Dwarf" to "Dwarves",
    // genuinely irregular
    "Hero" to "Heroes",
    "Mouse" to "Mice",
    "Class" to "Classes",
    "Homunculus" to "Homunculi",
    "Octopus" to "Octopuses",
    // invariant plurals
    "Equipment" to "Equipment",
    "Fish" to "Fish",
    "Jellyfish" to "Jellyfish",
    "Merfolk" to "Merfolk",
    "Treefolk" to "Treefolk",
    "Moonfolk" to "Moonfolk",
    "Kithkin" to "Kithkin",
    "Kor" to "Kor",
    "Myr" to "Myr",
    "Eldrazi" to "Eldrazi",
    "Kavu" to "Kavu",
    "Kree" to "Kree",
    "Efreet" to "Efreet",
    "Djinn" to "Djinn",
)

/**
 * The plural of a single head noun — [IRREGULAR_PLURAL_HEAD_NOUNS] first, then the regular English
 * rules. Split out from [describeObjectsForEvent] so it can be tested directly against the subtype
 * catalog.
 */
internal fun pluralizeHeadNoun(head: String): String {
    IRREGULAR_PLURAL_HEAD_NOUNS[head]?.let { return it }
    return when {
        // Already plural ("creatures", "permanents") or an invariant -s noun ("Plains").
        head.endsWith("s", ignoreCase = true) -> head
        head.endsWith("ch", ignoreCase = true) || head.endsWith("sh", ignoreCase = true) ||
            head.endsWith("x", ignoreCase = true) || head.endsWith("z", ignoreCase = true) -> "${head}es"
        else -> "${head}s"
    }
}

/**
 * The plural counterpart of [describeObjectForEvent], for the "one or more <things>" batch event
 * wordings: no article, head noun pluralized, controller still a suffix rather than the prefix
 * `GameObjectFilter.description` renders it as.
 *
 * Examples (each prefixed with "one or more " by the caller):
 *   GameObjectFilter.Creature                                 -> "creatures"
 *   GameObjectFilter.Creature.youControl()                    -> "creatures you control"
 *   GameObjectFilter.Creature.youControl().withSubtype(HERO)  -> "creature Heroes you control"
 *   GameObjectFilter.Creature.youControl().withSubtype(ELF)   -> "creature Elves you control"
 *
 * Note the word order in the last two: predicates render in the order they were added to the
 * filter, and `withSubtype` *appends*, so the subtype trails the type ("creature Heroes", not
 * "Hero creatures"). That is [describeObjectForEvent]'s existing convention — it renders the
 * singular as "a creature Hero you control" — and is kept here on purpose so the two describers
 * agree; changing it would move generated text for the whole corpus, not just batch triggers.
 * It also means the head noun is the **subtype** whenever there is one, which is why
 * [pluralizeHeadNoun] needs the irregular table.
 */
internal fun describeObjectsForEvent(filter: GameObjectFilter): String {
    val baseParts = buildString {
        filter.statePredicates.forEach { append(it.description); append(" ") }
        filter.cardPredicates.forEach { append(it.description); append(" ") }
    }.trim()

    val controllerSuffix = filter.controllerPredicate
        ?.description
        ?.takeIf { it.isNotEmpty() }
        ?.let { " $it" }
        ?: ""

    if (baseParts.isEmpty()) {
        return "cards or permanents$controllerSuffix"
    }

    // Only the head noun (the last word) pluralizes: "creature Hero" -> "creature Heroes".
    val head = baseParts.substringAfterLast(' ')
    val plural = pluralizeHeadNoun(head)
    val pluralized = if (baseParts.contains(' ')) {
        "${baseParts.substringBeforeLast(' ')} $plural"
    } else {
        plural
    }

    return "$pluralized$controllerSuffix"
}

/**
 * How an [EventPattern.DrawEvent] treats the first card a player draws in each of their own draw
 * steps (CR 504.1 — normally the turn-based draw, but whichever card is drawn first in that step).
 */
@Serializable
enum class DrawStepFirstCard {
    /** Every draw matches ("whenever you draw a card"). */
    INCLUDED,

    /** Every draw but that one matches (Orcish Bowmasters, Bard, King of Dale). */
    EXCLUDED,

    /** Only that draw matches (Wiretapping). */
    ONLY,
}

/** "first", "second", … "twelfth" for the ordinal trigger templates; "13th", "21st", … as digits. */
internal fun ordinalWord(n: Int): String = listOf(
    "first", "second", "third", "fourth", "fifth", "sixth",
    "seventh", "eighth", "ninth", "tenth", "eleventh", "twelfth"
).getOrNull(n - 1) ?: (n.toString() + when {
    n % 100 in 11..13 -> "th"
    n % 10 == 1 -> "st"
    n % 10 == 2 -> "nd"
    n % 10 == 3 -> "rd"
    else -> "th"
})

/**
 * Which defenders a [EventPattern.CreaturesAttackYouEvent] watches (CR 508.1b — each attacker is
 * declared attacking a player, planeswalker or battle).
 */
@Serializable
enum class AttackedDefenders {
    /** "creatures attack **you**" — only attackers declared against the player themself. */
    YOU,

    /** "attack you **and/or planeswalkers you control**" — one firing, counting both (Tomik, Wielder of Law). */
    YOU_AND_PLANESWALKERS_YOU_CONTROL,

    /**
     * "whenever an opponent attacks **a planeswalker you control** with one or more creatures" —
     * one firing per planeswalker you control that is attacked (Oath of Kaya's ruling), never for
     * attackers aimed at you.
     */
    EACH_PLANESWALKER_YOU_CONTROL
}
