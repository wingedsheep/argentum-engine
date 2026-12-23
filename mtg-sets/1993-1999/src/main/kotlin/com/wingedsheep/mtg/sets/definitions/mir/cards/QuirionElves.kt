package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice

val QuirionElves = card("Quirion Elves") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 1
    toughness = 1
    oracleText = "As this creature enters, choose a color.\n" +
        "{T}: Add {G}.\n" +
        "{T}: Add one mana of the chosen color."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChosenColor()
        manaAbility = true
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "234"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be9a64fb-1e8d-4ed8-b4c5-3d44db9c1d3b.jpg?1783947061"
    }
}
