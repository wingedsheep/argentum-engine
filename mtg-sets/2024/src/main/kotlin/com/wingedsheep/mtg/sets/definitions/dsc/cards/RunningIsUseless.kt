package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction

val RunningIsUseless = card("Running Is Useless") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, choose any number of creatures with different mana values. Destroy those creatures."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val chosen = chooseAnyNumber(
                from = gather(GameObjectFilter.Creature),
                restrictions = listOf(SelectionRestriction.OnePerManaValue),
                prompt = "Choose creatures with different mana values",
                selectedLabel = "Destroy"
            )
            destroy(chosen)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "356"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20b0d2ea-2777-4e7a-b883-c8a525744420.jpg?1783909533"
        ruling("2024-09-20", "You don't choose creatures until the ability is resolving.")
    }
}
