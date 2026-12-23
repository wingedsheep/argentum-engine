package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlindFury = card("Blind Fury") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "All creatures lose trample until end of turn. If a creature would deal combat damage to a " +
        "creature this turn, it deals double that damage to that creature instead."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.RemoveKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity)
        ) then Effects.DoubleDamageThisTurn(
            EventPattern.DamageEvent(
                source = GameObjectFilter.Creature,
                recipient = Recipient.AnyCreature,
                damageType = DamageType.Combat
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "158"
        artist = "John Coulthart"
        flavorText = "\"Tell me . . . have you ever sung the Song of Blood?\"\n—Purraj of Urborg"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0ff91a17-0a5f-456f-a431-8505ba29e679.jpg?1783947084"
    }
}
