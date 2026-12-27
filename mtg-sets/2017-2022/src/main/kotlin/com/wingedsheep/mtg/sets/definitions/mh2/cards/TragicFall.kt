package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TragicFall = card("Tragic Fall") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature gets -3/-3 until end of turn.\n" +
        "Hellbent — That creature gets -13/-13 until end of turn instead if you have no cards in hand."

    spell {
        val x = target(TargetFilter.Creature)
        effect = Effects.If(Conditions.EmptyHand, Effects.ModifyStats(-13, -13, x), Effects.ModifyStats(-3, -3, x))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104"
        artist = "Bastien L. Deharme"
        flavorText = "Every final journey begins with a single misstep."
        imageUri = "https://cards.scryfall.io/normal/front/a/f/affc1d27-55f6-46e9-a67c-f15b6832813d.jpg?1783926854"
    }
}
