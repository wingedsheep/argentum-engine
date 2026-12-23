package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BalduvianConjurer = card("Balduvian Conjurer") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 2
    oracleText = "{T}: Target snow land becomes a 2/2 creature until end of turn. It's still a land."

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter(GameObjectFilter.Land.snow()))
        effect = Effects.AnimateLand(land, power = 2, toughness = 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Mark Tedin"
        flavorText = "\"The very lands of Balduvia are alive.\"\n—Arna Kennerüd, Skyknight"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b616963-fac0-451c-8df4-2cacc9466b17.jpg?1783947518"
        ruling("2008-10-01", "If an affected land later loses the supertype snow, Balduvian Conjurer’s effect doesn’t end. The land will remain a creature until end of turn.")
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
