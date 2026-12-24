package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

val ThreefoldSignal = card("Threefold Signal") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, scry 3.\n" +
        "Each spell you cast that's exactly three colors has replicate {3}. (When you cast it, copy it for " +
        "each time you paid its replicate cost. You may choose new targets for the copies. A copy of a " +
        "permanent spell becomes a token.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Scry(3)
    }

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.REPLICATE, GameObjectFilter.Any.exactlyColors(3), keywordParameter = 3)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "93"
        artist = "Julian Kok Joon Wen"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/3296b4ef-1c4a-4048-b7ce-44424fb3ff7d.jpg?1783923338"
        ruling("2022-04-29", "If you cast a spell that already has replicate while you have this permanent on the battlefield, the spell will have two replicate abilities: one with a replicate cost as printed on it, and one with a replicate cost of {3}. You may use either ability, or both abilities, to replicate the spell.")
    }
}
