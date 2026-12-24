package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Legerdemain = card("Legerdemain") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exchange control of target artifact or creature and another target permanent that shares one of " +
        "those types with it. (This effect lasts indefinitely.)"

    spell {
        val first = target(TargetFilter.CreatureOrArtifact)
        val second = target(TargetFilter.Permanent.otherThan(first).sharingCardTypeWith(
            first,
            among = setOf(CardType.ARTIFACT, CardType.CREATURE)
        ))
        effect = Effects.ExchangeControl(first, second)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Daren Bader"
        flavorText = "Squee tucked the warm ball in his pocket and slipped a pebble in its place. 'Glok,' he mumbled, and hid."
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65506830-fa2c-4e3b-9f64-5a569dd28249.jpg?1783946654"
        ruling("2008-04-01", "You can’t cast Legerdemain unless both targets share a type at that time. It will also check to make sure they share a type as it resolves. If they no longer do so, the exchange will not occur.")
    }
}
