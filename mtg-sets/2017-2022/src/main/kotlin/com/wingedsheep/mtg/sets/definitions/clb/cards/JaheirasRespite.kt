package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val JaheirasRespite = card("Jaheira's Respite") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Search your library for up to X basic land cards, where X is the number of creatures attacking " +
        "you, put those cards onto the battlefield tapped, then shuffle.\n" +
        "Prevent all combat damage that would be dealt this turn."

    spell {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, DynamicAmounts.creaturesAttackingYou(), SearchDestination.BATTLEFIELD, entersTapped = true) then Effects.PreventAllCombatDamage()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "238"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04ce0b01-7b52-4cb9-86ea-13395cf52312.jpg?1783922710"
    }
}
