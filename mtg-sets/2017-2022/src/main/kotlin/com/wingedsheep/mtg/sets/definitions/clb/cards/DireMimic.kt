package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val DireMimic = card("Dire Mimic") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Treasure"
    oracleText = "Flash\n" +
        "{T}, Sacrifice this artifact: Add one mana of any color.\n" +
        "{3}: This artifact becomes a Shapeshifter artifact creature with base power and toughness 5/5 " +
        "until end of turn."

    keywords(Keyword.FLASH)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.BecomeCreature(power = 5, toughness = 5, creatureTypes = setOf("Shapeshifter"))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "310"
        artist = "Igor Kieryluk"
        flavorText = "Sometimes the closet *is* the monster."
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e29bae1-0643-4781-9edc-50a8e6d1a3a1.jpg?1783922678"
        ruling("2022-06-10", "Dire Mimic is still a Treasure after its last ability resolves, but Treasure is an artifact type, never a creature type.")
        ruling("2022-06-10", "If an effect refers to a Treasure, it means any Treasure artifact, not just a Treasure artifact token.")
    }
}
