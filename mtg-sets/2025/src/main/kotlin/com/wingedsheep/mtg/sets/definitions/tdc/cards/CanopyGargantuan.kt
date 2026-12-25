package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CanopyGargantuan = card("Canopy Gargantuan") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dragon"
    power = 7
    toughness = 7
    oracleText = "Flying, ward {2}\n" +
        "At the beginning of your upkeep, put a number of +1/+1 counters on each other creature you " +
        "control equal to that creature's toughness."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(GroupFilter.OtherCreaturesYouControl) { creature ->
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.toughnessOf(creature), creature)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "John Tedrick"
        flavorText = "Its very presence forces nature to adapt."
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87736547-7534-4f0a-86e0-be9b0428be1e.jpg?1783907166"
    }
}
