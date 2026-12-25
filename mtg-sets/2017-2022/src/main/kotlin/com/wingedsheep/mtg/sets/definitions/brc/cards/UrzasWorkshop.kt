package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val UrzasWorkshop = card("Urza's Workshop") {
    colorIdentity = ""
    typeLine = "Land — Urza's"
    oracleText = "{T}: Add {C}.\n" +
        "Metalcraft — {T}: Add {C} for each Urza's land you control. Activate only if you control three or " +
        "more artifacts."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)))
        effect = Effects.AddColorlessMana(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Urza's")).count())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Alexander Forssberg"
        flavorText = "Urza eventually came to understand Tocasia's lessons on clarity of purpose. Perfection became his goal, and all other matters fell away in its pursuit."
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37c9b9d7-2fa7-4710-94bb-c55ee7bf598c.jpg?1783919712"
    }
}
