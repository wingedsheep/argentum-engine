package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val TeamTransmitter = card("Team Transmitter") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a Hero you control enters, you gain 1 life.\n" +
        "{T}: Add one mana of any color."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl().withSubtype("Hero")).enters()
        effect = Effects.GainLife(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "573"
        artist = "Eglė Mosakaitė"
        flavorText = "No matter where they are or what they're doing, when the signal activates, the Avengers assemble."
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a08a1b6-2319-4a1d-be13-411989dd2ac2.jpg?1783903091"
    }
}
