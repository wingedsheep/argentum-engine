package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulbond
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DoomWeaver = card("Doom Weaver") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spider Horror"
    power = 1
    toughness = 8
    oracleText = "Reach\n" +
        "Soulbond (You may pair this creature with another unpaired creature when either enters. They " +
        "remain paired for as long as you control both of them.)\n" +
        "As long as Doom Weaver is paired with another creature, each of those creatures has \"When this " +
        "creature dies, draw cards equal to its power.\""

    keywords(Keyword.REACH)

    soulbond()

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dies(),
                effect = Effects.DrawCards(DynamicAmounts.triggeringPower())
            ),
            filter = GroupFilter.soulbondPair()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08c79a77-810d-4ee2-8afc-18ddfba41ad1.jpg?1783924996"
        ruling("2021-11-19", "Use the creature's power as it last existed on the battlefield to determine how many cards to draw.")
    }
}
