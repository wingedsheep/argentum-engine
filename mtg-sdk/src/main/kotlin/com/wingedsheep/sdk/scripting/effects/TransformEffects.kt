package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.selfNounToken
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Transform Effects
// =============================================================================

/**
 * Transform a double-faced permanent.
 * Toggles between front and back face.
 * "Transform this permanent" (type-neutral: the source may be an artifact, land, etc.)
 */
@SerialName("Transform")
@Serializable
data class TransformEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect, SelfReferentialDescription {
    override val descriptionTemplate: String = "Transform ${target.selfNounToken}"
    override val description: String get() = defaultResolvedDescription
}

/**
 * Flip a flip-card permanent (CR 710) — "flip this creature".
 *
 * Gives the permanent the flipped status (CR 110.5): from then on it has its flip half's name,
 * type line, rules text and P/T, but keeps its mana cost and colour (CR 710.1c). One-way — an
 * already-flipped permanent stays flipped (CR 710.4) — and a no-op on anything that isn't a flip
 * card. Distinct from [TransformEffect]: flipping is not transforming, so "whenever this
 * transforms" never fires, and a flip card can't be transformed (CR 701.27c).
 */
@SerialName("Flip")
@Serializable
data class FlipEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect, SelfReferentialDescription {
    override val descriptionTemplate: String = "Flip ${target.selfNounToken}"
    override val description: String get() = defaultResolvedDescription
}

/**
 * Which face a permanent re-enters on after an [ExileAndReturnTransformedEffect].
 *
 * - [TRANSFORMED] — the opposite of the face it had on the battlefield (oracle: "return it to
 *   the battlefield transformed"). A front-face creature comes back as its back face; a back-face
 *   Saga comes back as its front face.
 * - [FRONT] — its front face, regardless of the face it left on (oracle: "return it to the
 *   battlefield front face up"). Used by the eikon Saga backs on their final chapter.
 * - [BACK] — its back face, regardless of the face it left on.
 */
enum class ReturnFace { TRANSFORMED, FRONT, BACK }

/**
 * Exile a double-faced permanent, then return it to the battlefield as a **new object** on the
 * chosen face under its owner's control — or the ability controller's, via [controllerOverride] (FIN
 * "Dominant" / eikon transform; Conqueror's Galleon).
 *
 * Unlike [TransformEffect] (CR 701.27 — turning a permanent already on the battlefield over in
 * place, preserving counters/damage/attachments and firing transform triggers), this models the
 * "Exile [this], then return it to the battlefield transformed" templating: the permanent leaves
 * and a brand-new object enters. Counters/damage/auras do **not** carry over, leaves-the-battlefield
 * and enters-the-battlefield triggers fire (not transform triggers), and a Saga face re-enters with
 * a fresh lore counter (CR 714.2b). The exile and return happen atomically in one resolution — no
 * priority or state-based actions in between.
 *
 * Used by both directions of the cycle: the front face's activated/triggered ability returns it
 * [TRANSFORMED] (front → back Saga), and the back Saga's final chapter returns it [FRONT].
 *
 * [controllerOverride] names the player the returned permanent enters under, the same axis as
 * [ReturnSelfFromZoneTransformedEffect.controllerOverride]: null is the owner (the eikons), and
 * [EffectTarget.Controller] is "return it to the battlefield transformed **under your control**"
 * (Conqueror's Galleon), which differs from the owner when the ability's controller doesn't own it.
 */
@SerialName("ExileAndReturnTransformed")
@Serializable
data class ExileAndReturnTransformedEffect(
    val target: EffectTarget = EffectTarget.Self,
    val returnAs: ReturnFace = ReturnFace.TRANSFORMED,
    val controllerOverride: EffectTarget? = null
) : Effect, SelfReferentialDescription {
    override val descriptionTemplate: String = when (returnAs) {
        ReturnFace.TRANSFORMED -> "Exile ${target.selfNounToken}, then return it to the battlefield transformed"
        ReturnFace.FRONT -> "Exile ${target.selfNounToken}, then return it to the battlefield front face up"
        ReturnFace.BACK -> "Exile ${target.selfNounToken}, then return it to the battlefield back face up"
    } + (if (controllerOverride != null) " under your control" else "")
    override val description: String get() = defaultResolvedDescription
}

