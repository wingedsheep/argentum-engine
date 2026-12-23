package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val Undergrowth = card("Undergrowth") {
    manaCost = "{G}"
    colorIdentity = "RG"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, you may pay {2}{R}.\n" +
        "Prevent all combat damage that would be dealt this turn. If this spell's additional cost was " +
        "paid, this effect doesn't affect combat damage that would be dealt by red creatures."

    keywordAbility(KeywordAbility.OptionalAdditionalCost(
        manaCost = ManaCost.parse("{2}{R}"),
        displayPrefix = "Additional cost",
        declaredSlot = ChoiceSlot.ADDITIONAL_COST_PAID
    ))

    spell {
        effect = Effects.If(
            condition = Conditions.AdditionalCostWasPaid,
            then = Effects.PreventCombatDamageFrom(GameObjectFilter.Any.notColor(Color.RED)),
            otherwise = Effects.PreventAllCombatDamage()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102a"
        artist = "Pat Lewis"
        flavorText = "\"It is the work of sorcery. Burn it!\"\n—Taaveti of Kelsinko, Elvish Hunter"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9ade0829-8b90-4ed2-99f3-dd748e7706b8.jpg?1783947169"
        ruling("2004-10-04", "It means that red creatures still deal damage if you pay the additional cost.")
    }
}
