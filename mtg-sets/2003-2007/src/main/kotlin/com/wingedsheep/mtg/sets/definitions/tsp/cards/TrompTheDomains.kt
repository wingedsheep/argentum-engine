package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Tromp the Domains — Time Spiral #230
 * {5}{G} · Sorcery · Uncommon
 *
 * Domain — Until end of turn, creatures you control gain trample and get +1/+1 for each basic land
 * type among lands you control.
 */
val TrompTheDomains = card("Tromp the Domains") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Domain — Until end of turn, creatures you control gain trample and get +1/+1 for each " +
        "basic land type among lands you control."

    spell {
        effect = Patterns.Group.pumpAndGrantToAll(
            power = DynamicAmounts.domain(),
            toughness = DynamicAmounts.domain(),
            keyword = Keyword.TRAMPLE,
            filter = GroupFilter.AllCreaturesYouControl,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "230"
        artist = "Mike Dringenberg"
        flavorText = "Ground into the footprints of the ravaging herd were clumps of salt from Benalia, moss from " +
            "Llanowar, dust from Hurloon, and ash from as far as Urborg."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/832b67f4-60ec-44ad-9bcc-c3d247c22705.jpg?1783943204"
        ruling(
            "2021-06-18",
            "Domain abilities count the number of basic land types among lands you control, not how many lands " +
                "you control or how many of any type."
        )
        ruling(
            "2021-03-19",
            "Tromp the Domains affects only creatures you control at the time it resolves. Creatures you begin " +
                "to control later in the turn won't gain trample or get a power and toughness boost."
        )
        ruling(
            "2021-03-19",
            "The size of the bonus is determined only as Tromp the Domains resolves. Once that happens, the bonus " +
                "won't change later in the turn even if the number of basic land types among lands you control changes."
        )
    }
}
