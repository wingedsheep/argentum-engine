package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceKeywordText
import com.wingedsheep.sdk.scripting.text.replaceWords
import com.wingedsheep.sdk.scripting.util.numberToWord
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Stack Effects — Counter
// =============================================================================

/**
 * What kind of stack object to counter.
 */
@Serializable
sealed interface CounterTarget {
    /** Counter a spell (goes to graveyard/exile). */
    @SerialName("CounterTarget.Spell")
    @Serializable
    data object Spell : CounterTarget

    /** Counter an activated or triggered ability (removed from stack, no zone change). */
    @SerialName("CounterTarget.Ability")
    @Serializable
    data object Ability : CounterTarget

    /**
     * Counter a spell or an activated/triggered ability. The executor dispatches at
     * resolution: if the stack entity has a [com.wingedsheep.engine.state.components.stack.SpellOnStackComponent]
     * it is countered as a spell (subject to [CounterDestination]); otherwise it is
     * countered as an ability. Used by cards like Teferi's Response.
     */
    @SerialName("CounterTarget.SpellOrAbility")
    @Serializable
    data object SpellOrAbility : CounterTarget
}

/**
 * How the target of the counter is identified.
 */
@Serializable
sealed interface CounterTargetSource {
    /** Uses a chosen target from context.targets (normal targeting). */
    @SerialName("CounterTargetSource.Chosen")
    @Serializable
    data object Chosen : CounterTargetSource

    /** Uses context.triggeringEntityId (for triggered abilities like Decree of Silence). */
    @SerialName("CounterTargetSource.TriggeringEntity")
    @Serializable
    data object TriggeringEntity : CounterTargetSource

    /**
     * The spell or ability that made a becomes-the-target trigger fire — read from the trigger's
     * targeting object (`EffectTarget.TargetingSource`), not from the triggering entity, which is
     * the permanent that was targeted. "Whenever this creature becomes the target of a spell or
     * ability for the first time each turn, counter that spell or ability" (Glyph Keeper) is
     * `CounterEffect(target = SpellOrAbility, targetSource = TargetingSource)`. Untargeted: an object
     * that already left the stack is left alone. (Ward's "counter it unless its controller pays" keeps
     * [WardCounterEffect], whose [WardCost] also charges life, discards and sacrifices.)
     */
    @SerialName("CounterTargetSource.TargetingSource")
    @Serializable
    data object TargetingSource : CounterTargetSource

    /**
     * Every object on the stack of the effect's [CounterTarget] kind whose controller is one of
     * [controller] — untargeted. "For each spell and ability your opponents control, counter it
     * unless its controller pays {4}" (Whirlwind Denial) is
     * `CounterEffect(target = SpellOrAbility, targetSource = EachOnStack(), condition = UnlessPaysMana("{4}"))`.
     * [CounterEffect.filter] narrows the set further; the resolving object itself is never included.
 * Only the unless-pays shape: an unconditional "counter all …" is [CounterAllOnStackEffect].
     *
     * With an unless-pays condition the controllers decide in APNAP order (starting with the
     * active player), each choosing which of their objects to pay for and paying, and then every
     * object nobody paid for is countered at the same time (Whirlwind Denial's ruling). The
     * per-object "If they do, …" rider is not supported here.
     */
    @SerialName("CounterTargetSource.EachOnStack")
    @Serializable
    data class EachOnStack(val controller: Player = Player.EachOpponent) : CounterTargetSource
}

/**
 * Where the countered spell goes.
 */
@Serializable
sealed interface CounterDestination {
    /** Put the countered card onto the battlefield under the countering player's control. */
    @SerialName("CounterDestination.Battlefield")
    @Serializable
    data object Battlefield : CounterDestination

    /** Spell goes to owner's graveyard (default). */
    @SerialName("CounterDestination.Graveyard")
    @Serializable
    data object Graveyard : CounterDestination

    /**
     * Spell is exiled instead of going to graveyard.
     * @property grantFreeCast If true, the controller may cast the exiled card
     *   without paying its mana cost for as long as it remains exiled.
     */
    @SerialName("CounterDestination.Exile")
    @Serializable
    data class Exile(val grantFreeCast: Boolean = false) : CounterDestination

    /**
     * Spell is put into its owner's **hand** instead of their graveyard — Remand's "put it into
     * its owner's hand instead of into that player's graveyard".
     *
     * This is a genuine counter, not a bounce: the spell can't be countered check still applies
     * (Remand's 2021-03-19 ruling — an uncounterable spell is neither countered nor returned),
     * a `SpellCounteredEvent` still fires so "whenever a spell is countered" triggers see it, and
     * a card cast with flashback is still exiled by its own replacement rather than landing in
     * hand. That is exactly why this is a [CounterDestination] rather than
     * `ReturnSpellToOwnersHandEffect`, which is explicitly *not* a counter.
     */
    @SerialName("CounterDestination.Hand")
    @Serializable
    data object Hand : CounterDestination

    /**
     * Spell is put into its owner's **library** instead of their graveyard. One position is a
     * fixed placement (Memory Lapse's "on top"); several are a choice made by the *counter's*
     * controller, not the countered spell's (Hinder's 2020-08-07 ruling — "your choice of the
     * top or bottom").
     *
     * Still a genuine counter, like [Hand]: an uncounterable spell is untouched and no choice is
     * asked, a `SpellCounteredEvent` fires, and a counter replacement or a flashback card's own
     * exile rider wins over the library. That is why this is a [CounterDestination] rather than
     * `PutOnLibraryPositionOfChoiceEffect` on a spell, which moves it without countering it.
     */
    @SerialName("CounterDestination.Library")
    @Serializable
    data class Library(val positions: List<LibraryChoicePosition>) : CounterDestination {
        init {
            require(positions.isNotEmpty()) { "CounterDestination.Library needs at least one position" }
        }
    }
}

/**
 * Optional condition that allows the spell's controller to prevent countering.
 */
@Serializable
sealed interface CounterCondition : TextReplaceable<CounterCondition> {
    /** No condition — always counter. */
    @SerialName("CounterCondition.Always")
    @Serializable
    data object Always : CounterCondition

    /**
     * Counter unless controller pays a fixed mana cost.
     *
     * @property onPaid Optional effect run **only if** the spell's controller pays the
     *   cost (the "If they do, …" rider on cards like Divert Disaster). Executed with
     *   the original spell's caster (of the counter, not of the countered spell) as
     *   `controllerId`, so "you create a Lander token" targets the counter's caster.
     *   When the spell is countered instead, the rider does not run.
     */
    @SerialName("CounterCondition.UnlessPaysMana")
    @Serializable
    data class UnlessPaysMana(
        val cost: ManaCost,
        val onPaid: Effect? = null
    ) : CounterCondition {
        override fun applyTextReplacement(replacer: TextReplacer): CounterCondition {
            val newOnPaid = onPaid?.applyTextReplacement(replacer)
            return if (newOnPaid !== onPaid) copy(onPaid = newOnPaid) else this
        }
    }

    /**
     * Counter unless controller pays a dynamic generic mana cost. An amount of 0 or less is a {0}
     * cost: its payer is still asked, and may decline and have the spell countered (CR 118.5).
     *
     * @property onPaid See [UnlessPaysMana.onPaid].
     */
    @SerialName("CounterCondition.UnlessPaysDynamic")
    @Serializable
    data class UnlessPaysDynamic(
        val amount: DynamicAmount,
        val onPaid: Effect? = null
    ) : CounterCondition {
        override fun applyTextReplacement(replacer: TextReplacer): CounterCondition {
            val newAmount = amount.applyTextReplacement(replacer)
            val newOnPaid = onPaid?.applyTextReplacement(replacer)
            return if (newAmount !== amount || newOnPaid !== onPaid)
                copy(amount = newAmount, onPaid = newOnPaid) else this
        }
    }
}

/**
 * Unified counter effect for all counter-spell and counter-ability variations.
 *
 * Replaces the former CounterSpellEffect, CounterSpellWithFilterEffect,
 * CounterUnlessPaysEffect, CounterUnlessDynamicPaysEffect, CounterTriggeringSpellEffect,
 * CounterSpellToExileEffect, and CounterAbilityEffect with a single parametrized type.
 *
 * Examples:
 * - "Counter target spell" → CounterEffect()
 * - "Counter target creature spell" → CounterEffect(filter = creatureFilter)
 * - "Counter unless pays {2}" → CounterEffect(condition = UnlessPaysMana(ManaCost.parse("{2}")))
 * - "Counter that spell" → CounterEffect(targetSource = TriggeringEntity)
 * - "Counter and exile" → CounterEffect(counterDestination = Exile())
 * - "Counter target ability" → CounterEffect(target = Ability)
 * - "Counter target spell. … the spell countered this way" →
 *   CounterEffect(storeCounteredAs = key), then read the `key` pipeline collection
 *
 * @property storeCounteredAs Pipeline collection that receives the object this effect *actually*
 *   countered — the handle for "if that spell is countered this way" / "the spell countered this
 *   way" riders that aren't a destination change (Psychic Rebuttal copies it). It holds nothing when
 *   nothing was countered (the key may be left unwritten, which every reader treats as empty): the spell can't be countered, its controller paid, or it left the stack
 *   first. A countered spell keeps its entity id in its new zone, and the copy path reads it as it
 *   last existed on the stack (CR 608.2h), so `EffectTarget.PipelineTarget(key)` names it. The
 *   stack-wide [CounterAllOnStackEffect.storeCountAs] is the batch sibling.
 */
