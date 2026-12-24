package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Serenity = card("Serenity") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, destroy all artifacts and enchantments. They can't be regenerated."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DestroyAll(GameObjectFilter.ArtifactOrEnchantment, noRegenerate = true)
        description = "At the beginning of your upkeep, destroy all artifacts and enchantments. They can't be regenerated."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Cliff Nielsen"
        flavorText = "\"Just think of me as the storm before the calm.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dca975ab-b3ee-4584-9f92-860b4c2369f3.jpg?1783946746"
        ruling("2008-04-01", "Serenity's triggered ability destroys itself too.")
    }
}
