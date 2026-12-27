package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TavernScoundrel = card("Tavern Scoundrel") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rogue"
    power = 1
    toughness = 3
    oracleText = "Whenever you win a coin flip, create two Treasure tokens. (They're artifacts with \"{T}, Sacrifice this token: Add one mana of any color.\")\n" +
        "{1}, {T}, Sacrifice another permanent: Flip a coin."

    triggeredAbility {
        trigger = Triggers.you.flipsCoin(won = true)
        effect = Effects.CreateTreasure(2)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Permanent))
        effect = Effects.FlipCoin()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "144"
        artist = "Cynthia Sheppard"
        flavorText = "\"No refunds. I cheated you fair and square.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55082c8a-d792-4cd8-94b1-d80c65804463.jpg?1783926839"
    }
}
