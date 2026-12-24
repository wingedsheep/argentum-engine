package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KangPrime = card("Kang Prime") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Villain"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever Kang Prime enters or attacks, exile cards from the top of your library until you exile a " +
        "nonland card. Put two time counters on that card. If it doesn't have suspend, it gains suspend. " +
        "(At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast " +
        "it without paying its mana cost. If it's a creature, it has haste.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(seen)
            ifNotEmpty(hit) { run(Effects.Suspend(hit.asTarget, timeCounters = 2)) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Lixin Yin"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88cf0311-d7e3-40bb-85fa-3cca973c5e44.jpg?1783903271"
    }
}
