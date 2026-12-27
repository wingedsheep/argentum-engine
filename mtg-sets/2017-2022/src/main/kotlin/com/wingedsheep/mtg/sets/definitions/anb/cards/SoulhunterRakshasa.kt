package com.wingedsheep.mtg.sets.definitions.anb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SoulhunterRakshasa = card("Soulhunter Rakshasa") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 5
    oracleText = "This creature can't block.\n" +
        "When this creature enters, if you cast it from your hand, it deals 1 damage to target opponent for " +
        "each Swamp you control."

    staticAbility {
        ability = CantBlock()
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasCastFromHand
        val t = target(Targets.Opponent)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Swamp")).count(),
            t
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16537b4c-5dd8-4d38-a1ce-7ac803c3f48a.jpg?1792226914"
    }
}
