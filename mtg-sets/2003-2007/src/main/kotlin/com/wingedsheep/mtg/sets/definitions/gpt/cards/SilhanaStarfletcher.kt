package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.TimingRule

val SilhanaStarfletcher = card("Silhana Starfletcher") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid Archer"
    power = 1
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "As this creature enters, choose a color.\n" +
        "{T}: Add one mana of the chosen color."

    keywords(Keyword.REACH)
    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChosenColor()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Alex Horley-Orlandelli"
        flavorText = "In light he finds both gift and weapon."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa9c7e09-8384-4866-af92-ba56bd307d9c.jpg"
    }
}
