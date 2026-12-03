package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Plague Myr
 * {2}
 * Artifact Creature — Phyrexian Myr
 * 1/1
 *
 * Infect
 * {T}: Add {C}.
 */
val PlagueMyr = card("Plague Myr") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Myr"
    power = 1
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "{T}: Add {C}."

    keywords(Keyword.INFECT)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
        description = "{T}: Add {C}."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Efrem Palacios"
        flavorText = "They watch for a new master, one more sinister than the last."
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f932690-9a38-4a3f-8805-a192208152a3.jpg?1783941365"
    }
}
