package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BalduvianFrostwaker = card("Balduvian Frostwaker") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{U}, {T}: Target snow land becomes a 2/2 blue Elemental creature with flying. It's still a land."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val land = target(TargetFilter(GameObjectFilter.Land.snow()))
        // "It's still a land": the land keeps the creature types it has (CR 205.1b), so Elemental is added.
        effect = Effects.BecomeCreature(
            target = land,
            power = 2,
            toughness = 2,
            keywords = setOf(Keyword.FLYING),
            colors = setOf(Color.BLUE.name),
            duration = Duration.Permanent,
        ) then Effects.AddCreatureType("Elemental", land, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Stephen Tappin"
        flavorText = "\"Whether frozen or fertile, the land is our ally. It awaits the call to battle.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18096cdb-0ba9-41e0-b597-c5ed819e7497.jpg?1783943362"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
        ruling("2006-07-15", "Balduvian Frostwaker’s effect has no duration. The snow land is a creature as long as it’s on the battlefield.")
        ruling("2006-07-15", "If an affected land later loses the supertype snow, Balduvian Frostwaker’s effect doesn’t end. The land will remain a creature.")
    }
}
