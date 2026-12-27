package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BlinkmothNexus = card("Blinkmoth Nexus") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}: This land becomes a 1/1 Blinkmoth artifact creature with flying until end of turn. It's " +
        "still a land.\n" +
        "{1}, {T}: Target Blinkmoth creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.BecomeCreature(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Blinkmoth"),
            keywords = setOf(Keyword.FLYING),
            addTypes = setOf(CardType.ARTIFACT.name)
        )
        description = "Become a 1/1 Blinkmoth artifact creature with flying until end of turn"
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Blinkmoth")))
        effect = Effects.ModifyStats(1, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf51c665-7823-4d6a-b1da-8c2d93dae10b.jpg?1783944413"
        ruling("2020-08-07", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2020-08-07", "Blinkmoth Nexus can be the target of its last ability after activating its middle ability. Activating it after it has blocked a creature won't remove it from combat or stop it from dealing and being dealt combat damage.")
    }
}
