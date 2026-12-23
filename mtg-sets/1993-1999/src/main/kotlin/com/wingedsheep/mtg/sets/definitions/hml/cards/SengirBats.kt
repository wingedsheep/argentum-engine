package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SengirBats = card("Sengir Bats") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bat"
    power = 1
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever a creature dealt damage by this creature this turn dies, put a +1/+1 counter on this " +
        "creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57a"
        artist = "Dan Frazier"
        flavorText = "\"They are the eyes of the Baron, and they know your fears.\"\n—Ihsan's Shade"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c745c2c-4311-412d-a137-02bf6d106e46.jpg?1783947290"
    }
}
