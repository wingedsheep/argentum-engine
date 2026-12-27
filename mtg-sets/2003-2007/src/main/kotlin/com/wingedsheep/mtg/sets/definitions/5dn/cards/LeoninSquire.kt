package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LeoninSquire = card("Leonin Squire") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Soldier"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, return target artifact card with mana value 1 or less from your " +
        "graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val artifact = target(TargetFilter.ArtifactInYourGraveyard.manaValueAtMost(1))
        effect = Effects.ReturnToHand(artifact)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Pete Venters"
        flavorText = "\"I may be kha, but without my soldiers, my people, I am nothing.\"\n—Raksha Golden Cub"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a5320ff-1fe6-492a-b27f-86a84a1768ed.jpg?1783944410"
    }
}
