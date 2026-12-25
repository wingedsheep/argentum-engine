package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DailyBugleNewspaper = card("Daily Bugle Newspaper") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Draw a card, then discard a card. Create a Treasure token. (It's an artifact with \"{T}, " +
        "Sacrifice this token: Add one mana of any color.\")"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.DrawCards(1) then Effects.Discard(1) then Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "749"
        artist = "Jason Smith"
        flavorText = "\"How can the public be sure there wasn't any pineapple on there as well?\"\n—J. Jonah Jameson"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46155477-758e-47a0-9fb9-dec7869978d9.jpg?1783903029"
    }
}
