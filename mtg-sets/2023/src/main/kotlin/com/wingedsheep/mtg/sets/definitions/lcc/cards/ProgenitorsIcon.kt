package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val ProgenitorsIcon = card("Progenitor's Icon") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a creature type.\n" +
        "{T}: Add one mana of any color.\n" +
        "{T}: The next spell of the chosen type you cast this turn can be cast as though it had flash."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GrantFlashToNextSpell(GameObjectFilter.Any.withChosenSubtype())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Stella Spente"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5e04597-c1b6-4561-aba2-5a8c3185463d.jpg?1783913914"
        ruling("2023-11-10", "If Progenitor's Icon is somehow on the battlefield without a chosen type, its last ability won't do anything.")
    }
}
