package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Lost Leonin
 * {1}{W}
 * Creature — Phyrexian Cat Soldier
 * 2/1
 *
 * Infect
 */
val LostLeonin = card("Lost Leonin") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Cat Soldier"
    power = 2
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Min Yum"
        flavorText = "Mirrans were broken down and rebuilt, made to be loyal servants of the force they had fought."
        imageUri = "https://cards.scryfall.io/normal/front/8/2/8209fa5d-2c0e-4827-813b-fff123533f16.jpg?1783941326"
    }
}
