package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WolverineClawsOut = card("Wolverine, Claws Out") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Berserker Hero"
    power = 2
    toughness = 5
    oracleText = "You may have Wolverine assign his combat damage as though he weren't blocked.\n" +
        "Whenever a Mutant you control attacks, double its power until end of turn."

    staticAbility {
        ability = AssignCombatDamageAsUnblocked()
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl().withSubtype("Mutant")).attacks()
        effect = Effects.ModifyStats(DynamicAmounts.triggeringPower(), DynamicAmounts.fixed(0), EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "737"
        artist = "Ryan Pancoast"
        flavorText = "\"Okay, suckers—you've taken your best shot! Now it's my turn!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/3/534a044c-a4a9-478c-ad74-060185b3cb01.jpg?1783903033"
    }
}
