package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KrovikanVampire = card("Krovikan Vampire") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 3
    toughness = 3
    oracleText = "At the beginning of each end step, if a creature dealt damage by this creature this turn died, " +
        "put that card onto the battlefield under your control. Sacrifice it when you lose control of this " +
        "creature."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        val damaged = GameObjectFilter.Any.wasDealtDamageBySourceThisTurn()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.creaturesDiedThisTurnMatching(damaged), ComparisonOperator.GTE, 1
        )
        effect = Effects.Pipeline {
            val slain = gather(
                CardSource.FromZone(Zone.GRAVEYARD, Player.Each, damaged.putIntoGraveyardFromBattlefieldThisTurn())
            )
            val returned = moveTracked(slain, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(
                Effects.CreateDelayedTrigger(
                    trigger = Triggers.or(Triggers.self.leaves(), Triggers.self.controlChanges(ControlChangeDirection.LOST)),
                    watchedTarget = EffectTarget.Self,
                    fireOnce = true,
                    expiry = DelayedTriggerExpiry.Never,
                    carry = listOf(returned),
                    effect = Effects.ForEachInCollection(returned, Effects.SacrificeTarget(EffectTarget.IterationEntity))
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/717c5dda-8e38-4c76-b241-685198402284.jpg?1783947499"
        ruling("2008-10-01", "If a creature that Krovikan Vampire dealt damage to that turn dies in response to the triggered ability, that creature card will be put onto the battlefield. Note that an appropriate creature must have died prior to the beginning of the end step in order for the ability to trigger in the first place.")
        ruling("2008-08-01", "Whoever controls Krovikan Vampire when the ability triggers will return the applicable cards to the battlefield under their control. It doesn’t matter who controlled it at the time the damage was dealt.")
        ruling("2008-08-01", "If Krovikan Vampire isn’t on the battlefield at the beginning of the end step, its ability won’t trigger. No cards will be returned to the battlefield, even if Krovikan Vampire dealt damage to some creatures that died that turn.")
        ruling("2004-10-04", "At the beginning of each end step, the game checks all creatures that died that turn to see if Krovikan Vampire had dealt damage to them during the turn. It doesn’t matter whether the damage was combat damage, and it doesn’t matter whether the damage was what caused the creatures to die.")
        ruling("2004-10-04", "If a creature Krovikan Vampire dealt damage to dies, then leaves the graveyard by some means, the game loses track of it. Krovikan Vampire’s ability won’t be able to return it to the battlefield, even if it’s put back into the graveyard before the end step.")
    }
}
