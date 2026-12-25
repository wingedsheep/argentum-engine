package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RedemptorDreadnought = card("Redemptor Dreadnought") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Astartes Dreadnought"
    power = 4
    toughness = 4
    oracleText = "Fallen Warrior — As an additional cost to cast this spell, you may exile a creature card from " +
        "your graveyard.\n" +
        "Trample\n" +
        "Plasma Incinerator — Whenever this creature attacks, if a card is exiled with it, it gets +X/+X " +
        "until end of turn, where X is the power of the exiled card."

    keywordAbility(
        KeywordAbility.optionalAdditionalCost(
            Costs.additional.ExileCards(filter = GameObjectFilter.Creature, linkToSource = true)
        )
    )

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.LinkedExiledCardMatches(GameObjectFilter.Any.currentlyIn(Zone.EXILE))
        val power = DynamicAmounts.powerOf(EffectTarget.LinkedExiledCard())
        effect = Effects.ModifyStats(power, power, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Philip Helliwell"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73b09833-c60b-4818-baa6-0bee7558c6f8.jpg?1783920815"
    }
}