@SerialName("Counter")
@Serializable
data class CounterEffect(
    val target: CounterTarget = CounterTarget.Spell,
    val targetSource: CounterTargetSource = CounterTargetSource.Chosen,
    val counterDestination: CounterDestination = CounterDestination.Graveyard,
    val condition: CounterCondition = CounterCondition.Always,
    val filter: TargetFilter? = null,
    val storeCounteredAs: String? = null
) : Effect {
    init {
        if (counterDestination == CounterDestination.Battlefield) {
            require(target == CounterTarget.Spell && targetSource !is CounterTargetSource.EachOnStack) {
                "Putting a countered card onto the battlefield requires one spell"
            }
            require(storeCounteredAs == null) { "A battlefield entry can pause before publishing a countered collection" }
        }
        if (targetSource is CounterTargetSource.EachOnStack) {
            require(storeCounteredAs == null) {
                "CounterTargetSource.EachOnStack records nothing; a stack-wide 'countered this way' is CounterAllOnStackEffect.storeCountAs"
            }
            require(condition !is CounterCondition.Always) {
                "Unconditional stack-wide counters are CounterAllOnStackEffect; EachOnStack is the unless-pays shape"
            }
            val onPaid = when (condition) {
                CounterCondition.Always -> null
                is CounterCondition.UnlessPaysMana -> condition.onPaid
                is CounterCondition.UnlessPaysDynamic -> condition.onPaid
            }
            require(onPaid == null) { "CounterTargetSource.EachOnStack has no per-object onPaid rider" }
            require(counterDestination !is CounterDestination.Library || counterDestination.positions.size == 1) {
                "CounterTargetSource.EachOnStack needs a fixed library position"
            }
        }
    }

    override val description: String = buildString {
        if (targetSource is CounterTargetSource.EachOnStack) {
            val kind = filter?.baseFilter?.description ?: when (target) {
                CounterTarget.Spell -> "spell"
                CounterTarget.Ability -> "activated or triggered ability"
                CounterTarget.SpellOrAbility -> "spell and ability"
            }
            val whose = when (targetSource.controller) {
                Player.EachOpponent -> "your opponents control"
                Player.You -> "you control"
                Player.Each -> "on the stack"
                else -> "${targetSource.controller.description} controls"
            }
            append("For each $kind $whose, counter it")
            appendUnlessPays()
            return@buildString
        }
        when (target) {
            CounterTarget.Ability -> {
                append(
                    if (targetSource == CounterTargetSource.TriggeringEntity) "Counter that ability"
                    else "Counter target activated or triggered ability"
                )
                appendUnlessPays()
            }
            CounterTarget.SpellOrAbility -> {
                if (targetSource == CounterTargetSource.TargetingSource) {
                    append("Counter that spell or ability")
                } else if (filter != null) {
                    append("Counter target ${filter.baseFilter.description}")
                } else {
                    append("Counter target spell or ability")
                }
                appendUnlessPays()
            }
            CounterTarget.Spell -> {
                when (condition) {
                    is CounterCondition.Always -> {
                        if (targetSource == CounterTargetSource.TriggeringEntity) {
                            append("Counter that spell")
                        } else if (filter != null) {
                            append("Counter target ${filter.baseFilter.description} spell")
                        } else {
                            append("Counter target spell")
                        }
                    }
                    is CounterCondition.UnlessPaysMana, is CounterCondition.UnlessPaysDynamic -> {
                        append("Counter target spell")
                        appendUnlessPays()
                    }
                }
                when (val dest = counterDestination) {
                    CounterDestination.Battlefield ->
                        append(". If that spell is countered this way, put that card onto the battlefield under your control instead of into its owner's graveyard")
                    CounterDestination.Graveyard -> {}
                    is CounterDestination.Exile -> {
                        if (condition is CounterCondition.UnlessPaysMana || condition is CounterCondition.UnlessPaysDynamic) {
                            append(". If countered, exile it")
                        } else {
                            append(". Exile it instead of putting it into its owner's graveyard")
                        }
                        if (dest.grantFreeCast) {
                            append(". You may cast that card without paying its mana cost for as long as it remains exiled")
                        }
                    }
                    CounterDestination.Hand -> {
                        if (condition is CounterCondition.UnlessPaysMana || condition is CounterCondition.UnlessPaysDynamic) {
                            append(". If countered, put it into its owner's hand")
                        } else {
                            append(". If that spell is countered this way, put it into its owner's hand instead of into that player's graveyard")
                        }
                    }
                    is CounterDestination.Library -> {
                        val where = if (dest.positions.size == 1) {
                            "on the ${dest.positions.single().phrase} of its owner's library"
                        } else {
                            "on your choice of the ${dest.positions.joinToString(" or ") { it.phrase }} of its owner's library"
                        }
                        if (condition is CounterCondition.UnlessPaysMana || condition is CounterCondition.UnlessPaysDynamic) {
                            append(". If countered, put it $where")
                        } else {
                            append(". If that spell is countered this way, put that card $where instead of into that player's graveyard")
                        }
                    }
                }
            }
        }
    }

    private fun StringBuilder.appendUnlessPays() {
        val (price, onPaid) = when (condition) {
            CounterCondition.Always -> return
            is CounterCondition.UnlessPaysMana -> condition.cost.toString() to condition.onPaid
            is CounterCondition.UnlessPaysDynamic -> condition.amount.description to condition.onPaid
        }
        append(" unless its controller pays $price")
        onPaid?.let { append(". If they do, ${it.description.replaceFirstChar(Char::lowercase)}") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter?.applyTextReplacement(replacer)
        val newCondition = condition.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCondition !== condition)
            copy(filter = newFilter, condition = newCondition) else this
    }
}

/**
 * Exile target spell on the stack (CR 718 "exile target spell" — Aven Interrupter).
 *
 * Distinct from [CounterEffect] with [CounterDestination.Exile]: this is **not** a counter.
 * It exiles the spell regardless of can't-be-countered (Aven Interrupter's ruling: "Spells that
 * can't be countered can still be exiled. They won't resolve."), and it fires no
 * "whenever a spell is countered" trigger. The spell still fails to resolve because it leaves
 * the stack. The target is the chosen spell (`target(TargetFilter.SpellOnStack)` supplies
 * the requirement).
 *
 * @property makePlotted When true, the exiled card becomes *plotted* for its **owner** (CR 718.2):
 *   it gains the plotted designation and a permanent free-cast-on-a-later-turn permission. Pairs
 *   with [com.wingedsheep.sdk.scripting.effects.MakePlottedEffect]'s owner-controls semantics, but
 *   reads its subject from the stack instead of a gathered collection.
 * @property fixedAlternativeManaCost When non-null, the exiled card's **owner** may cast it from
 *   exile for this *fixed* mana cost (e.g. `{2}`) instead of its printed cost, for as long as it
 *   stays exiled — the spell-on-stack form of the **Airbend** keyword (Aang, Swift Savior:
 *   "airbend … target … spell"). Reuses `PlayWithFixedAlternativeManaCostComponent`, the same
 *   primitive the permanent [com.wingedsheep.sdk.dsl.Effects.Airbend] uses; mutually exclusive with
 *   [makePlotted]. Because this is "exile it", not "counter it", it works on spells that can't be
 *   countered (see [exileSpell]'s non-counter semantics).
 * @property emitAirbend When true, exiling the spell counts as an **airbend** (CR 701.65b): the
 *   executor records a [com.wingedsheep.sdk.core.BendType.AIR] bend for the controller and fires
 *   `Triggers.you.bends(types)`, but only if the spell was actually exiled (a target
 *   that already left the stack exiles nothing → no bend). Set via [com.wingedsheep.sdk.dsl.Effects.AirbendSpell];
 *   left false for a plain non-airbend exile-spell (Aven Interrupter).
 * @property linkToSource When true, the exiled card is appended to the effect source's
 *   `LinkedExileComponent`, so a later ability of that same source can say "the exiled card" — the
 *   stack-side counterpart of [ExileLinkedToSourceEffect] and of `MoveCollection(linkToSource = true)`.
 *   Nothing returns automatically; the link is only a handle. **Spell Queller** pairs it with a
 *   leaves-the-battlefield trigger that gathers `CardSource.FromLinkedExile()` and grants the card's
 *   owner a free cast. The link survives the source's own zone change, so the leaves trigger still
 *   finds it.
 */
