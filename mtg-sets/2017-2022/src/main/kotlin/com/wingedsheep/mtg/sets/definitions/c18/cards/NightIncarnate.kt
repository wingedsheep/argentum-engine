package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val NightIncarnate = card("Night Incarnate") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 4
    oracleText = "Deathtouch\n" +
        "When this creature leaves the battlefield, all creatures get -3/-3 until end of turn.\n" +
        "Evoke {3}{B} (You may cast this spell for its evoke cost. If you do, it's sacrificed when it " +
        "enters.)"

    keywords(Keyword.DEATHTOUCH)

    evoke = "{3}{B}"

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Patterns.Group.modifyStatsForAll(-3, -3, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Anthony Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c665b8b7-166f-4651-9a76-9e89695343ee.jpg?1783934339"
        ruling("2018-07-13", "If a creature with evoke enters the battlefield without being cast, you won't have to sacrifice it.")
        ruling("2018-07-13", "Evoke is an alternative cost to cast the spell with evoke. It can't be combined with other alternative costs, such as casting a spell \"without paying its mana cost.\"")
        ruling("2018-07-13", "The ability that causes you to sacrifice an evoked creature is a triggered ability. Players may respond to this triggered ability while the creature is still on the battlefield.")
        ruling("2018-07-13", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as an evoke cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}
