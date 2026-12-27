package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScaledHulk = card("Scaled Hulk") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Whenever you cast a Spirit or Arcane spell, this creature gets +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "143"
        artist = "Arnie Swekel"
        flavorText = "\"Say, what rhymes with 'run for your lives'?\"\n—Ku-Ku, akki poet"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b27457e-2c40-4983-9680-b7292db4c668.jpg?1783944180"
    }
}
