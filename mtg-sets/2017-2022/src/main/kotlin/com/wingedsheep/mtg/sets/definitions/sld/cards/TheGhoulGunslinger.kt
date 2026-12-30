package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val TheGhoulGunslinger = card("The Ghoul, Gunslinger") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Zombie Mutant Rogue"
    power = 2
    toughness = 3
    oracleText = "First strike\n" +
        "Whenever The Ghoul or another nontoken Zombie or Mutant you control dies, target player gets two rad counters. If that player is you, create a Treasure token."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Any.sourceItself() or
                GameObjectFilter.Any.nontoken().withAnySubtype("Zombie", "Mutant").youControl()
        ).dies()
        val player = target(Targets.Player)
        effect = Effects.AddCounters(CounterType.RAD, 2, player) then
            Effects.If(Conditions.PlayerIs(player.asPlayer, Player.You), Effects.CreateTreasure())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2448"
        artist = "Josh Newton"
        flavorText = "\"Feo, fuerte, y formal.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7ed7d2c-c49b-4786-86eb-125863e874a2.jpg?1783904271"
    }
}
