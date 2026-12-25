package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val ChromeCourier = card("Chrome Courier") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Artifact Creature — Thopter"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature enters, reveal the top two cards of your library. Put one of them into your " +
        "hand and the other into your graveyard. If you put an artifact card into your hand this way, you " +
        "gain 3 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(2), revealed = true)
            val (chosen, rest) = chooseExactlySplit(
                1, cards, prompt = "Choose a card to put into your hand",
                selectedLabel = "Put into your hand", remainderLabel = "Put into your graveyard"
            )
            val taken = moveTracked(chosen, CardDestination.ToZone(Zone.HAND))
            toGraveyard(rest)
            ifNotEmpty(taken, GameObjectFilter.Artifact) { run(Effects.GainLife(3)) }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "190"
        artist = "Hector Ortiz"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a11d8da1-a183-470a-b4ed-2e35ac5ab9a9.jpg?1783926819"
    }
}
