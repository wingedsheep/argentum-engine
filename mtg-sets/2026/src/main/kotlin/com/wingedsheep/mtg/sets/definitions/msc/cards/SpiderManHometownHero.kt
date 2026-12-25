package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpiderManHometownHero = card("Spider-Man, Hometown Hero") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 5
    toughness = 4
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "When Spider-Man enters, target creature with power 2 or less can't be blocked this turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature.powerAtMost(2))
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "857"
        artist = "Thomas Chamberlain-Keen"
        flavorText = "\"Anyone who threatens NYC has to go through me.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76c448c7-58e3-480d-bbbb-7aa336fe7c9c.jpg?1783902990"
    }
}
