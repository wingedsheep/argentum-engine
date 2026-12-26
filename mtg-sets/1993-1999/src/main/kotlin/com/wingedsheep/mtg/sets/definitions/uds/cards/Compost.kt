package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Compost = card("Compost") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a black card is put into an opponent's graveyard from anywhere, you may draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.nontoken().withColor(Color.BLACK).ownedByOpponent())
            .changesZone(to = Zone.GRAVEYARD)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Douglas Shuler"
        flavorText = "A fruit must rot before its seed can sprout.\n—Yavimaya saying"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2523c403-0025-48c7-8ff1-e66ca27ee585.jpg?1783946063"
        ruling("2004-10-04", "The ability triggers on a black card being discarded, milled, or countered, as well as a black card going to the graveyard from the battlefield.")
    }
}
