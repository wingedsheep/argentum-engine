package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Jund Charm
 * {B}{R}{G}
 * Instant
 * Choose one —
 * • Exile target player's graveyard.
 * • Jund Charm deals 2 damage to each creature.
 * • Put two +1/+1 counters on target creature.
 *
 * The Alara charm cycle's `modal(chooseCount = 1)` shape. Mode one is Rakdos Charm's gather →
 * exile pipeline over the targeted player's graveyard; mode two is Fuel the Flames'
 * [Effects.ForEachInGroup] sweep of [Effects.DealDamage]; mode three is [Effects.AddCounters].
 */
val JundCharm = card("Jund Charm") {
    manaCost = "{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Exile target player's graveyard.\n" +
        "• Jund Charm deals 2 damage to each creature.\n" +
        "• Put two +1/+1 counters on target creature."

    spell {
        modal(chooseCount = 1) {
            mode("Exile target player's graveyard") {
                val player = target(Targets.Player)
                effect = Effects.Pipeline {
                    val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, player.asPlayer))
                    exile(graveyard, player.asPlayer)
                }
            }
            mode("Jund Charm deals 2 damage to each creature") {
                effect = Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Creature),
                    Effects.DealDamage(2, EffectTarget.IterationEntity),
                )
            }
            mode("Put two +1/+1 counters on target creature") {
                val t = target(TargetFilter.Creature)
                effect = Effects.AddCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 2, target = t)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "175"
        artist = "Brandon Kitkouski"
        flavorText = "Jund pulses with raw energy, waiting for shamans to shape it into useful form."
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a0ddf00-926c-4283-a8b2-daa02fa99b8b.jpg?1783942544"
        ruling("2008-10-01", "You can choose a mode only if you can choose legal targets for that mode. If you can't choose legal targets for any of the modes, you can't cast the spell.")
        ruling("2008-10-01", "While the spell is on the stack, treat it as though its only text is the chosen mode. The other two modes are treated as though they don't exist. You don't choose targets for those modes.")
        ruling("2008-10-01", "If this spell is copied, the copy will have the same mode as the original.")
    }
}