@SerialName("ExileTargetSpell")
@Serializable
data class ExileTargetSpellEffect(
    val makePlotted: Boolean = false,
    val fixedAlternativeManaCost: ManaCost? = null,
    val emitAirbend: Boolean = false,
    val linkToSource: Boolean = false,
    /** Hold the announced spell for this many of its controller's upkeeps. */
    val delayCounters: com.wingedsheep.sdk.scripting.values.DynamicAmount? = null,
    /**
     * Which spell is exiled: the chosen spell target ([CounterTargetSource.Chosen], the default),
     * or the spell that fired the trigger ([CounterTargetSource.TriggeringEntity]) — "whenever a
     * player casts an instant or sorcery card, exile it" (Eye of the Storm), which targets
     * nothing. The same axis [CounterEffect.targetSource] carries for Decree of Silence.
     */
    val spell: CounterTargetSource = CounterTargetSource.Chosen
) : Effect {
    init {
        require(spell !is CounterTargetSource.EachOnStack) { "ExileTargetSpellEffect exiles one spell; EachOnStack is a CounterEffect axis" }
        require(spell != CounterTargetSource.TargetingSource) { "ExileTargetSpellEffect exiles a chosen or triggering spell; TargetingSource is a CounterEffect axis" }
    }

    override val description: String = buildString {
        append(if (spell == CounterTargetSource.TriggeringEntity) "Exile that spell" else "Exile target spell")
        if (delayCounters != null) append(" with ${delayCounters.description} delay counters on it")
        if (makePlotted) append(". It becomes plotted")
        if (fixedAlternativeManaCost != null) {
            append(". Its owner may cast it for $fixedAlternativeManaCost rather than its mana cost")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCounters = delayCounters?.applyTextReplacement(replacer)
        return if (newCounters !== delayCounters) copy(delayCounters = newCounters) else this
    }
}

/**
 * Exile every spell on the stack matching the controller scope.
 *
 * This is not a counter: spells that can't be countered are still exiled. [excludeSource]
 * supports the common "all other spells" wording when this effect is resolving from a spell.
 */
@SerialName("ExileSpellsOnStack")
@Serializable
data class ExileSpellsOnStackEffect(
    val opponentsOnly: Boolean = false,
    val excludeSource: Boolean = true,
) : Effect {
    override val description: String = buildString {
        append("Exile all ")
        if (excludeSource) append("other ")
        if (opponentsOnly) append("opponents' ")
        append("spells")
    }
}

// =============================================================================
// Stack Effects — Counter All
// =============================================================================

/**
 * Counter every spell and/or ability on the stack matching the controller filter.
 * Non-targeted — resolves against whatever is on the stack at resolution time, except the spell this
 * effect is resolving from ("counter all other spells", Swift Silence).
 *
 * Used by "mass counter" effects like Glen Elendra's Answer:
 * "Counter all spells your opponents control and all abilities your opponents control."
 *
 * If [storeCountAs] is set, the countered entity IDs are stored in the pipeline as
 * a named collection. Subsequent pipeline effects can read the count via
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.VariableReference] using the
 * key `"$storeCountAs" + "_count"` (e.g., "countered_count").
 *
 * @property spells Whether to counter spells on the stack
 * @property abilities Whether to counter activated/triggered abilities on the stack
 * @property opponentsOnly If true (default), only counter objects controlled by the
 *   effect source's opponents; if false, counter every matching object on the stack
 * @property storeCountAs Optional pipeline variable name to store the countered entity
 *   IDs under (for downstream `VariableReference("<name>_count")` usage)
 * @property filter Narrows the stack objects countered to those matching it, read at
 *   resolution — "counter all spells with those names" (Grimoire Thief) is
 *   `filter = TargetFilter.SpellOnStack.sharingNameWithLinkedExile()`. Same axis as
 *   [CounterEffect.filter] on the unless-pays `EachOnStack` shape. `null` counters every object
 *   of the selected kinds.
 */
@SerialName("CounterAllOnStack")
@Serializable
data class CounterAllOnStackEffect(
    val spells: Boolean = true,
    val abilities: Boolean = true,
    val opponentsOnly: Boolean = true,
    val storeCountAs: String? = null,
    val filter: TargetFilter? = null
) : Effect {
    override val description: String = buildString {
        append("Counter all ")
        val parts = buildList {
            if (spells) add("spells")
            if (abilities) add("abilities")
        }
        append(parts.joinToString(" and "))
        if (filter != null) append(" matching ${filter.description}")
        if (opponentsOnly) append(" your opponents control")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter?.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

// =============================================================================
// Stack Effects — Ward
// =============================================================================

/**
 * The cost a controller must pay to prevent a ward-triggered counter.
 * Mirrors the structure of [com.wingedsheep.sdk.scripting.KeywordAbility] ward
 * variants so static-granted ward and intrinsic ward share a single cost shape.
 */
@Serializable
sealed interface WardCost : TextReplaceable<WardCost> {
    /** Display string for prompts and oracle text generation. */
    val description: String

    /**
     * The **self-contained verb phrase** for this cost — "pay {2}", "pay 2 life", "discard a card",
     * "sacrifice a Food", "get five poison counters".
     *
     * [description] is deliberately *not* that: for most variants it is only the object phrase
     * ("a card", "a Food"), because each of the three ward renderers supplies the verb itself
     * ("Ward—Discard " + description). That works only while a ward cost is rendered alone. A
     * disjunction ([Choice]) has to render each option *with its own verb* — "discard a card or
     * pay {2}" — so it joins [clause]s instead. Keep the two in sync when adding a variant: the
     * clause is what a player is asked to do, standing on its own, lowercase and unpunctuated.
     */
    val clause: String

    /**
     * Ward with a mana cost — e.g. Ward {1}.
     *
     * When [waterbend] is true the cost is a **Ward—Waterbend** (Avatar: The Last Airbender):
     * the {N} is still a normal mana cost, but while paying it the spell/ability's controller
     * may tap their untapped artifacts and creatures to help — each tapped permanent pays {1}
     * of the generic (a generic-only convoke+improvise, identical to the waterbend additional
     * cost / activated-ability waterbend). The waterbend taps are surfaced and applied through
     * the same machinery as those (`AlternativePaymentChoice.tapForGenericPermanents`).
     */
    @SerialName("WardCost.Mana")
    @Serializable
    data class Mana(val manaCost: String, val waterbend: Boolean = false) : WardCost {
        override val description: String =
            if (waterbend) "Waterbend $manaCost" else manaCost
        override val clause: String =
            if (waterbend) "waterbend $manaCost" else "pay $manaCost"
    }

    /** Ward with a life cost — e.g. Ward—Pay 2 life. */
    @SerialName("WardCost.Life")
    @Serializable
    data class Life(val amount: Int) : WardCost {
        override val description: String = "pay $amount life"
        override val clause: String = description
    }

    /**
     * Ward with a life cost whose amount is a game-state-dependent [DynamicAmount] — e.g.
     * Raubahn, Bull of Ala Mhigo's "Ward—Pay life equal to Raubahn's power"
     * ([com.wingedsheep.sdk.dsl.DynamicAmounts.sourcePower]). The amount is evaluated when the
     * ward triggered ability *resolves* (CR 702.21b), reading the source's power at that time,
     * or its last-known value if the source has left the battlefield (CR 113.7a) — both handled
     * by [com.wingedsheep.sdk.scripting.targets.EffectTarget.Self]'s last-known-information
     * fallback. The fixed-Int [Life] stays the common case; this variant covers only costs that
     * read live game state.
     */
    @SerialName("WardCost.DynamicLife")
    @Serializable
    data class DynamicLife(val amount: DynamicAmount) : WardCost {
        override val description: String = "pay life equal to ${amount.description}"
        override val clause: String = description

        override fun applyTextReplacement(replacer: TextReplacer): WardCost {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount !== amount) copy(amount = newAmount) else this
        }
    }

    /**
     * Ward with a discard cost — e.g. Ward—Discard a card.
     *
     * When [filter] is non-null the discarded card(s) must match it — e.g.
     * Saruman of Many Colors' "Ward—Discard an enchantment, instant, or sorcery card."
     * The filter restricts both the can-pay eligibility check and the cards offered for
     * discard. A null filter means any card.
     */
    @SerialName("WardCost.Discard")
    @Serializable
    data class Discard(
        val count: Int = 1,
        val random: Boolean = false,
        val filter: GameObjectFilter? = null,
    ) : WardCost {
        override val description: String = buildString {
            if (filter != null) {
                if (count == 1) append("a ") else append("$count ")
                append(filter.description)
            } else {
                if (count == 1) append("a card") else append("$count cards")
            }
            if (random) append(" at random")
        }
        override val clause: String = "discard $description"

        override fun applyTextReplacement(replacer: TextReplacer): WardCost {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /** Blight is paid on one creature the payer controls, regardless of the number of counters. */
    @SerialName("WardCost.Blight")
    @Serializable
    data class Blight(val amount: Int) : WardCost {
        init { require(amount > 0) }
        override val description: String = "Blight $amount"
        override val clause: String = "blight $amount"
    }

    /**
     * Ward with a sacrifice cost — e.g. Ward—Sacrifice a Food, or
     * Ward—Sacrifice three nonland permanents (Valgavoth, Terror Eater) via [count].
     */
    @SerialName("WardCost.Sacrifice")
    @Serializable
    data class Sacrifice(val filter: GameObjectFilter, val count: Int = 1) : WardCost {
        override val description: String =
            if (count == 1) "a ${filter.description}" else "$count ${filter.description}s"
        override val clause: String = "sacrifice $description"

        override fun applyTextReplacement(replacer: TextReplacer): WardCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Ward with a cost paid in **counters placed on the paying player** (CR 122.1 — a counter is a
     * marker placed on an object *or player*) — "Ward—Get five poison counters." (The Serpent
     * Society). [counterType] is the kind placed (`CounterType.POISON`, `CounterType.ENERGY`, …).
     *
     * Unlike every other ward cost this one has no affordability precondition: a player can always
     * get counters, so the payment is a plain yes/no and can never be "unpayable" the way an empty
     * hand or an empty board makes a discard or sacrifice unpayable. That asymmetry is exactly why
     * it is its own variant rather than a re-skin of [Life] — the payer is *receiving* a marker,
     * not spending a resource they must already hold.
     *
     * "Always payable" is an assumption, not a proof: it holds because nothing grants a *player*
     * `CANT_RECEIVE_COUNTERS` today. A Melira / Solemnity-shaped card would make the counter
     * placement a silent no-op and the ward would then be paid for free — revisit the can-pay
     * branch in `WardCounterEffectExecutor` if one ever lands.
     */
    @SerialName("WardCost.PlayerCounters")
    @Serializable
    data class PlayerCounters(val counterType: CounterType, val amount: Int) : WardCost {
        override val description: String =
            if (amount == 1) "a ${counterType.printed} counter" else "${numberToWord(amount)} ${counterType.printed} counters"
        override val clause: String = "get $description"
    }

    /**
     * Ward—Collect evidence N (CR 701.59) — e.g. Axebane Ferox's "Ward—Collect evidence 4."
     *
     * The payment is the ordinary keyword action: exile any number of cards from your graveyard
     * with total mana value [amount] or greater. Because the constraint is a **sum** and not a
     * count, this is not expressible as a [Sacrifice]-style counted selection; the engine routes it
     * through the same `CollectEvidenceResolver` every other collect-evidence context uses, so the
     * reachability gate, the legal-selection rule and the exile can't drift from the activated-cost
     * and cast-cost forms.
     *
     * CR 701.59b fails closed here as everywhere else: a controller whose graveyard cannot reach
     * [amount] *can't choose to collect evidence*, so the spell or ability is countered without a
     * prompt rather than offering a payment they'd have to refuse.
     *
     * This is an **unlinked** cost — nothing on the card asks "was evidence collected", so it
     * stamps no `ChoiceSlot` (the linkage of CR 701.59c belongs only to the optional cast-cost
     * shape, `card { collectEvidence(n) }`).
     */
    @SerialName("WardCost.CollectEvidence")
    @Serializable
    data class CollectEvidence(val amount: Int) : WardCost {
        override val description: String = "collect evidence $amount"
        override val clause: String = description
    }

    /**
     * A ward cost made of two or more component costs that must *all* be paid — e.g.
     * "Ward—{2}, Pay 2 life." (Gisa, the Hellraiser). The components are paid one at a time
     * in order; declining or being unable to pay any one component counters the spell or
     * ability (CR 702.21a — a single ward cost whose payment is composed of multiple parts).
     *
     * Nesting another [Composite] inside [parts] is not supported (and not needed by any
     * printed card); keep [parts] a flat list of atomic ward costs.
     */
    @SerialName("WardCost.Composite")
    @Serializable
    data class Composite(val parts: List<WardCost>) : WardCost {
        override val description: String = parts.joinToString(", ") { it.description }
        override val clause: String = parts.joinToString(", ") { it.clause }

        override fun applyTextReplacement(replacer: TextReplacer): WardCost {
            val newParts = parts.applyTextReplacement(replacer)
            return if (newParts !== parts) copy(parts = newParts) else this
        }
    }

    /**
     * A ward cost that is a **disjunction**: the paying player picks exactly *one* of [options] and
     * pays it — "Ward—Discard a card or pay {2}." (Titania, Rugged Rumbler). The OR to
     * [Composite]'s AND; the two are the only two ways a printed ward cost combines sub-costs, and
     * keeping them as sibling variants is what stops "or" from being smuggled in as an
     * ad-hoc third state on [Composite].
     *
     * Modelled on [com.wingedsheep.sdk.scripting.AdditionalCost.Choice] / `PayCost.Choice`, the
     * cost-vs-cost shape the other two cost vocabularies already use: options are themselves
     * fully-formed costs of the same vocabulary, only options the payer can actually pay are
     * offered, and declining is always available (declining a ward cost counters the spell or
     * ability, CR 702.21a). A mana option is just a [Mana] in the list — unlike
     * `AdditionalCost.OrPay`, where the mana leg has to fold into the spell's own mana cost at
     * cast time, a ward cost is paid on its own as the ward trigger resolves, so no leg is special.
     *
     * Nesting another [Choice] inside [options] is not supported (and not needed by any printed
     * card); keep [options] a flat list. A [Composite] option *is* supported — "or" over an
     * all-of group would be its natural use — and pays its parts in order.
     */
    @SerialName("WardCost.Choice")
    @Serializable
    data class Choice(val options: List<WardCost>) : WardCost {
        override val clause: String = options.joinToString(" or ") { it.clause }
        override val description: String = clause

        override fun applyTextReplacement(replacer: TextReplacer): WardCost {
            val newOptions = options.applyTextReplacement(replacer)
            return if (newOptions !== options) copy(options = newOptions) else this
        }
    }
}

/**
 * Counter the spell or ability that targeted this permanent unless its controller pays
 * the ward cost. Used by ward triggered abilities. The targeting source is identified
 * via context.targetingSourceEntityId (set by BecomesTargetEvent).
 *
 * Ward {1}        → WardCounterEffect(WardCost.Mana("{1}"))
 * Ward—Pay 2 life → WardCounterEffect(WardCost.Life(2))
 */
@SerialName("WardCounter")
@Serializable
data class WardCounterEffect(
    val cost: WardCost
) : Effect {
    override val description: String = "Counter it unless its controller ${wardPaymentVerbPhrase(cost)}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCost = cost.applyTextReplacement(replacer)
        return if (newCost !== cost) copy(cost = newCost) else this
    }
}

/**
 * The ward payment as a **third-person** verb phrase — "pays {2}", "discards a card" — for
 * [WardCounterEffect.description], whose subject is "its controller".
 *
 * Deliberately not [WardCost.clause]: that one is the bare imperative ("pay {2}") because it labels
 * an option in the payment picker. A [WardCost.Choice] joins these conjugated phrases rather than
 * its clauses, so a disjunction reads "…unless its controller discards a card or pays {2}" like
 * every other branch, instead of "…unless its controller discard a card or pay {2}".
 */
private fun wardPaymentVerbPhrase(cost: WardCost): String = when (cost) {
    is WardCost.Mana ->
        if (cost.waterbend) {
            "pays ${cost.manaCost} (they may tap artifacts and creatures to help; each pays for {1})"
        } else {
            "pays ${cost.manaCost}"
        }
    is WardCost.Life -> "pays ${cost.amount} life"
    is WardCost.DynamicLife -> "pays life equal to ${cost.amount.description}"
    is WardCost.Discard -> "discards ${cost.description}"
    is WardCost.Blight -> "blights ${cost.amount}"
    is WardCost.Sacrifice -> "sacrifices ${cost.description}"
    is WardCost.CollectEvidence ->
        "exiles cards with total mana value ${cost.amount} or greater from their graveyard"
    is WardCost.PlayerCounters -> "gets ${cost.description}"
    is WardCost.Choice -> cost.options.joinToString(" or ") { wardPaymentVerbPhrase(it) }
    is WardCost.Composite -> "pays ${cost.description}"
}

// =============================================================================
// Stack Effects — Other
// =============================================================================

/**
 * Change the target of a spell that has exactly one target, and that target is a creature,
 * to another creature.
 * "If target spell has only one target and that target is a creature, change that spell's target to another creature."
 *
 * When [targetMustBeSource] is true, the spell's target must be the source of this effect
 * (e.g., Quicksilver Dragon: "If target spell has only one target and that target is this creature").
 */
@SerialName("ChangeSpellTarget")
@Serializable
data class ChangeSpellTargetEffect(
    val targetMustBeSource: Boolean = false
) : Effect {
    override val description: String = if (targetMustBeSource) {
        "Change target spell's target if it targets this creature"
    } else {
        "Change target spell's target to another creature"
    }
}

/** How many of a spell's or ability's targets a [ChangeTargetEffect] changes. */
@Serializable
enum class ChangedTargets {
    /**
     * One target: the only one of a spell or ability "with a single target", or — with a fixed
     * [ChangeTargetEffect.newTarget] — "a target" of one that may have several (CR 115.7b).
     */
    ONE,

    /**
     * Every target, all to the same new object, or none of them when that object isn't a legal
     * target for each (CR 115.7a). This is "change the target of target spell that targets only …"
     * (Muck Drubb, Torchling), where one creature may fill several instances of the word "target".
     */
    ALL,
}

/**
 * Change the target of target spell or ability with a single target.
 * "Change the target of target spell or ability with a single target."
 *
 * Unlike ChangeSpellTargetEffect which only redirects creature targets to other creatures,
 * this effect works on any target type (creature, player, etc.) and can target
 * both spells and abilities on the stack.
 *
 * The spell or ability must have exactly one target. If it has zero or multiple targets,
 * the effect does nothing — unless [changes] is [ChangedTargets.ALL], which moves every target.
 */
@SerialName("ChangeTarget")
@Serializable
data class ChangeTargetEffect(
    /**
     * Restrict the *new* target to a player — Reflecting Mirror's "the new target must be a
     * player". Default false keeps Willbender's unrestricted redirect, which may point the spell
     * at anything its own requirement allows.
     */
    val newTargetMustBePlayer: Boolean = false,
    /**
     * Only redirect when the spell's current single target is this effect's controller — Reflecting
     * Mirror's "if that target is you". Default false: Willbender redirects whatever it targets.
     */
    val onlyIfCurrentTargetIsController: Boolean = false,
    /**
     * The object the target is changed *to* — "change the target of target spell … to this
     * creature" (Hydroelectric Specimen, Spellskite). Null (the default) lets the controller choose
     * among the spell's legal new targets. When set there is no choice of new target: a target
     * changes only if [newTarget] is a legal target for that slot, judged from the spell's
     * controller (CR 115.7a — a target can be changed only to another legal target; otherwise it is
     * unchanged). This form also reads "change *a* target …": on a spell or ability with several
     * targets, one of the slots [newTarget] could legally fill changes, and the controller picks
     * which when there is more than one (Spellskite). "With a single target" wordings (Hydroelectric
     * Specimen) say so with `withSingleTarget()` on the targeting filter.
     */
    val newTarget: EffectTarget? = null,
    /**
     * The spell or ability whose target changes. The default, [EffectTarget.ContextTarget] `(0)`, is
     * "target spell or ability" — the effect's own first target. [EffectTarget.TriggeringEntity]
     * redirects the spell a cast trigger fired on, which is never targeted: "Whenever an opponent
     * casts a spell, if it has a single target, change the target to enchanted creature if able"
     * (Captured by the Consulate — pair it with `interveningIf = Conditions.TriggeringSpellHasSingleTarget`).
     * Mirrors [ChangeTriggeringObjectTargetsEffect.spell], the all-targets sibling.
     */
    val spell: EffectTarget = EffectTarget.ContextTarget(0),
    /**
     * Whether one target changes or all of them do. [ChangedTargets.ALL] belongs with a
     * `targetsOnly(…)` targeting filter, whose spell can name its one object several times.
     */
    val changes: ChangedTargets = ChangedTargets.ONE,
    /**
     * "The new target must be a creature" (Silver Wyvern): the new target must be a permanent on the
     * battlefield matching this filter, on top of being legal for the spell or ability itself.
     */
    val newTargetFilter: GameObjectFilter? = null,
) : Effect {
    override val description: String = buildString {
        val spellText = if (spell == EffectTarget.ContextTarget(0)) "target spell or ability" else spell.description
        if (changes == ChangedTargets.ALL) append("Change the target of $spellText")
        else if (newTarget != null) append("Change a target of $spellText")
        else append("Change the target of $spellText with a single target")
        if (onlyIfCurrentTargetIsController) append(" if that target is you")
        if (newTarget != null) append(" to ${newTarget.description}")
        if (newTargetMustBePlayer) append(". The new target must be a player")
        if (newTargetFilter != null) append(". The new target must be a ${newTargetFilter.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val replaced = newTargetFilter?.applyTextReplacement(replacer)
        return if (replaced === newTargetFilter) this else copy(newTargetFilter = replaced)
    }
}

/**
 * Reselect the target of [spell] at random. By default that is the triggering spell or ability, and
 * only "if it has a single target" (Grip of Chaos): with zero or several targets it does nothing.
 *
 * @property everyTarget Reselect each instance of the word "target" separately, however many the
 *   spell has ("reselect the targets at random", Chef's Kiss). An instance with no eligible
 *   replacement keeps its target. Spells only.
 * @property excluding The new targets can't be this player or a permanent they control. Read only
 *   with [everyTarget].
 */
@SerialName("ReselectTargetRandomly")
@Serializable
data class ReselectTargetRandomlyEffect(
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val spell: EffectTarget = EffectTarget.TriggeringEntity,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val everyTarget: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val excluding: Player? = null,
) : Effect {
    init {
        require(excluding == null || everyTarget) { "excluding applies only with everyTarget" }
    }

    override val description: String = if (!everyTarget) "Reselect its target at random"
        else "Reselect the targets of ${spell.description} at random" +
            excluding?.let { ". The new targets can't be ${it.description} or a permanent that player controls" }.orEmpty()

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSpell = spell.applyTextReplacement(replacer)
        return if (newSpell !== spell) copy(spell = newSpell) else this
    }
}

/**
 * Selects which player may change a spell/ability's targets via [ChangeTriggeringObjectTargetsEffect].
 */
@Serializable
sealed interface RetargetChooser {
    /** The controller of the effect changes the targets (e.g., "you may change the target"). */
    @SerialName("RetargetChooser.Controller")
    @Serializable
    data object Controller : RetargetChooser

    /**
     * The owner of the single card in pipeline collection [collectionName] changes the targets —
     * e.g. the card left after `FilterCollection(GreatestManaValue)` over each player's revealed
     * top card (Psychic Battle). If the collection does not hold exactly one card (empty, or a tie
     * left several), there is no chooser and the retarget is skipped.
     */
    @SerialName("RetargetChooser.OwnerOfStored")
    @Serializable
    data class OwnerOfStored(val collectionName: String) : RetargetChooser
}

/**
 * The player named by [chooser] may change the target or targets of [spell]. Defaults to the
 * triggering spell or ability (`context.triggeringEntityId`) — resolve from a trigger that fires on
 * it (e.g. [com.wingedsheep.sdk.scripting.EventPattern.TargetsChosenEvent]) — and takes an
 * [EffectTarget.ContextTarget] for the spell-that-was-targeted wording ("you may choose new targets
 * for target instant or sorcery spell", Wild Ricochet). The chooser may change all, some, or none of
 * the targets; new targets must be legal for the original spell/ability judged from *its*
 * controller's perspective (CR: same number, no illegal target, no target chosen twice).
 *
 * This is the *all*-targets retarget. [ChangeTargetEffect] is the narrow sibling that swaps a single
 * target and no-ops on a spell with more than one, so a card that says "targets" plural wants this
 * one even when it names its spell as a target rather than inheriting it from a trigger.
 *
 * The non-random, player-chosen counterpart of [ReselectTargetRandomlyEffect]. When [chooser] is a
 * [RetargetChooser.OwnerOfStored] that resolves to no player, the effect does nothing.
 */
@SerialName("ChangeTriggeringObjectTargets")
@Serializable
data class ChangeTriggeringObjectTargetsEffect(
    val chooser: RetargetChooser = RetargetChooser.Controller,
    val spell: EffectTarget = EffectTarget.TriggeringEntity,
    /** "Change the targets" requires a different legal choice for every slot, or no change. */
    val allOrNone: Boolean = false
) : Effect {
    override val description: String = "${
        when (chooser) {
            is RetargetChooser.Controller -> "You"
            is RetargetChooser.OwnerOfStored -> "The chosen player"
        }
    } may change ${if (allOrNone) "all the targets" else "the target or targets"} of ${
        if (spell == EffectTarget.TriggeringEntity) "the triggering spell or ability"
        else spell.description
    }"
}

/**
 * Create copies of a spell on the stack (Storm mechanic).
 * "Copy it for each spell cast before it this turn. You may choose new targets for the copies."
 *
 * When resolved, creates [copyCount] copies of the spell on the stack. Each copy has the same
 * effect as the original. If the spell has targets, the controller may choose new targets for
 * each copy.
 *
 * @property copyCount Number of copies to create
 * @property spellEffect The effect of the original spell to copy; null for a permanent spell, whose
 *   copies resolve into token permanents (CR 707.10f) rather than through an effect. An Aura spell's
 *   enchant target is one of its [spellTargetRequirements], so each copy may choose a new host.
 * @property spellTargetRequirements Target requirements from the original spell (empty if untargeted)
 * @property spellName Name of the original spell for display
 */
@SerialName("StormCopy")
@Serializable
data class StormCopyEffect(
    val copyCount: Int,
    val spellEffect: Effect?,
    val spellTargetRequirements: List<TargetRequirement> = emptyList(),
    val spellName: String
) : Effect {
    override val description: String = "Copy $spellName $copyCount time(s)"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newReqs = spellTargetRequirements.applyTextReplacement(replacer)
        val newSpellEffect = spellEffect?.applyTextReplacement(replacer)
        return if (newSpellEffect !== spellEffect || newReqs !== spellTargetRequirements) copy(spellEffect = newSpellEffect, spellTargetRequirements = newReqs) else this
    }
}

/**
 * Copy target instant or sorcery spell on the stack.
 * "Copy target instant or sorcery spell. You may choose new targets for the copy."
 *
 * When resolved, reads the targeted spell's effect and target requirements from the stack,
 * then creates a copy. If the original spell has targets, the controller may choose new
 * targets for the copy.
 *
 * @property target The effect target referencing the spell to copy (typically ContextTarget(0))
 */
/**
 * Grant a keyword to a spell or ability on the stack.
 * Used for cards like Spinerock Tyrant: "those spells gain wither" — the granted
 * keyword applies for damage/source checks while the spell resolves, then disappears with the spell.
 *
 * A permanent spell's grant carries through to the permanent the spell becomes (CR 400.7a), for
 * [duration]: Tyvar Kell's emblem — "Whenever you cast an Elf spell, it gains haste until end of
 * turn" — is `duration = Duration.EndOfTurn`. The keyword is frozen onto the stack object and
 * granted as the permanent enters, so a spell that's countered or otherwise never resolves carries
 * nothing into its next zone (CR 400.7).
 *
 * @property keyword The keyword to grant (enum name)
 * @property target The effect target referencing the spell on the stack
 *                  (typically [EffectTarget.TriggeringEntity] or [EffectTarget.ContextTarget])
 * @property duration How long the permanent a permanent spell becomes keeps [keyword]; an
 *                  instant or sorcery has no permanent, so its grant simply ends with the spell.
 */
@SerialName("GrantKeywordToSpell")
@Serializable
data class GrantKeywordToSpellEffect(
    val keyword: String,
    val target: EffectTarget = EffectTarget.TriggeringEntity,
    val duration: Duration = Duration.Permanent,
) : Effect {
    constructor(keyword: Keyword, target: EffectTarget = EffectTarget.TriggeringEntity, duration: Duration = Duration.Permanent) :
        this(keyword.name, target, duration)

    override val description: String =
        com.wingedsheep.sdk.scripting.util.describeKeywordGrant(target.description, keyword) +
            (duration.description.takeIf { it.isNotEmpty() }?.let { " $it" } ?: "")

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newKeyword = replaceKeywordText(keyword, replacer)
        return if (newKeyword != keyword) copy(keyword = newKeyword) else this
    }
}

/**
 * "Target spell can't be countered." (Vexing Shusher's `{R/G}` ability.) A one-shot effect on a
 * spell already on the stack: from now until that stack object leaves the stack, every attempt to
 * counter it does nothing.
 *
 * The protection belongs to the stack object, not the card (CR 400.7): a spell that is returned to
 * hand, exiled or resolves takes nothing with it, so recasting the same card makes it counterable
 * again. A copy of the spell is a new object and isn't protected (copiable values don't include
 * effects that act on the original). A [target] that is no longer a spell on the stack is a no-op.
 *
 * Neighbours: [GrantSpellsCantBeCounteredEffect] is player-scoped — every matching spell a player
 * casts, for a duration — and [GrantNextSpellRiderEffect] with `ManaSpellRider.MakesSpellUncounterable`
 * waits for the *next* cast. Neither names a spell that is already on the stack, which is the axis
 * this effect is.
 *
 * @property target The spell on the stack (typically [EffectTarget.ContextTarget] over a
 *   `TargetSpell` requirement, or [EffectTarget.TriggeringEntity] in a cast trigger).
 */
@SerialName("MakeSpellUncounterable")
@Serializable
data class MakeSpellUncounterableEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
) : Effect {
    override val description: String =
        when (target) {
            is EffectTarget.ContextTarget -> "Target spell"
            EffectTarget.TriggeringEntity -> "That spell"
            else -> target.description.replaceFirstChar { it.uppercase() }
        } + " can't be countered"
}

