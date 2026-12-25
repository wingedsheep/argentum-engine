package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Exterminate = card("Exterminate!") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Replicate—Tap an untapped Dalek you control. (When you cast this spell, copy it for each time you " +
        "paid its replicate cost. You may choose new targets for the copies.)\n" +
        "Destroy target creature. Its controller loses 3 life."

    keywordAbility(KeywordAbility.replicate(Costs.additional.TapPermanents(1, GameObjectFilter.Permanent.withSubtype("Dalek"))))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Destroy(t) then Effects.LoseLife(3, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Ivan Dedov"
        flavorText = "\"You are the enemy of the Daleks! You will be exterminated! Exterminate!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da54bbfd-48d8-4b1f-9336-e45be7e0b0e5.jpg?1783914658"
    }
}
