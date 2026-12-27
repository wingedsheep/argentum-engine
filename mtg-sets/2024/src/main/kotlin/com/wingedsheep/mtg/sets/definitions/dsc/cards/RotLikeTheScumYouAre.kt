package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val RotLikeTheScumYouAre = card("Rot Like the Scum You Are") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, create a 2/2 green Ooze creature token, then put a number of +1/+1 counters on it equal to the number of lands your opponents control."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Ooze")
        ) then Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Land).count(),
            CollectionSlot.CreatedTokens.asTarget
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "355"
        artist = "Isis"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3352d8f-8c1f-4f97-9e06-b462bc69331b.jpg?1783909532"
    }
}
