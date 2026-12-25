package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Brainstone = card("Brainstone") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Draw three cards, then put two cards from your hand on top of " +
        "your library in any order."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.DrawCards(3) then Effects.Pipeline {
            val hand = gather(Zone.HAND)
            toLibraryTop(chooseExactly(2, hand))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "223"
        artist = "Drew Tucker"
        flavorText = "One day, it might provide a flash of insight that turns the tide of battle. Meanwhile, it looks lovely on an end table."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10b9a9f6-5be5-47aa-8e2f-576d06c5abb9.jpg?1783926805"
    }
}
