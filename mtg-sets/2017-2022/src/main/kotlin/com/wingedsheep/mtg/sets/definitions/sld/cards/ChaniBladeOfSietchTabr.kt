package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalLandDrop
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChaniBladeOfSietchTabr = card("Chani, Blade of Sietch Tabr") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Double strike\n" +
        "You may play an additional land on each of your turns.\n" +
        "Landfall — Whenever a land you control enters, put a +1/+1 counter on target creature. If that land is a Desert, that creature gains vigilance, hexproof, and haste until end of turn."

    keywords(Keyword.DOUBLE_STRIKE)

    staticAbility {
        ability = GrantAdditionalLandDrop(count = 1)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature) then Effects.If(
            condition = Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Land.withSubtype("Desert")),
            then = Effects.GrantKeyword(Keyword.VIGILANCE, creature) then
                Effects.GrantKeyword(Keyword.HEXPROOF, creature) then
                Effects.GrantKeyword(Keyword.HASTE, creature)
        )
        description = "Landfall — Whenever a land you control enters, put a +1/+1 counter on target creature. " +
            "If that land is a Desert, that creature gains vigilance, hexproof, and haste until end of turn."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2916"
        artist = "Bastien L. Deharme"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6eb17c62-1ba0-4d5f-8947-ff04e09f0b84.jpg?1796205042"
    }
}
