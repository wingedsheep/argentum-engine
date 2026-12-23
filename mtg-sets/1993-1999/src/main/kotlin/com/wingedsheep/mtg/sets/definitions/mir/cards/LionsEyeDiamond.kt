package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LionsEyeDiamond = card("Lion's Eye Diamond") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Discard your hand, Sacrifice this artifact: Add three mana of any one color. Activate only as an " +
        "instant."

    activatedAbility {
        cost = Costs.Composite(Costs.DiscardHand, Costs.SacrificeSelf)
        manaAbility = true
        requiresPriority = true
        effect = Effects.AddAnyColorMana(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "307"
        artist = "Margaret Organ-Kean"
        flavorText = "Held in the lion's eye\n—Zhalfirin saying meaning \"caught in the moment of crisis\""
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63bacc32-d6ba-420c-9b49-299c08e5fb39.jpg?1783947041"
        ruling("2004-10-04", "The ability is a mana ability, so it is activated and resolves as a mana ability, but it can only be activated at times when you can cast an instant. Yes, this is a bit weird.")
    }
}
