package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LaquatussCreativity = card("Laquatus's Creativity") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player draws cards equal to the number of cards in their hand, then discards that many cards."

    spell {
        val t = target(Targets.Player)
        val size = DynamicAmounts.storedNumber("handSize")
        effect = Effects.StoreNumber("handSize", DynamicAmounts.count(t.asPlayer, Zone.HAND)) then
            Effects.DrawCards(size, t) then Effects.Discard(size, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Don Hazeltine"
        flavorText = "One never knows when inspiration will bubble up."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dcd48c28-bfa3-4eca-8e1a-f72d785b2ab9.jpg?1783945259"
    }
}
