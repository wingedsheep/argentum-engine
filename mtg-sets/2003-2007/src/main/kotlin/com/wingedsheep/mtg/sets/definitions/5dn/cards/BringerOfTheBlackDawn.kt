package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.CardSource

val BringerOfTheBlackDawn = card("Bringer of the Black Dawn") {
    manaCost = "{7}{B}{B}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Bringer"
    power = 5
    toughness = 5
    oracleText = "You may pay {W}{U}{B}{R}{G} rather than pay this spell's mana cost.\n" +
        "Trample\n" +
        "At the beginning of your upkeep, you may pay 2 life. If you do, search your library for a card, " +
        "then shuffle and put that card on top."

    selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{W}{U}{B}{R}{G}"))

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(
            cost = Effects.PayLife(2),
            then = Effects.Pipeline {
                val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
                val found = chooseExactly(1, from = library, prompt = "Choose a card to put on top of your library")
                run(Effects.ShuffleLibrary())
                toLibraryTop(found)
                run(Effects.EmitLibrarySearched())
            },
            descriptionOverride = "Pay 2 life to search your library for a card to put on top?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54e5e882-02d4-4d69-aabf-ae9bf31f2923.jpg?1783944401"
    }
}
