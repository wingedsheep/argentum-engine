package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DemolisherSpawn = card("Demolisher Spawn") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment Creature — Horror"
    power = 7
    toughness = 7
    oracleText = "Trample, haste\n" +
        "Delirium — Whenever this creature attacks, if there are four or more card types among cards in " +
        "your graveyard, other attacking creatures get +4/+4 until end of turn."

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.Delirium()
        effect = Patterns.Group.modifyStatsForAll(4, 4, GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Nino Is"
        flavorText = "It rips through the Hauntwoods like a chainsaw, leaving a crushed and bloody trail behind."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16b97600-e4cf-4b9e-8f2d-2eb74298eb54.jpg?1783909657"
    }
}
