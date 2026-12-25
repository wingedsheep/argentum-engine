package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpiritMirror = card("Spirit Mirror") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if there are no Reflection tokens on the battlefield, create a " +
        "2/2 white Reflection creature token.\n" +
        "{0}: Destroy target Reflection."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.AnyPlayerControls(GameObjectFilter.Permanent.token().withSubtype("Reflection"), negate = true)
        effect = Effects.CreateToken(2, 2, setOf(Color.WHITE), setOf("Reflection"))
    }

    activatedAbility {
        cost = Costs.Mana("{0}")
        val t = target(TargetFilter.Permanent.withSubtype("Reflection"))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a7089c9-70ba-4009-86a5-d4e322c00fba.jpg?1783946661"
        ruling("2004-10-04", "It checks if there are any Reflection tokens on the battlefield at the beginning of upkeep, and if there are it will not trigger at all. It will check again on resolution and will do nothing if a Reflection is on the battlefield at that time.")
    }
}
