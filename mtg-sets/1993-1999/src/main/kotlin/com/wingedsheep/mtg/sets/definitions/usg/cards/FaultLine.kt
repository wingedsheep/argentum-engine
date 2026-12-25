package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FaultLine = card("Fault Line") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Fault Line deals X damage to each creature without flying and each player."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING),
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(Player.Each, Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "185"
        artist = "Ron Spencer"
        flavorText = "We live on the serpent's back.\n—Viashino saying"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cab4fd0e-9f84-4628-92a7-858ad8064531.jpg?1783946331"
    }
}
