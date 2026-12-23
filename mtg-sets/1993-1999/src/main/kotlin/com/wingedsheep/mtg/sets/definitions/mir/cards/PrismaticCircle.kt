package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val PrismaticCircle = card("Prismatic Circle") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "As this enchantment enters, choose a color.\n" +
        "{1}: The next time a source of your choice of the chosen color would deal damage to you this " +
        "turn, prevent that damage."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(GameObjectFilter.Any.withChosenColor()),
            nextInstanceOnly = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d4e3de4-f173-4bcc-a5fb-089eee7108d3.jpg?1783947118"
    }
}
