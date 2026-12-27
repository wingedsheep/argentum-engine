package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CullingSun = card("Culling Sun") {
    manaCost = "{2}{W}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Sorcery"
    oracleText = "Destroy each creature with mana value 3 or less."

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature.manaValueAtMost(3))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Daren Bader"
        flavorText = "\"Who truly runs this city? Look to the sky on hallowed days, and see whose sigil is stamped clearly onto the heavens.\"\n—Vuliev of the Ghost Council"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ec5a956-c846-46b6-91bd-37e4db542280.jpg"
    }
}
