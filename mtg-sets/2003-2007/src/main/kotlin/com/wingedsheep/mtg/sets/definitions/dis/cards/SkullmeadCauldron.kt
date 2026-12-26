package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SkullmeadCauldron = card("Skullmead Cauldron") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: You gain 1 life.\n" +
        "{T}, Discard a card: You gain 3 life."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GainLife(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.DiscardCard)
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "Martina Pilcerova"
        flavorText = "Once tasted, the flavor of skullmead lingers in the throat, a secret brand of guilt for those who partake in forbidden pleasures."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d8567c5-d068-42bb-a593-3849e65e29c0.jpg?1783943380"
    }
}
