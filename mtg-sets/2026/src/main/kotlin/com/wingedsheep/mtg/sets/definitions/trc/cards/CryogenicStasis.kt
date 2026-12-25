package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CryogenicStasis = card("Cryogenic Stasis") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Tap target creature and put a stun counter on it. (If a permanent with a stun counter would " +
        "become untapped, remove one from it instead.)\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 1, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Arthur Haas"
        flavorText = "\"Away team to *Merrimack*. We're at the rendezvous, but Ensign Irvine hasn't checked in and won't reply on comms.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e453d221-41b6-4e95-83b3-b16695e81c75.jpg?1785981038"
    }
}
