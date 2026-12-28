package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.Serializable

/**
 * Face-down status for morph/manifest/disguise/cloak.
 */
@Serializable
data object FaceDownComponent : Component

/**
 * The ids a hidden card carried before [com.wingedsheep.engine.state.GameState.reidentify] gave it
 * a fresh one (a shuffled face-down pile — Jeskai Infiltrator). Server-side only: the events of the
 * same action still name the old ids, and the face-down event masker reads this to hide the card's
 * name in them too. Never sent to a client.
 */
@Serializable
data class ReidentifiedFromComponent(
    val previousIds: List<com.wingedsheep.sdk.model.EntityId>
) : Component

/**
 * One way a face-down permanent can be turned face up — a cost plus the mechanic whose rule
 * defines the procedure (CR 116.2b special action).
 *
 * A permanent normally has exactly one, but a card that was manifested or cloaked while *also*
 * having morph or disguise has two: CR 701.40c/d and 701.58c/d let its controller choose either
 * the manifest/cloak procedure (pay the card's mana cost) or the morph/disguise one (pay the
 * printed morph/disguise cost).
 */
@Serializable
data class TurnUpProcedure(
    /** Cost paid as the special action is taken. */
    val cost: PayCost,
    /**
     * Which mechanic's turn-up rule this is: [FaceDownMode.MORPH] (CR 702.37e),
     * [FaceDownMode.DISGUISE] (CR 702.168d), [FaceDownMode.MANIFEST] (CR 701.40b) or
     * [FaceDownMode.CLOAK] (CR 701.58b). Never [FaceDownMode.HIDDEN] — that mode has no procedure.
     */
    val mechanic: FaceDownMode,
    /** Effect applied as the permanent is turned face up this way (megamorph's +1/+1 counter). */
    val faceUpEffect: Effect? = null,
    /**
     * Self-scoped generic reduction on [cost] — Fugitive Codebreaker's "this cost is reduced by
     * {1} for each instant and sorcery card in your graveyard"
     * ([KeywordAbility.Disguise.costReduction]).
     *
     * It rides the *procedure* rather than the component for the same reason [faceUpEffect] does:
     * a cloaked card that also prints disguise offers both turn-up routes, and the reduction
     * belongs only to the disguise one. Re-evaluated at every read, so a card milled between
     * enumeration and payment moves the price.
     */
    val costReduction: CostReductionSource? = null
) : TextReplaceable<TurnUpProcedure> {
    override fun applyTextReplacement(replacer: TextReplacer): TurnUpProcedure {
        val newCost = cost.applyTextReplacement(replacer)
        val newFaceUpEffect = faceUpEffect?.applyTextReplacement(replacer)
        val newCostReduction = costReduction?.applyTextReplacement(replacer)
        return if (newCost === cost && newFaceUpEffect === faceUpEffect && newCostReduction === costReduction) this
        else copy(cost = newCost, faceUpEffect = newFaceUpEffect, costReduction = newCostReduction)
    }

    /**
     * Whether this route is the card's own morph or disguise ability rather than a rule of the
     * manifest/cloak that put it face down. The special action needs the permanent to "have a
     * morph cost if it were face up" (CR 702.37e, 702.168d), so a "loses all abilities" effect on
     * the face-down permanent (Dance of the Skywise, Turn to Frog) closes this route. The
     * manifest/cloak route only needs a creature card with a mana cost (CR 701.40b, 701.58b), so it
     * stays open.
     */
    val isAbilityRoute: Boolean
        get() = mechanic == FaceDownMode.MORPH || mechanic == FaceDownMode.DISGUISE

    /** Whether this route can be taken on a permanent whose projected abilities are all gone. */
    fun isOpen(lostAllAbilities: Boolean): Boolean = !(lostAllAbilities && isAbilityRoute)

    /** Player-facing mechanic name, e.g. "Disguise". */
    val label: String get() = mechanic.name.lowercase().replaceFirstChar { it.uppercase() }
}

/**
 * The turn-up procedures and original card identity for a face-down permanent.
 *
 * Named for morph because that was the first mechanic to need it, but it is mechanic-agnostic:
 * [com.wingedsheep.engine.handlers.effects.FaceDownTurnUp] derives it from the card and the
 * [FaceDownMode] under which the permanent entered, and everything downstream — the legal action,
 * the handler, the client DTO — reads only this component. Absent when the permanent has no way
 * to be turned face up at all.
 */
@Serializable
data class MorphDataComponent(
    /**
     * As the card prints them; read the permanent's with [proceduresOf]. Non-empty; the first entry is
     * the permanent's primary/default procedure.
     */
    val procedures: List<TurnUpProcedure>,
    val originalCardDefinitionId: String
) : Component {
    init {
        require(procedures.isNotEmpty()) { "MorphDataComponent needs at least one turn-up procedure" }
    }

    /** Single-procedure convenience constructor — the morph shape this component started as. */
    constructor(
        morphCost: PayCost,
        originalCardDefinitionId: String,
        faceUpEffect: Effect? = null
    ) : this(
        listOf(TurnUpProcedure(morphCost, FaceDownMode.MORPH, faceUpEffect)),
        originalCardDefinitionId
    )

    /**
     * The [procedures] of the face-down permanent [entityId], worded as it would read face up: a changed
     * color word changes what a morph cost asks for (CR 612.2, 702.37e).
     */
    fun proceduresOf(state: GameState, entityId: EntityId): List<TurnUpProcedure> =
        procedures.withTextChangesOf(state, entityId)

    /** Printed cost of the primary procedure. */
    val morphCost: PayCost get() = procedures.first().cost

    /** Printed face-up effect of the primary procedure. */
    val faceUpEffect: Effect? get() = procedures.first().faceUpEffect

    /** True when any procedure comes from a printed morph ability (CR 702.37). */
    val hasMorphProcedure: Boolean get() = procedures.any { it.mechanic == FaceDownMode.MORPH }
}

