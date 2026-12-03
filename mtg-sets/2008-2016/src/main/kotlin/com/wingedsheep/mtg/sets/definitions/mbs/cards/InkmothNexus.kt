package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Inkmoth Nexus — Mirrodin Besieged #145
 * Land
 * {T}: Add {C}.
 * {1}: This land becomes a 1/1 Phyrexian Blinkmoth artifact creature with flying and infect until
 * end of turn. It's still a land.
 *
 * The Mishra's Factory shape: BecomeCreature adds the Artifact card type alongside Creature while
 * keeping the base Land type, and grants flying + infect for the turn.
 */
val InkmothNexus = card("Inkmoth Nexus") {
    manaCost = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}: This land becomes a 1/1 Phyrexian Blinkmoth artifact creature with flying and infect until " +
        "end of turn. It's still a land. (It deals damage to creatures in the form of -1/-1 counters and " +
        "to players in the form of poison counters.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = 1,
            toughness = 1,
            keywords = setOf(Keyword.FLYING, Keyword.INFECT),
            creatureTypes = setOf("Phyrexian", "Blinkmoth"),
            addTypes = setOf(CardType.ARTIFACT.name),
            duration = Duration.EndOfTurn
        )
        description = "{1}: This land becomes a 1/1 Phyrexian Blinkmoth artifact creature with flying and " +
            "infect until end of turn. It's still a land."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "145"
        artist = "Jung Park"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec50c1c3-885e-47d3-ada7-cc0edbf09df1.jpg?1783941359"
        ruling(
            "2011-06-01",
            "If Inkmoth Nexus entered this turn and it's not a creature, it can be tapped for mana. If it " +
                "becomes a creature that turn, it can't attack or be tapped for mana."
        )
        ruling(
            "2011-06-01",
            "If you've controlled Inkmoth Nexus continuously since your most recent turn began and it becomes " +
                "a creature, it can attack or be tapped for mana."
        )
    }
}
