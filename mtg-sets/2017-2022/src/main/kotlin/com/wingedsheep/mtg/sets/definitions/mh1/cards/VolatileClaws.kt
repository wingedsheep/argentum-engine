package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val VolatileClaws = card("Volatile Claws") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Until end of turn, creatures you control get +2/+0 and gain all creature types."

    spell {
        effect = Patterns.Group.modifyStatsForAll(2, 0, GroupFilter.AllCreaturesYouControl) then
            Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl) {
                Effects.SetCreatureSubtypes(Subtype.ALL_CREATURE_TYPES.toSet(), it, Duration.EndOfTurn)
            }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "154"
        artist = "Paul Scott Canavan"
        flavorText = "Whether modeled after bear, bird, or baloth, all claws send the same message."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36cb119b-dd15-40d2-8f75-c92f5d41d1e1.jpg?1783933102"
    }
}
