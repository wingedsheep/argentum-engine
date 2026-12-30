package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BaronVladimirHarkonnen = card("Baron Vladimir Harkonnen") {
    manaCost = "{3}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Noble"
    power = 3
    toughness = 5
    oracleText = "Whenever an opponent sacrifices a nontoken creature, you draw a card.\n" +
        "{T}, Sacrifice another legendary creature: Target opponent sacrifices a nontoken creature of their choice and loses 3 life."

    triggeredAbility {
        trigger = Triggers.anOpponent.sacrifices(GameObjectFilter.Creature.nontoken())
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Creature.legendary()))
        val opponent = target(Targets.Opponent)
        effect = Effects.Sacrifice(GameObjectFilter.Creature.nontoken(), target = opponent) then
            Effects.LoseLife(3, opponent)
        description = "{T}, Sacrifice another legendary creature: Target opponent sacrifices a nontoken creature of their choice and loses 3 life."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2915"
        artist = "Bastien L. Deharme"
        flavorText = "\"When is a gift not a gift?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90923093-b29e-44d6-8e86-7e7c12dd3c92.jpg?1796205034"
    }
}
