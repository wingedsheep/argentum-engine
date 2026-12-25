package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val ReconnaissancePartition = card("Reconnaissance Partition") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Borg"
    power = 3
    toughness = 3
    oracleText = "This creature enters with two charge counters on it.\n" +
        "{T}, Remove a counter from this creature: Choose one —\n" +
        "• Search your library for a basic land card, put it onto the battlefield tapped, then shuffle.\n" +
        "• Draw a card."

    replacementEffect(EntersWithCounters(counterType = CounterType.CHARGE, count = 2))

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(null))
        effect = ModalEffect.chooseOne(
            Mode.noTarget(Patterns.Library.searchLibrary(
                filter = GameObjectFilter.BasicLand,
                destination = SearchDestination.BATTLEFIELD,
                entersTapped = true
            )),
            Mode.noTarget(Effects.DrawCards(1))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Camille Alquier"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d62b5d1-b22c-4919-8b3e-19aa3b42e521.jpg?1793021038"
    }
}
