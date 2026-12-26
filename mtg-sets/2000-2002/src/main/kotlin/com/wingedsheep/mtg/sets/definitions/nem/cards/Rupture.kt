package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Rupture = card("Rupture") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Sacrifice a creature. Rupture deals damage equal to that creature's power to each creature " +
        "without flying and each player."

    spell {
        val power = DynamicAmounts.totalPowerSacrificedThisWay()
        effect = Effects.SacrificeOwn(GameObjectFilter.Creature) then
            Effects.ForEachInGroup(
                GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING),
                Effects.DealDamage(power, EffectTarget.IterationEntity)
            ) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(power, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Gao Yan"
        flavorText = "All creatures have an inner fire. Releasing it can be dangerous."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db53c1fb-3641-44a3-b0b4-b7b2ba993646.jpg?1783945817"
    }
}
