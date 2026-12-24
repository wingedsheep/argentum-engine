package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PendrellMists = card("Pendrell Mists") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "All creatures have \"At the beginning of your upkeep, sacrifice this creature unless you pay {1}.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.you.beginningOf(Step.UPKEEP)
                effect = Effects.PayOrSuffer(cost = Costs.pay.Mana("{1}"), suffer = SacrificeSelfEffect)
                description = "At the beginning of your upkeep, sacrifice this creature unless you pay {1}."
            },
            filter = GroupFilter.AllCreatures
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Andrew Robinson"
        flavorText = "As insubstantial—and as insistent—as appetite."
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b902b972-3a93-4e4e-aa77-02ada81e6b95.jpg?1783946741"
        ruling("2008-04-01", "When the ability resolves, you choose whether to sacrifice the creature or perform the other action. If you can’t perform the other action, then you must sacrifice the creature.")
        ruling("2008-04-01", "If the creature is no longer on the battlefield when the ability resolves, you may still perform the action if you want.")
    }
}
