package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DjinnOfInfiniteDeceits = card("Djinn of Infinite Deceits") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Djinn"
    power = 2
    toughness = 7
    oracleText = "Flying\n" +
        "{T}: Exchange control of two target nonlegendary creatures. You can't activate this ability " +
        "during combat."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.Not(Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false))
            )
        )
        val (first, second) = targets(TargetFilter.NonlegendaryCreature, count = 2)
        effect = Effects.ExchangeControl(first, second)
        description = "{T}: Exchange control of two target nonlegendary creatures. Activate only outside combat."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Robbie Trevino"
        flavorText = "The winds of change have a mind of their own."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55cd81fc-0f2a-4842-801c-22533f30bd8e.jpg?1783939683"
        ruling("2013-10-17", "You don’t have to control either target.")
        ruling("2013-10-17", "If one of the creatures is an illegal target when the ability resolves, the exchange won’t happen. If both creatures are illegal targets, the ability won’t resolve.")
        ruling("2013-10-17", "If the same player controls both creatures when the ability resolves, nothing happens.")
    }
}
