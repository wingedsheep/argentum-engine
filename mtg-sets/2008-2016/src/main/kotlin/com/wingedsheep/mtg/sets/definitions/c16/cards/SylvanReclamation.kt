package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SylvanReclamation = card("Sylvan Reclamation") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Instant"
    oracleText = "Exile up to two target artifacts and/or enchantments.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        targets(TargetFilter.ArtifactOrEnchantment, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.Exile(EffectTarget.ContextTarget(0)))
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Seb McKinnon"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a2f6fd8-8676-4e26-85d8-964bf3c84ca3.jpg?1783937082"
    }
}
