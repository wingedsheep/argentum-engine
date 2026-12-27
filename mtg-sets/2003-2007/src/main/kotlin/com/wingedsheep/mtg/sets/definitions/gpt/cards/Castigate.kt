package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Castigate = card("Castigate") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals their hand. You choose a nonland card from it and exile that card."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Patterns.Hand.revealHandAndExileChosen(target = opponent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Darrell Riche"
        flavorText = "\"We have no need for military might. We wield two of the sharpest swords ever forged: Faith in our left hand, Wealth in our right.\"\n—Vuliev of the Ghost Council"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/112c47e4-5ff8-4ea0-ac14-956e4b94119a.jpg"
    }
}
