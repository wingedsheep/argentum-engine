package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ElvenRite = card("Elven Rite") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Distribute two +1/+1 counters among one or two target creatures."

    spell {
        targets(TargetFilter.Creature, count = 2, minCount = 1)
        effect = Effects.DistributeCountersAmongTargets(totalCounters = 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Jeff Miracola"
        flavorText = "As the bough stretches, so shall you grow. As the roots spread, so shall you thrive."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daba8742-c246-4e64-8af1-8f4ebcdc4b5f.jpg?1783946550"
    }
}
