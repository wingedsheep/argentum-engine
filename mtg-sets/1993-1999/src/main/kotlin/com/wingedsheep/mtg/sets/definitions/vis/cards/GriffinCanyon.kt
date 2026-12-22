package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GriffinCanyon = card("Griffin Canyon") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{T}: Untap target Griffin. If it's a creature, it gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        val griffin = target(TargetFilter.Permanent.withSubtype("Griffin"))
        effect = Effects.Untap(griffin) then Effects.If(
            condition = Conditions.EntityMatches(griffin, GameObjectFilter.Creature),
            then = Effects.ModifyStats(1, 1, griffin)
        )
        description = "{T}: Untap target Griffin. If it's a creature, it gets +1/+1 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Stuart Griffin"
        flavorText = "\"Where are falling feathers deadlier than falling rock?\"\n—*The One Thousand Questions*"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/705d8194-3ad0-41b7-ae32-9c0cd8cd46b9.jpg?1783946970"
        ruling("2004-10-04", "This can target an already untapped Griffin, and gives the bonus regardless.")
    }
}
