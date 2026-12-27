package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val MutualEpiphany = card("Mutual Epiphany") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Mutual Epiphany, each player draws four cards. (Then planeswalk away from this phenomenon.)"

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(4))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "151"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be4da23c-bc51-4601-8f86-4e6f4eb27e6a.jpg?1783917213"
    }
}
