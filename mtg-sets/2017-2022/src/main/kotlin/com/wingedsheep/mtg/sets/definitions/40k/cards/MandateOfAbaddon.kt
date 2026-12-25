package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MandateOfAbaddon = card("Mandate of Abaddon") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose target creature you control. Destroy all creatures with power less than that creature's " +
        "power."

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.DestroyAll(GameObjectFilter.Creature.powerLessThanEntity(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Games Workshop"
        flavorText = "\"I am the Arch-fiend, the Despoiler of Worlds, and by my hands shall the false Emperor fall.\"\n—Abaddon the Despoiler"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b63fa88b-a177-49b7-a583-a0a041313f77.jpg?1783920921"
        ruling("2022-10-07", "If the chosen creature is an illegal target as Mandate of Abaddon tries to resolve, it will be removed from the stack and no creatures will be destroyed.")
    }
}
