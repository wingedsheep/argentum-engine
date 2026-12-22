package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val QuirionDruid = card("Quirion Druid") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 1
    toughness = 2
    oracleText = "{G}, {T}: Target land becomes a 2/2 green creature that's still a land. (This effect lasts " +
        "indefinitely.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap)
        val land = target(TargetFilter.Land)
        effect = Effects.BecomeCreature(
            target = land,
            power = 2,
            toughness = 2,
            colors = setOf("GREEN"),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "John Matson"
        flavorText = "\"The land has been gracious enough to let you tread upon her for years. That privilege is about to end.\"\n—Liefellen, Quirion exarch"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8ca5319a-5c26-487f-ba87-d317633122ba.jpg?1783946981"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
