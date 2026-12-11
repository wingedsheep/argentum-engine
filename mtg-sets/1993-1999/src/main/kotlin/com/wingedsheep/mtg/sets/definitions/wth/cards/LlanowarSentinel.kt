package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Llanowar Sentinel
 * {2}{G}
 * Creature — Elf
 * 2/3
 * When this creature enters, you may pay {1}{G}. If you do, search your library for a card
 * named Llanowar Sentinel, put that card onto the battlefield, then shuffle.
 */
val LlanowarSentinel = card("Llanowar Sentinel") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, you may pay {1}{G}. If you do, search your library for a card named Llanowar Sentinel, put that card onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{G}"),
            then = Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Any.named("Llanowar Sentinel"),
                count = 1,
                destination = SearchDestination.BATTLEFIELD,
                shuffleAfter = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "134"
        artist = "Douglas Shuler"
        flavorText = "\"The forest has as many eyes as leaves.\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f37ea4b-66e2-4ad5-ae7f-d02fd59131bd.jpg?1783946719"
    }
}
