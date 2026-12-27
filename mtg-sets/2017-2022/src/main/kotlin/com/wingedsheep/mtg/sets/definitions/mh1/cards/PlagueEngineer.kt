package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PlagueEngineer = card("Plague Engineer") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Carrier"
    power = 2
    toughness = 2
    oracleText = "Deathtouch\n" +
        "As this creature enters, choose a creature type.\n" +
        "Creatures of the chosen type your opponents control get -1/-1."

    keywords(Keyword.DEATHTOUCH)

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = ModifyStats(
            -1, -1, GroupFilter(GameObjectFilter.Creature.opponentControls(), chosenSubtypeKey = "chosenCreatureType")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Nicholas Gregory"
        flavorText = "\"The lasting effects are invariably fatal.\"\n—Phyrexian progress notes"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f32b0e9-5eb2-4b26-8c06-5d4561f0295d.jpg?1783933124"
        ruling("2019-06-14", "You must choose an existing creature type, such as Sliver or Warrior. Card types such as artifact, and supertypes such as legendary or snow, can’t be chosen.")
        ruling("2019-06-14", "The choice of creature type is made as Plague Engineer enters the battlefield. Players can’t respond to this choice. The -1/-1 effect starts applying immediately.")
    }
}
