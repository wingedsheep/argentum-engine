package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val HedronFieldsOfAgadeem = card("Hedron Fields of Agadeem") {
    colorIdentity = ""
    typeLine = "Plane — Zendikar"
    oracleText = "Creatures with power 7 or greater can't attack or block.\nWhenever chaos ensues, create a 7/7 colorless Eldrazi creature token with annihilator 1. (Whenever it attacks, defending player sacrifices a permanent of their choice.)"

    val largeCreatures = GroupFilter(GameObjectFilter.Creature.powerAtLeast(7))

    staticAbility {
        ability = CantAttack(largeCreatures)
    }

    staticAbility {
        ability = CantBlock(largeCreatures)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateToken(
            7, 7, creatureTypes = setOf("Eldrazi"),
            numericKeywords = listOf(KeywordAbility.Numeric(Keyword.ANNIHILATOR, 1)),
            imageUri = "https://cards.scryfall.io/normal/front/c/9/c9d54def-823f-4997-b0eb-6c5e44de77bd.jpg?1783916656"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2588d0a3-0e63-4976-8fcc-cd6bc52b61aa.jpg?1783917225"
        ruling("2012-06-01", "A creature's power is checked when attackers or blockers are declared. Increasing the power of an attacking or blocking creature to 7 or greater won't remove that creature from combat.")
    }
}
