package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GravenDominator = card("Graven Dominator") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gargoyle"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Haunt (When this creature dies, exile it haunting target creature.)\n" +
        "When this creature enters or the creature it haunts dies, each other creature has base power and toughness 1/1 until end of turn."

    keywords(Keyword.FLYING)

    haunt {
        effect = Effects.ForEachInGroup(GroupFilter.AllOtherCreatures) {
            Effects.SetBasePowerAndToughness(1, 1, it)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6dc44f8-ff1d-4c5a-971d-c3ce9a65f35d.jpg"
        ruling("2006-02-01", "If Night of Souls' Betrayal is on the battlefield when Graven Dominator's ability resolves, all other creatures will become 0/0 and die.")
        ruling("2009-10-01", "The effect from the ability overwrites other effects that set power and/or toughness if and only if those effects existed before the ability resolved. It will not overwrite effects that modify power or toughness (whether from a static ability, counters, or a resolved spell or ability), nor will it overwrite effects that set power and toughness which come into existence after the ability resolves. Effects that switch the creature's power and toughness are always applied after any other power or toughness changing effects, including this one, regardless of the order in which they are created.")
    }
}