@SerialName("CopyTargetSpell")
@Serializable
data class CopyTargetSpellEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    /**
     * Keywords (by enum name) granted to the copy on the stack while it remains a spell.
     * Each granted keyword is treated as if the spell itself had it for damage and
     * source-keyword checks (e.g., wither, lifelink). Empty by default.
     */
    val keywordsForCopy: List<String> = emptyList(),
    /**
     * When true, the Legendary supertype is removed from the copy's type line so the resulting
     * token is not legendary (e.g., Jackal, Genius Geneticist's "except the copy isn't legendary").
     * Applied to every copy regardless of which path (no-target, modal-with-targets, single-target
     * permanent or non-permanent) the executor takes.
     */
    val removeLegendary: Boolean = false,
    /**
     * Keywords granted to the *token* the copy resolves into, when the copied spell is a permanent
     * spell (CR 707.10f — a copy of a permanent spell becomes a token as it resolves). Unlike
     * [keywordsForCopy] (which lasts only while the copy is a spell on the stack), these are baked
     * onto the resulting permanent for its whole life on the battlefield. Used for "the copy gains
     * haste" riders (Choreographed Sparks). Empty by default; ignored for non-permanent copies.
     */
    val addedTokenKeywords: Set<Keyword> = emptySet(),
    /**
     * If set, register a delayed trigger to sacrifice the token the copy resolves into at the
     * beginning of this step (the spell-copy sibling of
     * [CreateTokenCopyOfTargetEffect.sacrificeAtStep]). Models "the copy gains '… sacrifice this
     * token.'" (Choreographed Sparks). Ignored for non-permanent copies.
     */
    val sacrificeTokenAtStep: Step? = null,
    /**
     * When [sacrificeTokenAtStep] is set, gate the delayed sacrifice trigger to fire only on the
     * copy controller's turn — i.e. "at the beginning of *your* next end step" rather than the very
     * next end step of any player. Mirrors [CreateTokenCopyOfTargetEffect.sacrificeOnlyOnControllersTurn].
     */
    val sacrificeTokenOnlyOnControllersTurn: Boolean = false,
    /**
     * How many copies to create (CR 707.10 — each is an independent copy, and the controller may
     * choose new targets for each one separately). Defaults to a single copy. Pass a [DynamicAmount]
     * for "copy it for each …" clauses whose count is only known at resolution — Thousand-Year Storm
     * copies the triggering spell once per other instant or sorcery cast before it this turn. A
     * count of zero or less makes no copies at all.
     */
    val copies: DynamicAmount = DynamicAmount.Fixed(1),
    /** Copiable characteristic exceptions, applied before the copy is put on the stack. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions = com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
    /**
     * The starting loyalty of the token the copy resolves into, replacing the printed one, when the
     * copied spell is a planeswalker spell (CR 707.10f). Read against the copied spell's X, so
     * [DynamicAmount.XValue] is "has starting loyalty X" — the rider casualty X puts on its copy
     * (Ob Nixilis, the Adversary). Null keeps the printed loyalty; ignored for non-permanent copies.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val tokenStartingLoyalty: DynamicAmount? = null,
    /**
     * Whether the copier may choose new targets for each copy (CR 707.10c — only when the effect
     * says so). False is the plain "copy that spell": every copy keeps the original's targets and
     * modes verbatim with no decision (CR 707.10), as Reflections of Littjara words it.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val mayChooseNewTargets: Boolean = true,
    /**
     * Who copies — the player who controls every copy and who may choose its new targets (CR
     * 707.10). [Player.You] is "copy target spell"; Meletis Charlatan's "**the controller of target
     * instant or sorcery spell** copies it. That player may choose new targets for the copy." is
     * `Player.ControllerOf("target spell")`, which reads the targeted spell's controller. A
     * copy-count replacement ("if you would copy a spell", Twinning Staff) is checked for this player.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val copier: Player = Player.You,
    /**
     * Pipeline collection the copies are stored under, for a later step to act on them. Needs
     * `mayChooseNewTargets = false`: only copies made without a decision are recorded, so an extra copy
     * a replacement adds with its own "you may choose new targets" (Twinning Staff) is left out.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val storeCopiesAs: String? = null
) : Effect {
    init {
        require(storeCopiesAs == null || !mayChooseNewTargets) { "storeCopiesAs needs mayChooseNewTargets = false" }
    }

    override val description: String = run {
        // "that spell" when the copied spell is the trigger's own ("copy it"), not a chosen target.
        val spell = if (target == EffectTarget.TriggeringEntity) "that spell" else "target spell"
        val main = if (copier != Player.You) {
            val who = if (copier is Player.ControllerOf) "The controller of $spell" else copier.description.replaceFirstChar { it.uppercase() }
            if (copies == DynamicAmount.Fixed(1)) "$who copies it" else "$who copies it ${copies.description} times"
        } else if (copies == DynamicAmount.Fixed(1)) "Copy $spell"
            else "Copy $spell ${copies.description} times"
        val clauses = exceptions.clauses()
        if (clauses.isEmpty()) main else "$main except ${clauses.joinToString(" and ")}"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val rewritten = exceptions.applyTextReplacement(replacer)
        val newCopies = copies.applyTextReplacement(replacer)
        val newKeywordsForCopy = keywordsForCopy.map { replaceKeywordText(it, replacer) }
        val newTokenKeywords = addedTokenKeywords.replaceWords(replacer)
        val newTokenStartingLoyalty = tokenStartingLoyalty?.applyTextReplacement(replacer)
        return if (rewritten === exceptions && newCopies === copies && newKeywordsForCopy == keywordsForCopy &&
            newTokenStartingLoyalty === tokenStartingLoyalty && newTokenKeywords === addedTokenKeywords) this
        else copy(exceptions = rewritten, copies = newCopies, keywordsForCopy = newKeywordsForCopy,
            tokenStartingLoyalty = newTokenStartingLoyalty, addedTokenKeywords = newTokenKeywords)
    }

}

/** How many of a [CopyForOtherPossibleTargetsEffect]'s candidates get a copy. */
@Serializable
enum class PossibleTargetCopies {
    /** One copy for each candidate (CR 707.10d — Zada, Mirrorwing Dragon, Agrus Kos). */
    EACH,
    /** The copier chooses one candidate; one copy targets it (Beamsplitter Mage). */
    ONE_CHOSEN
}

