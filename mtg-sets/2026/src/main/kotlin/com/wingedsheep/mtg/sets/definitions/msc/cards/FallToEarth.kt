package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FallToEarth = card("Fall to Earth") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target creature. Each player gains 3 life.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Exile(t) then Effects.GainLife(3, EffectTarget.PlayerRef(Player.Each))
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "517"
        artist = "Le Vuong"
        flavorText = "\"No longer art thou God of Thunder! Nor shall Mjölnir serve thee now!\"\n—Odin, to Thor"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c8e39b0-c5c7-447e-a483-ceb72a980fc7.jpg?1783903107"
    }
}
