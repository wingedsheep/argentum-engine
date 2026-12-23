package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HallowedGround = card("Hallowed Ground") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{W}{W}: Return target nonsnow land you control to its owner's hand."

    activatedAbility {
        cost = Costs.Mana("{W}{W}")
        val land = target(TargetFilter.LandYouControl.nonsnow())
        effect = Effects.ReturnToHand(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "29"
        artist = "Douglas Shuler"
        flavorText = "\"On this site where Kjeld's blood was spilled, let none raise a fist or deny a beggar.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b35c0f4-5633-4ea9-9bda-daaf787aebdd.jpg?1783947525"
    }
}
