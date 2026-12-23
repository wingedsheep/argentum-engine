package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HailStorm = card("Hail Storm") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Hail Storm deals 2 damage to each attacking creature and 1 damage to you and each creature you " +
        "control."

    spell {
        effect = Effects.ForEachInGroup(
            filter = GroupFilter.AttackingCreatures,
            effect = Effects.DealDamage(2, EffectTarget.IterationEntity)
        ) then Effects.DealDamage(1, EffectTarget.Controller) then Effects.ForEachInGroup(
            filter = GroupFilter.AllCreaturesYouControl,
            effect = Effects.DealDamage(1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Jeff A. Menges"
        flavorText = "\"If they can't take the hail, they'd better stay home.\"\n—Arna Kennerüd, Skycaptain"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7e9d786-4e9b-447b-a5dc-ca117c4961c5.jpg?1783947170"
    }
}
