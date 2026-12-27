package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/** The exiled card records the battlefield object it haunts, independent of either card's controller. */
const val HAUNTED_CREATURE = "hauntedCreature"

/**
 * Haunt with the same [payoff] on entry (or spell resolution) and when the haunted creature dies.
 * Each invocation declares fresh targets and modes. The exile trigger targets separately, so a
 * creature isn't needed to cast a spell with haunt, and an illegal haunt target leaves the card
 * in its graveyard.
 */
fun CardBuilder.haunt(payoff: CardEffectBuilder.() -> Unit) {
    require(typeLine.isNotBlank()) { "Set typeLine before haunt { }: it decides which abilities the card gets" }
    if (TypeLine.parse(typeLine).isPermanent) {
        triggeredAbility {
            trigger = Triggers.self.enters()
            payoff()
        }
        triggeredAbility {
            trigger = Triggers.self.dies()
            exileHauntingCreature()
        }
    } else {
        spell {
            payoff()
            // Install this watcher only on resolution. A countered spell never gets here, and a
            // replacement sending it elsewhere never makes the watched stack-to-graveyard move.
            val spellEffect = requireEffect("Haunt spell")
            val hauntTrigger = Effects.CreateDelayedTrigger(
                trigger = Triggers.self.changesZone(from = Zone.STACK, to = Zone.GRAVEYARD),
                watchedTarget = EffectTarget.Self,
                fireOnce = true,
            ) { exileHauntingCreature() }
            effect = (spellEffect then hauntTrigger).copy(
                descriptionOverride = "${spellEffect.description.trimEnd('.')}. Haunt.",
            )
        }
    }

    triggeredAbility {
        triggerZone = Zone.EXILE
        // Only the original target must be a creature. A haunted animated land remains
        // haunted when the animation ends and still triggers this on going to the graveyard.
        trigger = Triggers.a(GameObjectFilter.Any).dies(recordedAs = HAUNTED_CREATURE)
        payoff()
        description = "When the creature this card haunts dies, " +
            requireEffect("Haunt payoff").description.replaceFirstChar { it.lowercase() }
    }
}

private fun TargetedEffectBuilder.exileHauntingCreature() {
    val creature = target(TargetFilter.Creature)
    effect = Effects.Pipeline(descriptionOverride = "Haunt — Exile this card haunting target creature.") {
        val card = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
        val exiled = moveTracked(card, CardDestination.ToZone(Zone.EXILE, Player.OwnerOfTriggeringEntity))
        // Record only on the new exile object. If the card left its graveyard in response,
        // there is no such object and the target isn't haunted.
        run(Effects.RecordSourceObjects(gather(CardSource.Entity(creature)), HAUNTED_CREATURE, on = exiled.asTarget))
    }
}
