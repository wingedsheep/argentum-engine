package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MarvelousMelee = card("Marvelous Melee") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Marvelous Melee deals 6 damage to target creature.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(6, t)
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "549"
        artist = "Junggeun Yoon"
        flavorText = "\"One giant knuckle sandwich, comin' right up!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16c69bbf-7cae-481f-9984-8c8cac68c3e3.jpg?1783903099"
    }
}
