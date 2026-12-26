package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianNegator = card("Phyrexian Negator") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Horror"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Whenever this creature is dealt damage, sacrifice that many permanents."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.Sacrifice(GameObjectFilter.Permanent, DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "John Zeleznik"
        flavorText = "They exist to cease."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45a02d67-5931-49ae-a28e-57aa6f9c7f83.jpg?1783946072"
        ruling("2004-10-04", "Sacrificing this card does not prevent you from having to make the other sacrifices.")
    }
}
