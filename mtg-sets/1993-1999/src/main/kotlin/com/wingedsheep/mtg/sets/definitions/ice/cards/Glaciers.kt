package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Glaciers = card("Glaciers") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you pay {W}{U}.\n" +
        "All Mountains are Plains."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{W}{U}"),
            suffer = SacrificeSelfEffect
        )
    }

    staticAbility {
        ability = SetLandTypesForGroup(
            filter = GroupFilter(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN)),
            landTypes = setOf("Plains")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "294"
        artist = "Mark Tedin"
        flavorText = "\"Even the highest mountain can be ground to dust.\"\n—Lucilde Fiksdotter, Leader of the Order of the White Shield"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b86e159b-ecf1-4b4a-9041-4e97fdf935e5.jpg?1783947465"
    }
}
