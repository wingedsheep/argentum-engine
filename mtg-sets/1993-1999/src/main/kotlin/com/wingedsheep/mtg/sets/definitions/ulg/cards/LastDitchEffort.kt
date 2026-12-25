package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LastDitchEffort = card("Last-Ditch Effort") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Sacrifice any number of creatures. Last-Ditch Effort deals that much damage to any target."

    spell {
        val t = target(Targets.Any)
        effect = Effects.SacrificeAnyNumber(GameObjectFilter.Creature) then
            Effects.DealDamage(DynamicAmounts.permanentsSacrificedThisWay(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Dan Frazier"
        flavorText = "\"If you're gonna lose, at least make sure they don't win as much.\"\n—Jula, goblin raider"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/295f7fe0-0681-4b25-807f-30ed70ec78d5.jpg?1783946235"
        ruling("2004-10-04", "The creatures are chosen and sacrificed on resolution.")
        ruling("2004-10-04", "It deals one damage for each creature sacrificed.")
    }
}
