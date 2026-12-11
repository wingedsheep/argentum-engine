package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCantBeCountered

/**
 * Gaea's Herald — {1}{G}
 * Creature — Elf
 * 1/1
 * Creature spells can't be countered.
 */
val GaeasHerald = card("Gaea's Herald") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf"
    oracleText = "Creature spells can't be countered."
    power = 1
    toughness = 1

    staticAbility {
        ability = GrantCantBeCountered(filter = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Dan Frazier"
        flavorText = "\"I bring word from Gaea. Fight on! She will never allow her children to die alone.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa52bc97-109a-4de5-b287-bce21dad6a9c.jpg?1783945613"
    }
}
