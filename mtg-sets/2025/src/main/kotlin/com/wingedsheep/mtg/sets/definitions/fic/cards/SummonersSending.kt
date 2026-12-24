package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SummonersSending = card("Summoner's Sending") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, you may exile target creature card from a graveyard. If you " +
        "do, create a 1/1 white Spirit creature token with flying. Put a +1/+1 counter on it if the exiled " +
        "card's mana value is 4 or greater."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.May(Effects.IfYouDo(Effects.Exile(t),
            Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Spirit"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/0/0/004f2ea4-0477-49b2-ad06-5aac7991103d.jpg?1783906143"
            ) then
                Effects.If(Conditions.CompareAmounts(DynamicAmounts.targetManaValue(), ComparisonOperator.GTE, 4), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, CollectionSlot.CreatedTokens.asTarget)),
            successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED)
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Yumi Yaoshida"
        flavorText = "The sending takes them to the Farplane, where they may rest in peace."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/8150be1a-4bac-4c67-9165-9d6fc04a69cc.jpg?1783906365"
        ruling("2025-06-06", "If the exiled card has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}
