package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheThanosCopter = card("The Thanos-Copter") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Vehicle"
    power = 5
    toughness = 5
    oracleText = "Flying, haste\n" +
        "When The Thanos-Copter enters, Vehicles you control become artifact creatures until end of turn.\n" +
        "Whenever a Vehicle you control deals combat damage to a player, draw a card.\n" +
        "Crew 2"

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Vehicle")), Effects.AddCardType("Creature", EffectTarget.IterationEntity, Duration.EndOfTurn))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl().withSubtype("Vehicle")).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "753"
        artist = "Paulius Daščioras"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fd703f5-32ee-47d6-a501-b45fb921e42f.jpg?1783903028"
    }
}
