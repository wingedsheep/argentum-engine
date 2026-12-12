package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Nimbus Maze
 * Land
 *
 * {T}: Add {C}.
 * {T}: Add {W}. Activate only if you control an Island.
 * {T}: Add {U}. Activate only if you control a Plains.
 *
 * The coloured abilities look for the land *type*, so a nonbasic Island or Plains turns them on.
 */
val NimbusMaze = card("Nimbus Maze") {
    manaCost = ""
    colorIdentity = "WU"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{T}: Add {W}. Activate only if you control an Island.\n" +
        "{T}: Add {U}. Activate only if you control a Plains."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControl(GameObjectFilter.Land.withSubtype("Island"))
            )
        )
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControl(GameObjectFilter.Land.withSubtype("Plains"))
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "178"
        artist = "Jason Chan"
        flavorText = "To find its center is to find one's own."
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80d1f953-9403-4e0a-b8e1-3f7d928a2834.jpg"
    }
}
