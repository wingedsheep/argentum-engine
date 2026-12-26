package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Translate an [EffectTarget] to a [Player] reference for use in pipeline effects.
 *
 * Deliberately **not** total: an unmapped [EffectTarget] throws rather than falling back to
 * [Player.You]. The fallback this replaced was a silent one, and it shipped a wrong card —
 * Mesmeric Orb passed [EffectTarget.ControllerOfTriggeringEntity] and milled the Orb's own
 * controller on every untap instead of the untapping permanent's. A pipeline keyed to the wrong
 * player looks identical to a correct one in the golden snapshot, so nothing downstream can catch
 * it; failing here, at card-construction time, is the only place it *is* catchable.
 *
 * Every caller passes a compile-time-known target, so this throws during `CardDiscovery`/snapshot
 * construction — never mid-game.
 */
internal fun effectTargetToPlayer(target: EffectTarget): Player = when (target) {
    EffectTarget.Controller -> Player.You
    is EffectTarget.ContextTarget -> Player.ContextPlayer(target.index)
    is EffectTarget.BoundVariable -> Player.BoundVariable(target.name, target.description)
    is EffectTarget.PlayerRef -> target.player
    EffectTarget.ControllerOfTriggeringEntity -> Player.ControllerOfTriggeringEntity
    // "Destroy target creature. Its controller discards a card." (Assassin's Strike)
    EffectTarget.TargetController -> Player.ControllerOf("target")
    else -> error(
        "No Player reference for EffectTarget $target. Pipeline effects (mill, exileTop, the " +
            "Hand patterns) are keyed by Player, so a target with no mapping would silently " +
            "become 'you'. Add the mapping here rather than letting it default."
    )
}

private val ATTACHMENT_HOSTS: Set<EffectTarget> =
    setOf(EffectTarget.EnchantedCreature, EffectTarget.EquippedCreature, EffectTarget.EnchantedPermanent)

/**
 * Translate an [EffectTarget] to a [Chooser] for [SelectFromCollectionEffect].
 * The chooser determines which player makes the selection decision.
 */
internal fun effectTargetToChooser(target: EffectTarget): Chooser = when (target) {
    EffectTarget.Controller -> Chooser.Controller
    is EffectTarget.ContextTarget -> Chooser.TargetPlayer
    is EffectTarget.BoundVariable -> Chooser.TargetPlayer
    is EffectTarget.PlayerRef -> when (target.player) {
        is Player.You -> Chooser.Controller
        is Player.TargetOpponent -> Chooser.TargetPlayer
        is Player.AnOpponent, is Player.EachOpponent -> Chooser.Opponent
        // The opponent a preceding ChooseOpponent named (Ingenious Mastery's "they scry 2").
        is Player.ChosenOpponent -> Chooser.ChosenOpponent
        is Player.TriggeringPlayer -> Chooser.TriggeringPlayer
        // "Its owner" (e.g. Recoil: "Return target permanent to its owner's hand. Then that
        // player discards a card.") resolves to whoever owns the targeted permanent, which may be
        // the controller or an opponent. The discarding player chooses from their own hand, so
        // derive the chooser from the gathered cards rather than the spell's controller.
        is Player.OwnerOf -> when (target.player.entity) {
            is EffectTarget.ContextTarget, EffectTarget.TriggeringEntity, in ATTACHMENT_HOSTS -> Chooser.ControllerOfSelection
            else -> Chooser.Controller
        }
        // "Defending player discards three cards" (Mindstab Thrull): the discard is the defending
        // player's own choice from their own hand, so the chooser follows the acting player rather
        // than defaulting to the ability's controller — who is, by definition, the attacker.
        is Player.DefendingPlayer -> Chooser.DefendingPlayer
        // "Its controller discards a card" (Assassin's Strike): the target's controller picks from
        // their own hand — never the caster. Last-known controller once the target has left.
        is Player.ControllerOf -> when (target.player.entity) {
            is EffectTarget.ContextTarget -> Chooser.ControllerOfTarget
            in ATTACHMENT_HOSTS -> Chooser.ControllerOfSelection
            else -> Chooser.Controller
        }
        else -> Chooser.Controller
    }
    EffectTarget.TargetController -> Chooser.ControllerOfTarget
    else -> Chooser.Controller
}

/** The move and the player's instructions use the same destination. */
internal fun SearchDestination.toZone(entersTapped: Boolean = false): CardDestination.ToZone = when (this) {
    SearchDestination.HAND -> CardDestination.ToZone(Zone.HAND)
    SearchDestination.GRAVEYARD -> CardDestination.ToZone(Zone.GRAVEYARD)
    SearchDestination.TOP_OF_LIBRARY -> CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Top)
    SearchDestination.BATTLEFIELD -> CardDestination.ToZone(
        Zone.BATTLEFIELD, placement = if (entersTapped) ZonePlacement.Tapped else ZonePlacement.Default
    )
}

/** The resolving card offers its own paid cast. Madness gets its price from exile, miracle from [castUsing]. */
internal fun mayCastSelf(
    name: String,
    description: String,
    sourceRequiredZone: Zone? = null,
    castUsing: Keyword? = null
): GatedEffect = Effects.May(
    PipelineBuilder.namedPattern {
        val card = storeEntity(EffectTarget.Self, name = name)
        run(CastFromCollectionWithoutPayingCostEffect(from = card.key, payManaCost = true, castUsing = castUsing))
    },
    sourceRequiredZone = sourceRequiredZone,
    descriptionOverride = description
)
