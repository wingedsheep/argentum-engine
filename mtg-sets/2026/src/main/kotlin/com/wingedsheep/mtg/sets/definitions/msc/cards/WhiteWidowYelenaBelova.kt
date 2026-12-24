package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WhiteWidowYelenaBelova = card("White Widow, Yelena Belova") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Assassin Villain"
    power = 1
    toughness = 2
    oracleText = "Deathtouch\n" +
        "Whenever a creature you control with deathtouch deals combat damage to a player, put a +1/+1 " +
        "counter on it."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withKeyword(Keyword.DEATHTOUCH)).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "676"
        artist = "Smirtouille"
        flavorText = "\"Assassinations only happen to important people. It's a compliment!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dd6db74-1dba-4b66-8e54-9f876f16357c.jpg?1783903055"
    }
}