/**
 * Copy a spell or ability once **for each other object it could target** (CR 707.10d), auto-assigning
 * every copy a distinct one of those objects as its target — or, with [selection] `ONE_CHOSEN`, once
 * for the one such object the copier chooses. Models the Zada family:
 *
 *  - Zada, Hedron Grinder — "copy it for each other creature you control that the spell could target"
 *  - Mirrorwing Dragon — "that player copies that spell for each other creature they control that
 *    the spell could target"
 *  - Agrus Kos, Eternal Soldier — "copy that ability for each other creature you control that ability
 *    could target"
 *
 * This is the 707.10d shape, not the 707.10c one: **no retarget decision is involved**. The copier
 * only chooses the order several copies go on the stack in, or `ONE_CHOSEN`'s candidate. Contrast
 * [CopyTargetSpellEffect] with a `copies` count, which makes N copies and pauses so the controller
 * *may choose* new targets for each — here both the number of copies and each copy's target fall out
 * of the board.
 *
 * [target] may be an instant/sorcery spell or an activated/triggered ability on the stack; the engine
 * dispatches on what it finds there. The candidate set is every object matching [candidates] that is a
 * legal target for **every** instance of the word "target" on the copied object (707.10d: "if that
 * player or object isn't a legal target for each instance of the word *target*, a copy isn't created
 * for that player or object"), minus the objects it already targets — the "each **other** …" in the
 * card text. Each copy has as many targets as the original, all of them its object, and a modal
 * original keeps its chosen modes (700.2g). An "up to one target" the original left out stays left
 * out, and isn't an instance a candidate has to be legal for (707.10).
 *
 * [copier] controls every copy and is the reference player for [candidates]. [targetingPlayer]
 * can independently specify whose targeting restrictions to check when determining the set of
 * legal alternatives. "You copy" (Zada, Agrus Kos — whose rulings give Agrus's
 * controller the copies "no matter which player controlled the original ability") is [Player.You];
 * Mirrorwing Dragon's "**that player** copies … each other creature **they** control" watches every
 * seat and is [Player.TriggeringPlayer], the caster. Either way `GameObjectFilter.Creature.youControl()`
 * reads as "creature the copier controls".
 *
 * [selection] says how many of the candidates get a copy. [PossibleTargetCopies.EACH] is the Zada
 * family above; [PossibleTargetCopies.ONE_CHOSEN] is Beamsplitter Mage's "choose one of those
 * creatures. Copy that spell. The copy targets the chosen creature." — the copier picks one candidate
 * (no prompt when there is only one) and gets a single copy aimed at it.
 *
 * [collection] narrows the candidates to the objects in a named pipeline collection — CR 707.10e, "copy a
 * spell or ability and specify a new target for the copy". Frontline Heroism's "create a 1/1 red
 * Soldier creature token with haste, then copy that spell. The copy targets that token." is
 * `collection = CREATED_TOKENS` with `ONE_CHOSEN` after the `CreateToken`: no copy when the token isn't a
 * legal target for every instance of "target", and when a doubler made two tokens the copier chooses
 * one of them (the rule's own example — the copy never targets both).
 *
 * An object flagged "can't be copied" yields no copies.
 *
 * @property target The spell or ability to copy — [EffectTarget.TriggeringEntity] for "copy that
 *   spell", [EffectTarget.TargetingSource] for "copy that ability" in a becomes-the-target trigger.
 * @property candidates Which objects the copies are aimed at, one copy each.
 * @property copier Who copies: controls the copies, and the reference player for [candidates].
 * @property selection Every candidate gets a copy, or only the one the copier chooses.
 * @property collection When set, only objects in this pipeline collection are candidates (707.10e's
 *   specified new target — e.g. `CREATED_TOKENS`); `null` is every object on the board.
 */
