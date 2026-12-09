package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantHexproofToController

/**
 * Spirit of the Hearth
 * {4}{W}{W}
 * Creature — Cat Spirit
 * 4/5
 * Flying
 * You have hexproof.
 *
 * "You have hexproof" is the [GrantHexproofToController] static (Leyline of Sanctity).
 */
val SpiritOfTheHearth = card("Spirit of the Hearth") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Spirit"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "You have hexproof. (You can't be the target of spells or abilities your opponents control.)"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantHexproofToController
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/667cf0b6-1dd9-420a-abf8-f6a698aafea7.jpg?1796776289"
    }
}
