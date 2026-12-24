package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AndurilNarsilReforged = card("Andúril, Narsil Reforged") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Ascend (If you control ten or more permanents, you get the city's blessing for the rest of the " +
        "game.)\n" +
        "Whenever equipped creature attacks, put a +1/+1 counter on each creature you control. If you have " +
        "the city's blessing, put two +1/+1 counters on each creature you control instead.\n" +
        "Equip {3}"

    keywords(Keyword.ASCEND)

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.If(
            Conditions.YouHaveCitysBlessing,
            Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.IterationEntity)),
            Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "491"
        artist = "Jason Rainville"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b33c91d2-020e-45a1-aef6-187484a7cb51.jpg?1783914203"
        ruling("2023-11-03", "If you control ten permanents but don't control a permanent or resolving spell with ascend, you don't get the city's blessing. For example, if you control ten permanents, lose control of two, then cast Andúril, Narsil Reforged, you won't have the city's blessing.")
        ruling("2023-11-03", "Once you have the city's blessing, you have it for the rest of the game, even if you lose control of some or all your permanents. The city's blessing isn't a permanent itself and can't be removed by any effect.")
        ruling("2023-11-03", "If your tenth permanent enters the battlefield and then a permanent leaves the battlefield immediately afterwards (most likely due to the \"legend rule\" or due to being a creature with 0 toughness), you get the city's blessing before it leaves the battlefield.")
        ruling("2023-11-03", "Ascend on a permanent isn't a triggered ability and doesn't use the stack. Players can respond to a spell that will give you your tenth permanent, but they can't respond to you getting the city's blessing once you control that tenth permanent. This means that if your tenth permanent is a land you play, players can't respond before you get the city's blessing.")
        ruling("2023-11-03", "A permanent is any object on the battlefield, including tokens and lands. Spells and emblems aren't permanents.")
    }
}
