package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Valley Rannet
 * {4}{R}{G}
 * Creature — Beast
 * 6/3
 *
 * Two typecycling abilities: each is its own activated ability from hand.
 */
val ValleyRannet = card("Valley Rannet") {
    manaCost = "{4}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 3
    oracleText = "Mountaincycling {2}, forestcycling {2} ({2}, Discard this card: Search your library for a Mountain or Forest card, reveal it, put it into your hand, then shuffle.)"

    keywordAbility(KeywordAbility.typecycling("Mountain", "{2}"))
    keywordAbility(KeywordAbility.typecycling("Forest", "{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/2027335a-224b-411d-a59f-f4ad39b38a69.jpg?1783942428"
    }
}
