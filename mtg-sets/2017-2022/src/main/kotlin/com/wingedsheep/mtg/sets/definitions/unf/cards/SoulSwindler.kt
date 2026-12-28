package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val SoulSwindler = card("Soul Swindler") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon Employee"
    power = 5
    toughness = 3
    oracleText = "As long as you've visited an Attraction this turn, this creature has indestructible. (Damage and effects that say \"destroy\" don't destroy it.)\n" +
        "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Filters.Self),
            condition = Conditions.CompareAmounts(DynamicAmounts.attractionsVisitedThisTurn(), ComparisonOperator.GTE, 1)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Alexander Mokhov"
        flavorText = "\"Three tries to decide your fate! Fabulous prizes! Probably no untold torment!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89d07a8e-2880-40bd-a80b-c8d938a3761b.jpg?1783920576"
    }
}
