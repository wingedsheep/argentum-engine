package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TreacherousTerrain = card("Treacherous Terrain") {
    manaCost = "{6}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Treacherous Terrain deals damage to each opponent equal to the number of lands that player " +
        "controls.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.DealDamage(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(), EffectTarget.Controller),
        )
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Titus Lunter"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12a439ea-4454-4178-b005-0ab254d369cd.jpg?1783937081"
    }
}