@SerialName("CopyForOtherPossibleTargets")
@Serializable
data class CopyForOtherPossibleTargetsEffect(
    val target: EffectTarget = EffectTarget.TriggeringEntity,
    val candidates: GameObjectFilter,
    val copier: Player = Player.You,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val selection: PossibleTargetCopies = PossibleTargetCopies.EACH,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val collection: String? = null,
    val includePlayers: Boolean = false,
    /** Limit legal targets to this player and their permanents. Skip the original target's controller. */
    val otherDefender: EffectTarget? = null,
    /** Store the legal alternatives for a selection or payment before making copies. */
    val storeCandidatesAs: String? = null,
    val differentController: Boolean = false,
    /** Whose targeting permissions determine which copies are made. Defaults to [copier]. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val targetingPlayer: Player? = null,
) : Effect {
    override val description: String = buildString {
        if (storeCandidatesAs != null) {
            append("Find other ${candidates.description} that spell could target")
            return@buildString
        }
        if (collection != null && selection == PossibleTargetCopies.EACH) {
            append("Copy that spell for each chosen target")
            return@buildString
        }
        if (otherDefender != null) {
            append("Choose that player or a permanent they control as the target of a copy")
            return@buildString
        }
        if (includePlayers) {
            append("Copy that spell or ability for each other ${candidates.description} or player it could target")
            return@buildString
        }
        if (collection != null) {
            val copied = if (target == EffectTarget.TargetingSource) "that ability" else "that spell"
            val chosen = if (collection == CREATED_TOKENS) "that token" else "one of those objects"
            append(if (copier != Player.You) "${copier.description.replaceFirstChar { it.uppercase() }} copies " else "Copy ")
            append("$copied. The copy targets $chosen")
            return@buildString
        }
        // [candidates] reads "you" as the copier, so another copier is "they".
        val phrase = TargetFilter(candidates).targetPhrase()
        val candidateText = if (copier == Player.You) phrase else phrase.replace("you control", "they control")
        val copied = if (target == EffectTarget.TargetingSource) "that ability" else "that spell"
        if (selection == PossibleTargetCopies.ONE_CHOSEN) {
            append("Choose another $candidateText $copied could target. ")
            append(if (copier != Player.You) "${copier.description.replaceFirstChar { it.uppercase() }} copies " else "Copy ")
            append(copied)
            append(". The copy targets the chosen one")
            return@buildString
        }
        if (copier != Player.You) append("${copier.description.replaceFirstChar { it.uppercase() }} copies ")
        else append("Copy ")
        append(copied)
        append(" for each other $candidateText it could target")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(candidates = candidates.applyTextReplacement(replacer))
}

/**
 * Copy each spell targeted by this effect (CR 707.10). One copy is created per
 * targeted spell on the stack; for each copy the controller may choose new targets.
 *
 * Models "Copy any number of target instant and/or sorcery spells. You may choose new
 * targets for the copies." (Display of Power). Unlike [CopyTargetSpellEffect], which
 * copies a single referenced target, this reads **every** spell target chosen for the
 * spell/ability (all [com.wingedsheep.sdk.scripting.targets.ChosenTarget.Spell] entries in
 * the resolution context) and copies them in turn, pausing per copy that has targets so
 * the controller can retarget it.
 *
 * Spells flagged "can't be copied" are skipped (no copy is created for them).
 */
@SerialName("CopyEachTargetSpell")
@Serializable
data class CopyEachTargetSpellEffect(
    /** Keywords (by enum name) granted to each copy while it remains a spell on the stack. */
    val keywordsForCopy: List<String> = emptyList(),
    /** When true, the Legendary supertype is stripped from each resulting copy (CR 707.10f). */
    val removeLegendary: Boolean = false
) : Effect {
    override val description: String = "Copy each target spell"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newKeywordsForCopy = keywordsForCopy.map { replaceKeywordText(it, replacer) }
        return if (newKeywordsForCopy != keywordsForCopy) copy(keywordsForCopy = newKeywordsForCopy) else this
    }
}

/**
 * Copy target triggered ability on the stack.
 * "Copy target triggered ability. You may choose new targets for the copy."
 *
 * When resolved, reads the targeted triggered ability's effect and targets from the stack,
 * clones its TriggeredAbilityOnStackComponent onto a new entity, and pushes it onto the stack.
 * If the original ability has targets, the controller may choose new targets for the copy.
 *
 * @property target The effect target referencing the triggered ability to copy (typically ContextTarget(0))
 */
@SerialName("CopyTargetTriggeredAbility")
@Serializable
data class CopyTargetTriggeredAbilityEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "Copy target triggered ability"
}

/**
 * Copy target spell **or** ability on the stack, dispatching at resolution on the chosen
 * object's kind: an instant/sorcery spell copies via the spell-copy path; an activated or
 * triggered ability copies its ability-on-stack component. You may choose new targets for the
 * copy (CR 707.10c). Generalizes [CopyTargetSpellEffect] and [CopyTargetTriggeredAbilityEffect]
 * into the single "copy target spell or ability" clause (Return the Favor; the Fork/Twincast
 * family extended to abilities). The target requirement decides which stack-object kinds are
 * legal (e.g. [com.wingedsheep.sdk.dsl.Targets.InstantSorcerySpellOrAbility]); this effect copies
 * whichever one the player chose.
 *
 * [copies] is the number of copies to create (CR 707.10 — each is an independent instance created
 * on the stack). It defaults to a single copy (Return the Favor); a [DynamicAmount] such as
 * [DynamicAmount.XValue] models "copy … X times" (Gogo, Master of Mimicry: "{X}{X}, {T}: Copy
 * target activated or triggered ability you control X times"). When more than one copy is made and
 * the source ability has targets, the controller may choose new targets independently for every
 * copy. [copies] > 1 is honored on both branches — spells and abilities alike.
 *
 * @property target The effect target referencing the spell or ability to copy (typically ContextTarget(0))
 * @property copies How many copies to create (defaults to a single copy)
 */
@SerialName("CopyTargetSpellOrAbility")
@Serializable
data class CopyTargetSpellOrAbilityEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val copies: DynamicAmount = DynamicAmount.Fixed(1)
) : Effect {
    override val description: String =
        if (copies == DynamicAmount.Fixed(1)) "Copy target spell or ability"
        else "Copy target spell or ability ${copies.description} times"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCopies = copies.applyTextReplacement(replacer)
        return if (newCopies === copies) this else copy(copies = newCopies)
    }
}

/**
 * When you next cast a spell matching [spellFilter] this turn, copy that spell.
 * You may choose new targets for the copies.
 *
 * Creates a pending spell copy entry on the game state. When the controller next casts
 * a spell matching [spellFilter] this turn, the engine creates [copies] copies of it.
 * Used by Howl of the Horde and similar effects.
 *
 * @property copies Number of copies to create when the next spell is cast
 * @property spellFilter Which spell to wait for (defaults to instant or sorcery)
 */
