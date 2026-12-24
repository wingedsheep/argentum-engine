package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val InfernalRebirth = card("Infernal Rebirth") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Return one or two target creature cards from your graveyard to your hand.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        target = TargetObject(filter = TargetFilter.CreatureInYourGraveyard, count = 2, minCount = 1)
        effect = Effects.ForEachTarget(Effects.ReturnToHandFromGraveyard(EffectTarget.ContextTarget(0)))
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "537"
        artist = "Björn Barends"
        flavorText = "\"Dormammu—hear me now! Grant me the strength of the Dark Dimension.\"\n—The Hood, Parker Robbins"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a09895d1-b41f-4dc6-aefa-774795d28e56.jpg?1783903101"
    }
}
