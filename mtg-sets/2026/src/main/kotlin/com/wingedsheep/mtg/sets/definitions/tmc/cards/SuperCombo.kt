package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SuperCombo = card("Super Combo") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Replicate {2} (When you cast this spell, copy it for each time you paid its replicate cost. You may choose new targets for the copies.)\n" +
        "Target creature you control deals damage equal to its power to target creature an opponent controls."

    keywordAbility(KeywordAbility.replicate("{2}"))

    spell {
        val myCreature = target(TargetFilter.CreatureYouControl)
        val theirCreature = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.DealDamage(
            amount = DynamicAmounts.powerOf(myCreature),
            target = theirCreature,
            damageSource = myCreature
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Caroline Gariba"
        flavorText = "\"Just gotta hit 'em harder than they hit you!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52bed0d4-3bcf-4770-b9c9-2a1d0666d220.jpg?1783904166"
        ruling("2026-01-27", "If either target is an illegal target as Super Combo resolves, the creature you control won't deal damage due to the effect of that copy of Super Combo.")
        ruling("2026-01-27", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with replicate won't affect the copies.")
    }
}
