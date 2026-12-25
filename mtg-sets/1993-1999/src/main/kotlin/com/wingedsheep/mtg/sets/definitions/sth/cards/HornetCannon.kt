package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HornetCannon = card("Hornet Cannon") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Create a 1/1 colorless Insect artifact creature token with flying and haste named " +
        "Hornet. Destroy it at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Insect"),
            keywords = setOf(Keyword.FLYING, Keyword.HASTE),
            artifactToken = true,
            name = "Hornet"
        ) then Effects.CreateDelayedTrigger(
            step = Step.END,
            carry = listOf(CollectionSlot.CreatedTokens),
            effect = Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.Destroy(EffectTarget.IterationEntity))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51e9afeb-4d27-441c-b379-3dfe974053b8.jpg?1783946539"
    }
}