/**
 * Meld (CR 701.42) — "If you both own and control [this] and a [partner], exile them, then meld
 * them into [into]." The ability lives on one card of a meld pair (CR 712.4a); its source is always
 * the meld card itself.
 *
 * Resolution, in order:
 *  1. The source must be on the battlefield and both owned and controlled by the ability's
 *     controller, and a *different* permanent matching [partner] must be too. Otherwise nothing
 *     happens — nothing is exiled. [partner] carries the "named …" predicate and any extra
 *     requirement on it ("a creature named Phyrexian Dragon Engine" that is attacking).
 *  2. Both are exiled together.
 *  3. If the two exiled objects are the two cards of [into]'s meld pair (`meldOf`, CR 701.42b),
 *     they are put onto the battlefield combined as [into] — one new object represented by two
 *     cards. Anything else (a token, a copy of a meld card) stays in exile (CR 701.42c).
 *
 * The melded permanent's mana value is the sum of the two front faces' (CR 712.8g). When it leaves
 * the battlefield, one permanent leaves and both cards go to the new zone, front face up
 * (CR 712.21). Meld cards can't be transformed (CR 712.4c), and a melded permanent is never a
 * "transformed permanent" (CR 701.27g).
 *
 * @property partner The other meld card, as the oracle text names it.
 * @property into The meld result's card name; its definition must declare this pair via `meldOf`.
 * @property tappedAndAttacking "It enters tapped and attacking" (Mishra, Claimed by Gix).
 */
@SerialName("Meld")
@Serializable
data class MeldEffect(
    val partner: GameObjectFilter,
    val into: String,
    val tappedAndAttacking: Boolean = false
) : Effect {
    override val description: String = buildString {
        append("If you both own and control this and a ${partner.description}, exile them, then meld them into $into")
        if (tappedAndAttacking) append(". It enters tapped and attacking")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newPartner = partner.applyTextReplacement(replacer)
        return if (newPartner !== partner) copy(partner = newPartner) else this
    }
}

/**
 * Return the source of a Craft activated ability (CR 702.167a) from exile to the battlefield
 * transformed under its owner's control.
 *
 * The source has just been exiled by the Craft cost (paired with
 * [com.wingedsheep.sdk.scripting.AbilityCost.Craft]); this effect is what the activated
 * ability resolves to. It zone-moves the source from EXILE → BATTLEFIELD, sets its
 * [com.wingedsheep.engine.state.components.identity.DoubleFacedComponent] to its back face,
 * and re-attaches the `CraftedFromExiledComponent` recording the exiled materials so the
 * back face's "exiled cards used to craft it" CDA (CR 702.167c) can read them.
 *
 * Not a generic "return-and-transform" — only valid for the Craft pattern, where the source
 * being in exile and the materials being linked to it are guaranteed by the paired cost.
 */
@SerialName("ReturnSelfFromExileTransformed")
@Serializable
data object ReturnSelfFromExileTransformedEffect : Effect {
    override val description: String =
        "Return this card to the battlefield transformed under its owner's control"
}

/**
 * Return the source **card** from a non-battlefield zone to the battlefield with its back face
 * up — "Return this card from your graveyard to the battlefield transformed" (Garland, Knight
 * of Cornelia). Typically the resolution of an activated ability with
 * `activateFromZone = fromZone`.
 *
 * A double-faced card in a non-battlefield zone has only its front face's characteristics;
 * entering "transformed" means the new battlefield object has its back face up. As with the
 * other off-battlefield return-transformed effects (and unlike [TransformEffect]), no transform
 * triggers fire — the card was never turned over on the battlefield; enters-the-battlefield
 * triggers of the back face fire normally. Per the official ruling ("If you are instructed to
 * put a card that isn't a double-faced card onto the battlefield transformed, it will not enter
 * at all"), the executor no-ops when the source is not a double-faced card, and it also no-ops
 * if the source has already left [fromZone] by the time the ability resolves.
 *
 * [tapped] returns the back-face permanent tapped — the templating used by the LCI "god cycle"
 * dies-triggers ("When Ojer X dies, return it to the battlefield **tapped** and transformed").
 * Because the graveyard→battlefield move preserves the entity id, a card that enters with
 * counters ("...with three time counters on it", Ojer Pakpatiq) composes this effect with a
 * following `AddCounters(..., EffectTarget.Self)` — no dedicated counter parameter is needed.
 *
 * [controllerOverride] names the player the back-face permanent enters under, the same axis as
 * [MoveToZoneEffect.controllerOverride]: null is the owner (the god cycle, Garland), and
 * [EffectTarget.Controller] is "return this card to the battlefield transformed **under your
 * control**" (Journey to Eternity), which differs from the owner when the ability's controller
 * doesn't own the card.
 *
 * [flipped] is the other way a card can enter showing its alternative characteristics: a **flip card**
 * (CR 710) returned "flipped" (Homura, Human Ascendant). Flipping isn't transforming, so nothing here
 * about double-faced cards applies to it: the card enters with flipped status, and one that isn't a
 * flip card enters too, just without other characteristics to show.
 */
@SerialName("ReturnSelfFromZoneTransformed")
@Serializable
data class ReturnSelfFromZoneTransformedEffect(
    val fromZone: Zone = Zone.GRAVEYARD,
    val tapped: Boolean = false,
    val controllerOverride: EffectTarget? = null,
    /** Enter with flipped status (flip cards) instead of entering back face up (DFCs). */
    val flipped: Boolean = false,
) : Effect {
    override val description: String =
        "Return this card from your ${fromZone.noun} to the battlefield " +
            (if (flipped) "flipped" else "transformed") +
            (if (tapped) " tapped" else "") +
            (if (controllerOverride != null) " under your control" else "")
}
