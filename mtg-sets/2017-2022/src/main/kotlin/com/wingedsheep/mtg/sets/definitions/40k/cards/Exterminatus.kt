package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Exterminatus = card("Exterminatus") {
    manaCost = "{5}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Sorcery"
    oracleText = "Nonland permanents your opponents control lose indestructible until end of turn.\n" +
        "Destroy all nonland permanents."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.NonlandPermanent.opponentControls()),
            Effects.RemoveKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity)
        ) then Effects.DestroyAll(GameObjectFilter.NonlandPermanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Games Workshop"
        flavorText = "\"Some may question your right to destroy ten billion people. Those who understand know that you have no right to let them live.\"\n—Exterminatus Extremis"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/196703b0-78bf-4f85-ae81-7335fe486982.jpg?1783920851"
    }
}
