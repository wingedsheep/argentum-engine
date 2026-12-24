package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val GallifreyCouncilChamber = card("Gallifrey Council Chamber") {
    colorIdentity = ""
    typeLine = "Legendary Land"
    oracleText = "When Gallifrey Council Chamber enters, surveil 1. (Look at the top card of your library. You may " +
        "put that card into your graveyard.)\n" +
        "{T}: Add {C}.\n" +
        "{T}: Add one mana of any color. Spend this mana only to cast a Time Lord or Alien spell or " +
        "activate an ability of a Time Lord or Alien."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Surveil(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(restriction = ManaRestriction.AnyOf(listOf(
            ManaRestriction.SubtypeSpellsOrAbilitiesOnly("Time Lord"),
            ManaRestriction.SubtypeSpellsOrAbilitiesOnly("Alien")
        )))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "188"
        artist = "Lixin Yin"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83d990f5-a7b7-4482-95e6-b03a397192e2.jpg?1783914611"
    }
}
