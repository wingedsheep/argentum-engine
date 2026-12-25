package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FranklinRichardsAscendant = card("Franklin Richards, Ascendant") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 6
    toughness = 6
    oracleText = "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, discover " +
        "6. (Exile cards from the top of your library until you exile a nonland card with mana value 6 or " +
        "less. Cast it without paying its mana cost or put it into your hand. Put the rest on the bottom " +
        "in a random order.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.Discover(6)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Julia Vasilyeva"
        flavorText = "All alone in his room, a boy created a baby universe."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/0957b296-c34d-4193-9fe7-a339533ac121.jpg?1783903286"
    }
}
