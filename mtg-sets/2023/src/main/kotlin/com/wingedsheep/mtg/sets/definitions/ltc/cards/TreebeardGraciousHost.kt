package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TreebeardGraciousHost = card("Treebeard, Gracious Host") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Treefolk"
    power = 0
    toughness = 5
    oracleText = "Trample, ward {2}\n" +
        "When Treebeard enters, create two Food tokens.\n" +
        "Whenever you gain life, put that many +1/+1 counters on target Halfling or Treefolk."

    keywords(Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateFood(2)
    }

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        val t = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Halfling") or GameObjectFilter.Creature.withSubtype("Treefolk")))
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerLifeGained(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Campbell White"
        flavorText = "\"I go my own way, but your way may go along with mine for a while.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf6be41a-1acd-4668-8f13-ccd495fbc7bd.jpg?1783916014"
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