@SerialName("CopyNextSpellCast")
@Serializable
data class CopyNextSpellCastEffect(
    val copies: Int = 1,
    val spellFilter: GameObjectFilter = GameObjectFilter.InstantOrSorcery
) : Effect {
    override val description: String = if (copies == 1) {
        "When you next cast a ${spellFilter.description} spell this turn, copy that spell"
    } else {
        "When you next cast a ${spellFilter.description} spell this turn, copy that spell $copies times"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(spellFilter = spellFilter.applyTextReplacement(replacer))
}

/**
 * Until end of turn, whenever you cast a spell matching [spellFilter], copy it.
 * You may choose new targets for the copies.
 *
 * Creates a persistent pending spell copy entry on the game state. Unlike
 * CopyNextSpellCastEffect which is consumed after one use, this entry persists
 * for the rest of the turn, copying every matching spell cast.
 * Used by The Mirari Conjecture Chapter III and similar effects.
 *
 * @property copies Number of copies to create for each spell cast
 * @property spellFilter Which spells to copy (defaults to instant or sorcery)
 */
@SerialName("CopyEachSpellCast")
@Serializable
data class CopyEachSpellCastEffect(
    val copies: Int = 1,
    val spellFilter: GameObjectFilter = GameObjectFilter.InstantOrSorcery
) : Effect {
    override val description: String = if (copies == 1) {
        "Until end of turn, whenever you cast a ${spellFilter.description} spell, copy it"
    } else {
        "Until end of turn, whenever you cast a ${spellFilter.description} spell, copy it $copies times"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(spellFilter = spellFilter.applyTextReplacement(replacer))
}

/**
 * The next spell its controller casts this turn matching [spellFilter] gets [rider] — a one-shot
 * pending rider: it attaches to the very next matching spell that player casts and is then consumed.
 * Non-matching casts leave it waiting; an unused rider clears at the turn boundary.
 *
 * The stamp is a [ManaSpellRider], the same vocabulary a mana ability uses for "if that mana is spent
 * on …": the two differ only in what attaches the rider to the spell (the mana that paid for it vs.
 * being the next matching cast). The rider's own filter is matched against the same spell, so author
 * it as [GameObjectFilter.Any] and put the narrowing on [spellFilter].
 *
 * - Mistrise Village: "The next spell you cast this turn can't be countered."
 *   (`rider = ManaSpellRider.MakesSpellUncounterable()`).
 * - Savage Summoning: "… That spell can't be countered. That creature enters with an additional
 *   +1/+1 counter on it." (two of these, `spellFilter = Creature`, with
 *   `MakesSpellUncounterable` and `EntersWithCountersWhenSpent`).
 *
 * Neighbours: [CopyNextSpellCastEffect] and [GrantNextSpellResolveDestinationEffect] are the same
 * pending next-cast shape, but their payloads (a copy trigger with per-copy retargeting, a resolution
 * destination with a from-zone axis) are not stamps any [ManaSpellRider] expresses.
 *
 * @property rider What the next matching spell gets.
 * @property spellFilter Which spell the rider waits for (defaults to any spell).
 */
@SerialName("GrantNextSpellRider")
@Serializable
data class GrantNextSpellRiderEffect(
    val rider: ManaSpellRider,
    val spellFilter: GameObjectFilter = GameObjectFilter.Any
) : Effect {
    override val description: String = run {
        val next = "The next ${spellFilter.description} spell you cast this turn"
        when (rider) {
            is ManaSpellRider.MakesSpellUncounterable -> "$next can't be countered"
            is ManaSpellRider.EntersWithCountersWhenSpent -> "$next enters with ${rider.counterText}"
            else -> "$next: ${rider.description}"
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSpellFilter = spellFilter.applyTextReplacement(replacer)
        val newRider = rider.applyTextReplacement(replacer)
        return if (newSpellFilter !== spellFilter || newRider !== rider)
            copy(spellFilter = newSpellFilter, rider = newRider) else this
    }
}

/**
 * The next spell its controller casts this turn matching [spellFilter] (from one of [fromZones])
 * goes to [destination] instead of into its owner's graveyard **as it resolves**.
 *
 * Soulfire Grand Master: "The next time you cast an instant or sorcery spell from your hand this
 * turn, put that card into your hand instead of into your graveyard as it resolves."
 *
 * This is not a triggered ability — nothing goes on the stack. It is the one-shot pending-rider
 * shape of [GrantNextSpellRiderEffect]: the first matching cast consumes it and stamps that
 * spell with the resolution destination, whether or not the spell then resolves. Its two
 * neighbours don't take the axis: [MarkSpellExileOnResolveEffect] marks a spell that is *already*
 * on the stack (and only ever exiles it), and [GrantNextSpellRiderEffect] names a single,
 * different stamp.
 *
 * The destination replaces only the resolution move (Soulfire rulings):
 *  - a spell that is countered or fizzles goes to its owner's graveyard, and the rider is still spent;
 *  - a spell whose own instructions exile it ("Exile Temporal Trespass") was never headed for a
 *    graveyard, so it isn't redirected;
 *  - "your graveyard" — a matching spell you cast but don't own goes to its owner's graveyard.
 *
 * @property destination Where the card goes instead (Soulfire: [AfterResolveDestination.HAND]).
 * @property spellFilter Which spell the rider waits for.
 * @property fromZones The zones the spell must be cast from, or `null` for any zone. Same axis as
 *   [GrantAlternativeCastThisTurnEffect.fromZones].
 */
@SerialName("GrantNextSpellResolveDestination")
@Serializable
data class GrantNextSpellResolveDestinationEffect(
    val destination: AfterResolveDestination,
    val spellFilter: GameObjectFilter = GameObjectFilter.InstantOrSorcery,
    val fromZones: Set<Zone>? = null
) : Effect {
    init {
        require(fromZones == null || fromZones.isNotEmpty()) { "fromZones must be null (any zone) or non-empty" }
    }

    override val description: String = buildString {
        append("The next time you cast ")
        append(
            if (spellFilter == GameObjectFilter.Any) "a spell"
            else "${spellFilter.indefiniteArticle} ${spellFilter.description} spell"
        )
        fromZones?.let { zones -> append(" from your " + zones.joinToString(" or ") { it.name.lowercase() }) }
        append(" this turn, ")
        append(
            when (destination) {
                AfterResolveDestination.HAND -> "put that card into your hand"
                AfterResolveDestination.EXILE -> "exile that card"
                AfterResolveDestination.BOTTOM_OF_LIBRARY -> "put that card on the bottom of your library"
            }
        )
        append(" instead of into your graveyard as it resolves")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(spellFilter = spellFilter.applyTextReplacement(replacer))
}

/**
 * Spells its controller casts this turn matching [spellFilter] can be cast without paying their
 * mana costs (CR 118.9 — "without paying its mana cost" is an alternative cost, so mandatory
 * additional costs still apply, and X is 0 per CR 107.3b because the free-cast action variant the
 * enumerator offers carries no X). It changes no timing: a sorcery still waits for a main phase.
 *
 * A turn-scoped permission held on the game state, not on a permanent: unlike
 * [com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost] (a static ability read off a
 * permanent on the battlefield, or an emblem), it survives its source leaving the battlefield — the
 * ability has already resolved — and ends with the turn.
 *
 * Two axes:
 *  - [nextSpellOnly] — `true` for the one-shot "the next … spell you cast this turn can be cast
 *    without paying its mana cost" (World War Hulk chapter I), the same rider shape as
 *    [GrantNextSpellRiderEffect] and [GrantNextSpellAffinityEffect]. **Consumption is by the
 *    cast, not by the discount** — the printed text names "the next" matching spell, so a matching
 *    spell cast for full price is that spell and spends the rider. `false` for "until end of turn,
 *    you may cast spells … without paying their mana costs" (Chandra, Flame's Catalyst −8): every
 *    matching spell this turn may be cast free, and nothing is consumed. Same axis, same name, as
 *    [ModifySpellCostsEffect.nextSpellOnly].
 *  - [fromZones] — the zones the spell must be cast *from*, `null` for any zone. Chandra frees only
 *    spells cast from your hand; a spell cast from the graveyard that turn pays its cost. Same axis
 *    as [com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost.fromZones].
 *
 * @property spellFilter Which spells the permission covers (defaults to any spell).
 * @property nextSpellOnly Whether only the next matching spell is covered (see above).
 * @property fromZones The zones a covered spell is cast from, or `null` for any zone.
 */
@SerialName("GrantAlternativeCastThisTurn")
@Serializable
data class GrantAlternativeCastThisTurnEffect(
    val spellFilter: GameObjectFilter = GameObjectFilter.Any,
    val nextSpellOnly: Boolean = true,
    val fromZones: Set<Zone>? = null,
    /** Nonmana cost paid in place of that spell's mana cost. */
    val alternativeCost: com.wingedsheep.sdk.scripting.AdditionalCost? = null,
) : Effect {
    init {
        require(fromZones == null || fromZones.isNotEmpty()) { "fromZones must be null (any zone) or non-empty" }
        require(alternativeCost == null || (nextSpellOnly && fromZones == null)) {
            "A nonmana alternative payment applies to the next matching spell from any zone"
        }
    }

    override val description: String = buildString {
        val filter = if (spellFilter != GameObjectFilter.Any) "${spellFilter.description} " else ""
        val from = fromZones?.let { zones ->
            " from your " + zones.joinToString(" or ") { it.name.lowercase() }
        } ?: ""
        if (alternativeCost != null) {
            append("For the next ${filter}spell you cast this turn, you may ${alternativeCost.description} instead of paying its mana cost")
        } else if (nextSpellOnly) {
            append("The next ${filter}spell you cast${from} this turn can be cast without paying its mana cost")
        } else {
            append("Until end of turn, you may cast ${filter}spells${from} without paying their mana costs")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSpellFilter = spellFilter.applyTextReplacement(replacer)
        val newAlternativeCost = alternativeCost?.applyTextReplacement(replacer)
        return if (newSpellFilter !== spellFilter || newAlternativeCost !== alternativeCost)
            copy(spellFilter = newSpellFilter, alternativeCost = newAlternativeCost) else this
    }
}

/**
 * Grant the next [spellFilter] spell the controller casts this turn affinity for [forType] —
 * the same one-shot pending-rider shape as [GrantNextSpellRiderEffect], but the matched
 * spell costs {1} less to cast for each permanent of [forType] the controller has *at cast time*
 * (the reduction is dynamic, read by the cost calculator when the spell is cast).
 *
 * Don & Raph, Hard Science: "the next noncreature spell you cast this turn has affinity for artifacts."
 *
 * @property spellFilter Which spell the rider waits for (Don & Raph: noncreature spells).
 * @property forType The card type whose permanents reduce the cost (artifacts).
 */
@SerialName("GrantNextSpellAffinity")
@Serializable
data class GrantNextSpellAffinityEffect(
    val spellFilter: GameObjectFilter = GameObjectFilter.Noncreature,
    val forType: com.wingedsheep.sdk.core.CardType = com.wingedsheep.sdk.core.CardType.ARTIFACT
) : Effect {
    override val description: String =
        "The next ${spellFilter.description} spell you cast this turn has affinity for ${forType.displayName.lowercase()}s"

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(spellFilter = spellFilter.applyTextReplacement(replacer))
}

/**
 * Grant the next [spellFilter] spell the controller casts this turn [keyword] — the same one-shot
 * pending-rider shape as [GrantNextSpellAffinityEffect], for a keyword that changes how the spell's
 * cost is paid. The matched spell has [keyword] while it is being cast (so the cast offers the
 * keyword's payment), and the cast consumes the rider whether or not the keyword was used.
 *
 * Only the cost-payment keywords the engine reads through its granted-keyword resolver are
 * accepted — [com.wingedsheep.sdk.core.Keyword.IMPROVISE], [com.wingedsheep.sdk.core.Keyword.CONVOKE]
 * and [com.wingedsheep.sdk.core.Keyword.DELVE]; anything else is rejected at construction rather
 * than silently granting a keyword nothing reads.
 *
 * Archway of Innovation: "The next spell you cast this turn has improvise."
 *
 * @property keyword The cost-payment keyword the next matching spell gains.
 * @property spellFilter Which spell the rider waits for (defaults to any spell). Type, colour and
 *   subtype predicates only — the granted-keyword resolver reads the printed definition and grants
 *   nothing for any other predicate, while the cast still spends the rider.
 */
@SerialName("GrantNextSpellKeyword")
@Serializable
data class GrantNextSpellKeywordEffect(
    val keyword: com.wingedsheep.sdk.core.Keyword,
    val spellFilter: GameObjectFilter = GameObjectFilter.Any
) : Effect {
    init {
        require(keyword in SUPPORTED_KEYWORDS) {
            "GrantNextSpellKeywordEffect supports $SUPPORTED_KEYWORDS, not $keyword"
        }
    }

    override val description: String = buildString {
        append("The next ")
        if (spellFilter != GameObjectFilter.Any) append("${spellFilter.description} ")
        append("spell you cast this turn has ${keyword.displayName.lowercase()}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(spellFilter = spellFilter.applyTextReplacement(replacer))

    companion object {
        /** Cost-payment keywords and cast triggers supported by the granted keyword resolver. */
        val SUPPORTED_KEYWORDS: Set<com.wingedsheep.sdk.core.Keyword> = setOf(
            com.wingedsheep.sdk.core.Keyword.CASCADE,
            com.wingedsheep.sdk.core.Keyword.STORM,
            com.wingedsheep.sdk.core.Keyword.IMPROVISE,
            com.wingedsheep.sdk.core.Keyword.CONVOKE,
            com.wingedsheep.sdk.core.Keyword.DELVE,
        )
    }
}

/**
 * "For one spell this turn, you may spend mana as though it were mana of any type to pay that
 * spell's mana cost. (Additional costs are still paid normally.)" (North Star) — a one-shot,
 * turn-scoped rider in the [GrantNextSpellKeywordEffect] family, but **not** a "next spell" one:
 * the printed text lets the player pick which spell, so the rider is spent only by the first
 * matching cast whose mana payment actually needs it (CR 118.14 / 609.4b). A matching spell the
 * player pays with the right types leaves it waiting; an unused rider clears at the turn boundary.
 *
 * Only the colored, hybrid, Phyrexian and colorless pips of the spell's own mana cost are relaxed —
 * pips added by additional costs (kicker and the like) still need their printed type.
 *
 * @property spellFilter Which spells the rider may apply to (defaults to any spell).
 */
@SerialName("GrantOneSpellAnyManaType")
@Serializable
data class GrantOneSpellAnyManaTypeEffect(
    val spellFilter: GameObjectFilter = GameObjectFilter.Any
) : Effect {
    override val description: String = buildString {
        append("For one ")
        if (spellFilter != GameObjectFilter.Any) append("${spellFilter.description} ")
        append("spell this turn, you may spend mana as though it were mana of any type to pay that spell's mana cost")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(spellFilter = spellFilter.applyTextReplacement(replacer))
}

/**
 * "Spells [player] casts [duration] that match [spellFilter] cost {X} less — or, with
 * [increase], {X} more — to cast": a duration-bounded, player-scoped generic cost modifier
 * installed when this effect resolves. Not to be confused with the static
 * [com.wingedsheep.sdk.scripting.ModifySpellCost], which lasts only while its source is around.
 *
 * The *repeating* counterpart of [GrantNextSpellAffinityEffect]: that rider is consumed by the
 * first matching spell, this one applies to every matching spell until [duration] ends.
 *
 * [amount] is evaluated **once, when this effect resolves**, and the resolved number is what the
 * cost calculator uses for the whole duration. That is what the Scion cycle's rulings require —
 * "the value of X is determined only once, at the time the ability resolves" — so life gained or
 * lost after activation does not change the discount. Use a static
 * [com.wingedsheep.sdk.scripting.ModifySpellCost] instead when the modifier should track board
 * state continuously.
 *
 * The modifier lives on the game state rather than on the source permanent, so it survives the
 * source leaving the battlefield (the ability has already resolved; its effect lasts on its own),
 * and it only changes the generic portion of a cost (CR 601.2f) — never colored mana.
 *
 * [player] is resolved once, at resolution, to the players whose spells are affected — "you" by
 * default; [Player.TriggeringPlayer] for Academy Loremaster's "spells they cast this turn cost
 * {2} more", where "they" is the player whose draw step it is.
 *
 * [duration] is [Duration.EndOfTurn] ("this turn") or [Duration.UntilYourNextTurn] (Ral, Leyline
 * Prodigy's +1 — the discount keeps applying to instants cast on opponents' turns and ends when
 * the controller's next turn begins). `UntilYourNextTurn` always means the *effect controller's*
 * next turn, whichever players [player] names — Elspeth Conquers Death's "until your next turn,
 * your opponents' noncreature spells cost {2} more to cast" taxes the opponents until *you* untap.
 * Any other duration is rejected at construction rather than silently treated as one of these.
 *
 * Will, Scion of Peace: `ModifySpellCostsEffect(Filters.whiteOrBlue,
 * DynamicAmount.TurnTracking(Player.You, TurnTracker.LIFE_GAINED))`.
 *
 * @property spellFilter Which of the affected players' spells are modified.
 * @property amount How much generic mana to take off (or add), resolved at execution time.
 * @property duration How long the modifier lasts.
 * @property player Whose spells are affected, resolved at execution time.
 * @property increase `true` for a tax ("cost {X} more"), `false` for a discount.
 * @property nextSpellOnly `true` for the one-shot "the next spell you cast this turn [that matches]
 *   costs {X} less" (Peerless Samurai): the first matching spell the player casts this turn spends
 *   the modifier, whether or not it needed the discount. Only valid with [Duration.EndOfTurn].
 */
@SerialName("ModifySpellCosts")
@Serializable
data class ModifySpellCostsEffect(
    val spellFilter: GameObjectFilter,
    val amount: com.wingedsheep.sdk.scripting.values.DynamicAmount,
    val duration: Duration = Duration.EndOfTurn,
    val player: Player = Player.You,
    val increase: Boolean = false,
    val nextSpellOnly: Boolean = false,
) : Effect {
    init {
        require(!nextSpellOnly || duration == Duration.EndOfTurn) {
            "ModifySpellCostsEffect.nextSpellOnly supports only EndOfTurn, not $duration"
        }
        require(duration == Duration.EndOfTurn || duration == Duration.UntilYourNextTurn) {
            "ModifySpellCostsEffect supports EndOfTurn or UntilYourNextTurn, not $duration"
        }
    }

    override val description: String = buildString {
        if (nextSpellOnly) {
            append("The next ")
            if (spellFilter != GameObjectFilter.Any) append("${spellFilter.description} ")
            append("spell ")
            append(if (player == Player.You) "you cast" else "${player.description} casts")
            append(" this turn costs ")
        } else {
            append("Spells ")
            append(if (player == Player.You) "you cast " else "${player.description} casts ")
            append(if (duration == Duration.EndOfTurn) "this turn" else duration.description)
            append(" that are ${spellFilter.description}")
            append(" cost ")
        }
        val direction = if (increase) "more" else "less"
        val fixed = (amount as? DynamicAmount.Fixed)?.amount
        if (fixed != null) append("{$fixed} $direction to cast")
        else append("{X} $direction to cast, where X is ${amount.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSpellFilter = spellFilter.applyTextReplacement(replacer)
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newSpellFilter !== spellFilter || newAmount !== amount)
            copy(spellFilter = newSpellFilter, amount = newAmount) else this
    }
}

// =============================================================================
// Stack Effects — Mark for Exile-After-Resolve with Counters
// =============================================================================

/**
 * Mark a spell on the stack so that, when it resolves, it is exiled with the
 * specified counters on it instead of being put into its owner's graveyard.
 *
 * Used by replacement effects that read like a triggered ability but actually
 * change the spell's resolution destination — for example Goliath Daydreamer's
 * "Whenever you cast an instant or sorcery spell from your hand, exile that
 * card with a dream counter on it instead of putting it into your graveyard
 * as it resolves."
 *
 * Per the ruling, if the spell is countered or otherwise fails to resolve, the
 * exile-with-counter does not happen — so this effect sets the
 * `onlyIfResolved` flag on the underlying AfterResolveDestinationComponent.
 *
 * @property target The spell on the stack to mark (typically the triggering entity).
 * @property counterType The kind of counter.
 * @property count How many counters of [counterType] to add when the spell exiles.
 */
@SerialName("MarkSpellExileWithCounters")
@Serializable
data class MarkSpellExileWithCountersEffect(
    val target: com.wingedsheep.sdk.scripting.targets.EffectTarget = com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity,
    val counterType: CounterType = com.wingedsheep.sdk.core.CounterType.PLUS_ONE_PLUS_ONE,
    val count: Int = 1,
    val grantSuspend: Boolean = false
) : Effect {
    init {
        require(count >= 1) { "Without counters, use MarkSpellExileOnResolveEffect" }
    }

    override val description: String = buildString {
        append("Exile that card with ")
        if (count == 1) append("a ${counterType.printed} counter") else append("$count ${counterType.printed} counters")
        append(" on it instead of putting it into your graveyard as it resolves")
        if (grantSuspend) append(". If it doesn’t have suspend, it gains suspend")
    }
}

/**
 * Mark a spell on the stack so that, **as it resolves**, it is exiled instead of put into its
 * owner's graveyard, and then [then] happens to the exiled card. Both halves apply only if the
 * spell actually resolves into exile — if it is countered or otherwise fails to resolve, it goes to
 * its owner's graveyard normally and nothing follows (the `onlyIfResolved` semantics shared with
 * [MarkSpellExileWithCountersEffect]; the "If you do" of every card that uses it).
 *
 * Distinct from [ExileTargetSpellEffect]: that one removes a spell from the stack *now* (a
 * non-counter removal, the spell never resolves); this one lets the spell resolve fully and only
 * re-routes its post-resolution destination. Distinct from [MarkSpellExileWithCountersEffect],
 * whose follow-up is counters on the card plus a link to the marking source.
 *
 * Used by Lilah, Undefeated Slickshot ("exile that spell instead of putting it into your graveyard
 * as it resolves. If you do, it becomes plotted." — [ExiledSpellRider.BECOMES_PLOTTED]) and
 * Feather, the Redeemed ("exile that card instead of putting it into your graveyard as it
 * resolves. If you do, return it to your hand at the beginning of the next end step." —
 * [ExiledSpellRider.RETURN_TO_HAND_AT_NEXT_END_STEP]). Rod of Absorption keeps the card with itself
 * ([ExiledSpellRider.LINK_TO_SOURCE]), and Sail into the West's "exile Sail into the West" is this
 * effect on [com.wingedsheep.sdk.scripting.targets.EffectTarget.Self] with nothing following.
 *
 * @property target The spell on the stack to mark (typically the triggering entity).
 * @property then What happens to the card once it lands in exile; null for nothing. The riders that
 *   print "your graveyard" (all but [ExiledSpellRider.LINK_TO_SOURCE]) leave a spell you don't own alone.
 */
@SerialName("MarkSpellExileOnResolve")
@Serializable
data class MarkSpellExileOnResolveEffect(
    val target: com.wingedsheep.sdk.scripting.targets.EffectTarget = com.wingedsheep.sdk.scripting.targets.EffectTarget.TriggeringEntity,
    val then: ExiledSpellRider? = null,
) : Effect {
    override val description: String =
        if (then == null || then == ExiledSpellRider.LINK_TO_SOURCE)
            "Exile that spell instead of putting it into a graveyard as it resolves"
        else "Exile that spell instead of putting it into your graveyard as it resolves. If you do, ${then.riderText}"
}

/**
 * What follows when a spell marked by [MarkSpellExileOnResolveEffect] lands in exile as it resolves.
 */
@Serializable
enum class ExiledSpellRider {
    /**
     * The card becomes *plotted* for its owner (CR 702.170): it may be cast as a sorcery on a later turn
     * without paying its mana cost.
     */
    BECOMES_PLOTTED,

    /**
     * A delayed triggered ability returns the card from exile to its owner's hand at the beginning
     * of the next end step. It follows that exiled object only (CR 400.7): if the card has left exile
     * by then, it stays where it is.
     */
    RETURN_TO_HAND_AT_NEXT_END_STEP,
    /** Exile a resolving spell of any owner under the permanent that marked it. */
    LINK_TO_SOURCE;

    /** The printed "If you do, …" sentence. */
    val riderText: String
        get() = when (this) {
            LINK_TO_SOURCE -> "it is exiled with this permanent"
            BECOMES_PLOTTED -> "it becomes plotted"
            RETURN_TO_HAND_AT_NEXT_END_STEP -> "return it to your hand at the beginning of the next end step"
        }
}

// =============================================================================
// Stack Effects — Return Spell to Hand
// =============================================================================

/**
 * Remove a target spell from the stack and put it into its owner's hand.
 *
 * This is **not** a counter (CR 701.27 / 701.5b). The spell does not resolve, but
 * "this spell can't be countered" does not prevent the move — only effects that
 * literally counter the spell are blocked. Used by cards like Hullbreaker Horror
 * ("Return target spell you don't control to its owner's hand") and the bounce
 * mode of Aetherize-style effects on the stack.
 *
 * The targeted spell is identified via [EffectTarget.ContextTarget] from
 * [com.wingedsheep.engine.handlers.EffectContext.targets]. If the spell is no
 * longer on the stack at resolution, the effect does nothing.
 */
@SerialName("ReturnSpellToOwnersHand")
@Serializable
data object ReturnSpellToOwnersHandEffect : Effect {
    override val description: String = "Return target spell to its owner's hand"
}

/**
 * Return a single [target] — which may be a **spell on the stack** or a **permanent on the
 * battlefield** — to its owner's hand. This is the bounce counterpart to
 * [com.wingedsheep.sdk.scripting.effects.PutOnLibraryPositionOfChoiceEffect] (Swat Away),
 * which already handles the dual spell/permanent case for library placement.
 *
 * The executor resolves [target] to a single entity and dispatches:
 * - if the entity is a spell on the stack, it is removed from the stack and put into its
 *   owner's hand (it does not resolve) — like [ReturnSpellToOwnersHandEffect], this is **not**
 *   a counter (CR 701.27 / 701.5b), so "can't be countered" does not prevent it;
 * - otherwise it is treated as a permanent and bounced to its owner's hand.
 *
 * Used by cards whose single "target spell or nonland permanent" must go to hand regardless of
 * which it turns out to be (e.g. Press the Enemy). Pair with [TargetSpellOrPermanent].
 * If the target is no longer in a valid zone at resolution, the effect does nothing.
 */
@SerialName("ReturnSpellOrPermanentToOwnersHand")
@Serializable
data class ReturnSpellOrPermanentToOwnersHandEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "Return target spell or permanent to its owner's hand"
}

/**
 * Change the X of a spell or activated ability on the stack without changing its payment or its cast
 * history: double it ([setTo] null, Unbound Flourishing) or set it to [setTo].
 */
@Serializable
@SerialName("ChangeSpellX")
data class ChangeSpellXEffect(val target: EffectTarget, val setTo: Int? = null) : Effect {
    override val description: String = if (setTo == null) "Double the value of X for ${target.description}"
        else "Set the value of X for ${target.description} to $setTo"
}

/** One upkeep of a spell exiled with delay counters. This puts a spell back without casting it. */
@Serializable
@SerialName("ResumeDelayedSpellEffect")
data object ResumeDelayedSpellEffect : Effect {
    override val description = "Remove a delay counter. If no delay counters remain, put the card back on the stack as a copy of the original spell."
}
