package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType

val VernalEquinox = card("Vernal Equinox") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Any player may cast creature and enchantment spells as though they had flash."

    staticAbility {
        ability = GrantFlashToSpellType(GameObjectFilter.Creature or GameObjectFilter.Enchantment)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "283"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bed69d2-f5fb-4173-b939-5abdb48b82b4.jpg?1783945916"
    }
}
