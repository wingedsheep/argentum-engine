package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NyleasColossus = card("Nylea's Colossus") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment Creature — Giant"
    power = 6
    toughness = 6
    oracleText = "Constellation — Whenever this creature or another enchantment you control enters, double target " +
        "creature's power and toughness until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.powerOf(t), DynamicAmounts.toughnessOf(t), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Grzegorz Rutkowski"
        flavorText = "\"Those who seek my protection shall receive it.\"\n—Nylea, god of the hunt"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5cf50d41-02ce-4a39-b3a0-82ddd7277fca.jpg?1783934333"
        ruling("2018-07-13", "If an effect instructs you to “double” a creature’s power, that creature gets +X/+0, where X is its power as that effect begins to apply. Toughness is doubled similarly.")
        ruling("2018-07-13", "If a creature’s power is less than 0 when it’s doubled, instead that creature gets -X/-0, where X is how much less than 0 its power is. For example, if an effect has given Nylea’s Colossus -8/-0 so that it’s a -2/6 creature, doubling its power and toughness gives it -2/+6, and it will become a -4/12 until end of turn.")
    }
}
