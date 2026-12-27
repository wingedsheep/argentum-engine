package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.references.Player

val PlaneboundAccomplice = card("Planebound Accomplice") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 3
    oracleText = "{R}: You may put a planeswalker card from your hand onto the battlefield. Sacrifice it at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.May(Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Planeswalker)
            val chosen = chooseExactly(1, cards)
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.CreateDelayedTrigger(
                step = Step.END, expiry = DelayedTriggerExpiry.Never, fireOnce = true,
                effect = Effects.SacrificeTarget(chosen.asTarget), carry = listOf(chosen)
            ))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Paul Scott Canavan"
        flavorText = "\"Told you I had friends.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85fb9418-a22b-4f92-b494-f68c29bcb92a.jpg?1783933107"
        ruling("2019-06-14", "At the beginning of the next end step, you’ll sacrifice the planeswalker if it’s still on the battlefield, even if Planebound Accomplice has left the battlefield.")
    }
}
