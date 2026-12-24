package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val ColfenorTheLastYew = card("Colfenor, the Last Yew") {
    manaCost = "{3}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Treefolk Shaman"
    power = 3
    toughness = 7
    oracleText = "Reach, vigilance\n" +
        "Whenever Colfenor or another creature you control dies, return up to one other target creature " +
        "card with lesser toughness from your graveyard to your hand."

    keywords(Keyword.REACH, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
        val t = target(TargetFilter(
            GameObjectFilter.Creature.ownedByYou().compareNumericProperty(
                CardNumericProperty.TOUGHNESS, ComparisonOperator.LT, DynamicAmounts.triggeringToughness(),
            ),
            zone = Zone.GRAVEYARD,
            excludeTriggeringEntity = true,
        ), optional = true)
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "274"
        artist = "Filip Burburan"
        flavorText = "\"To reach my age, you must know when to bend with the winds and when to stand tall.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afa3b31a-b52a-43c0-9084-e0535e1bd871.jpg?1783928775"
        ruling("2020-11-10", "Colfenor's last ability can't target the creature card whose death caused the ability to trigger, but if two or more creatures die at the same time, each can be the target of the ability caused by one of the others.")
        ruling("2020-11-10", "Use the toughness of the dying creature as it last existed on the battlefield and the toughness of the creature cards in your graveyard to determine which of those cards are legal targets.")
        ruling("2020-11-10", "If Colfenor dies at the same time as another creature you control, its last ability triggers for each of them.")
    }
}
