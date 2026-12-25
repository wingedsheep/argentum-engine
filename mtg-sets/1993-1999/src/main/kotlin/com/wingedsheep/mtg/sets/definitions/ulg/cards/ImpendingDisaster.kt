package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImpendingDisaster = card("Impending Disaster") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if there are seven or more lands on the battlefield, sacrifice " +
        "this enchantment and destroy all lands."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Land).count(),
            ComparisonOperator.GTE, 7
        )
        effect = Effects.SacrificeTarget(EffectTarget.Self) then
            Effects.DestroyAll(GameObjectFilter.Land)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Pete Venters"
        flavorText = "\"The goblins are in charge of maintenance? Why not just set it on fire now and call it a day?\"\n—Whip Tongue, viashino technician"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44497303-9686-4810-bf0f-876dd9696cab.jpg?1783946235"
        ruling("2010-06-15", "If this card is not on the battlefield at the times its ability resolves, then you can’t sacrifice it. However, you still destroy all lands.")
        ruling("2004-10-04", "This ability does not trigger at all if there are not seven lands on the battlefield at the beginning of upkeep. It checks this number again when it is going to resolve and does not do anything if the land count is below 7.")
        ruling("2004-10-04", "The ability is not optional.")
    }
}
