package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CastTimeCreatureTypeSource
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CallerOfTheHunt = card("Caller of the Hunt") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human"
    oracleText = "As an additional cost to cast this spell, choose a creature type.\n" +
        "Caller of the Hunt's power and toughness are each equal to the number of creatures of the chosen " +
        "type on the battlefield."

    castTimeCreatureTypeChoice = CastTimeCreatureTypeSource.ANY

    dynamicStats(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.withChosenSubtype()).count())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "233"
        artist = "Clyde Caldwell"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0e8e1cf-0a47-4ce4-889a-091229d0e466.jpg?1783945928"
    }
}
