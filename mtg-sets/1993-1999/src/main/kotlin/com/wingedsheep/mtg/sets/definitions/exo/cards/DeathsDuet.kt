package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathsDuet = card("Death's Duet") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return two target creature cards from your graveyard to your hand."

    spell {
        val cards = targets(TargetFilter.CreatureInYourGraveyard, count = 2)
        effect = Effects.ForEachTargetOf(cards, Effects.Move(EffectTarget.IterationEntity, Zone.HAND))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Keith Parkinson"
        flavorText = "Life has always been a dance. It is only fitting that death sing the tune."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/4756b6fd-2bb2-4be1-9b02-851a26ff4303.jpg?1783946518"
    }
}
