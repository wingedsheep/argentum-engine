package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider

val Biophagus = card("Biophagus") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Tyranid Wizard"
    power = 1
    toughness = 3
    oracleText = "Genomic Enhancement — {T}: Add one mana of any color. If this mana is spent to cast a creature " +
        "spell, that creature enters with an additional +1/+1 counter on it."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(
            riders = setOf(ManaSpellRider.EntersWithCountersWhenSpent(GameObjectFilter.Creature))
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87★"
        artist = "Thea Dumitriu"
        flavorText = "\"We guarantee you that within a week, you will feel like a new man.\"\n—Galaxos Klynesmith, biophagus"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8c2a5b2-9c29-4f00-9d29-f18dce3b3c0b.jpg?1783920881"
        ruling("2022-10-07", "If Biophagus's ability produces more than one mana, perhaps due to an effect such as that of Mana Reflection, each creature cast with that mana will enter the battlefield with an additional +1/+1 counter. If all of that mana is spent on the same creature, it will enter the battlefield with that many additional +1/+1 counters.")
    }
}
