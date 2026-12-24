package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Thunder Totem
 * {3}
 * Artifact
 * {T}: Add {W}.
 * {1}{W}{W}: This artifact becomes a 2/2 white Spirit artifact creature with flying and first
 * strike until end of turn.
 */
val ThunderTotem = card("Thunder Totem") {
    manaCost = "{3}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "{T}: Add {W}.\n" +
        "{1}{W}{W}: This artifact becomes a 2/2 white Spirit artifact creature with flying and first strike until end of turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{1}{W}{W}")
        effect = Effects.BecomeCreature(
            power = 2,
            toughness = 2,
            keywords = setOf(Keyword.FLYING, Keyword.FIRST_STRIKE),
            creatureTypes = setOf("Spirit"),
            addTypes = setOf("ARTIFACT"),
            colors = setOf(Color.WHITE.name),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "265"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fc332da-e93f-45b1-912c-06af41b412e9.jpg?1783943196"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