/**
 * Marks a card as having a morph keyword ability.
 * Present on the entity regardless of zone, so filters can check
 * whether a card in hand/library/graveyard has morph.
 */
@Serializable
data object HasMorphAbilityComponent : Component

/**
 * Marks a card as having a disguise keyword ability (CR 702.168).
 *
 * The disguise sibling of [HasMorphAbilityComponent], and stamped from the card definition for the
 * same reason: the printed ability has to be readable while the card is face **up** (and in any
 * zone), which is exactly when [MorphDataComponent] — the runtime turn-up data — is absent. Backs
 * `StatePredicate.HasDisguiseAbility` / `GameObjectFilter.withDisguise()`, i.e. Expose the
 * Culprit's "face-up creatures you control with disguise".
 */
@Serializable
data object HasDisguiseAbilityComponent : Component

/**
 * Which face-down mechanic put this permanent onto the battlefield face down (CR 708.6: which
 * ability or rule made a permanent face down is public information, and paper Magic represents
 * morph, manifest and disguise/cloak with visually distinct helper cards).
 *
 * Two things read it: the face-down art the client shows every viewer, and the ward {2} that
 * disguise and cloak list among the face-down permanent's characteristics
 * ([FaceDownMode.faceDownWard], CR 702.168a / 701.58a). Present only while the permanent is face
 * down — turning it face up ends the characteristic-defining effect and drops the marker.
 *
 * [characteristics] is what the effect that put the permanent onto the battlefield face down
 * specified instead of the plain 2/2 (CR 708.2a: "unless otherwise specified by the effect") —
 * Tezzeret, Cruel Machinist's "They're 5/5 artifact creatures". Added types/subtypes/colors join
 * the face-down creature's, and power/toughness replace the 2/2. Like the 2/2 itself these are the
 * permanent's copiable values, and they end with the rest of the marker when it is turned face up.
 */
@Serializable
data class FaceDownModeComponent(
    val mode: FaceDownMode,
    val characteristics: EntersWithCharacteristics? = null,
    val notedName: String? = null,
) : Component

/**
 * A face-down permanent that turns face up *instead of* becoming tapped, assigning or dealing
 * damage, or being dealt damage — Illusionary Mask's "If the creature that spell becomes as it
 * resolves has not been turned face up and would assign or deal damage, be dealt damage, or become
 * tapped, instead it's turned face up and assigns or deals damage, is dealt damage, or becomes
 * tapped."
 *
 * The rider belongs to the permanent, not to its source: per the card's rulings it keeps applying
 * after the source has left the battlefield, and it ends the first time the permanent is turned
 * face up by any means ("has not been turned face up"), so every turn-up path drops it. Leaving the
 * battlefield drops it too (CR 400.7). [com.wingedsheep.engine.mechanics.FaceUpInstead] owns the
 * replacement and its three read sites — the tap atom, the non-combat damage pipeline and the
 * combat-damage step.
 *
 * The face-up static-ability components are baked when the rider is stamped, because the tap atom
 * that applies the replacement has no card registry. A face-down permanent's card never changes
 * underneath it, so they are exactly what turning face up would compute (CR 708.8).
 *
 * @property faceUpStatics the [com.wingedsheep.engine.mechanics.layers.ContinuousEffectSourceComponent]
 *   the permanent gets once face up, or null when its card has no continuous statics.
 * @property faceUpReplacements the
 *   [com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent] it gets
 *   once face up, or null when its card has no replacement effects.
 * @property faceUpChoice the choice its card makes as it's turned face up
 *   ([com.wingedsheep.engine.handlers.effects.TurnedFaceUpChoice]), or null when it makes none.
 */
@Serializable
data class TurnsFaceUpInsteadComponent(
    val faceUpStatics: com.wingedsheep.engine.mechanics.layers.ContinuousEffectSourceComponent? = null,
    val faceUpReplacements: com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent? = null,
    val faceUpChoice: com.wingedsheep.sdk.scripting.ReplacementEffect? = null,
) : Component

/**
 * Face-down abilities are defined by the effect, not the underlying card. Capture a name note
 * when the trigger fires, so it survives removal. Copies have the text but never this note.
 */
internal fun FaceDownModeComponent.triggersWithNotes(): List<com.wingedsheep.sdk.scripting.TriggeredAbility> {
    val abilities = characteristics?.faceDownTriggers.orEmpty()
    val key = characteristics?.noteNameAs ?: return abilities
    val name = notedName ?: return abilities
    val seed = com.wingedsheep.sdk.scripting.effects.StoreCardNameEffect(from = key, storeAs = key, notedName = name)
    return abilities.map { it.copy(effect = com.wingedsheep.sdk.scripting.effects.CompositeEffect(listOf(seed, it.effect))) }
}
