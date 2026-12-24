package com.wingedsheep.mtg.sets.definitions.ymkm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.solvedStaticAbility
import com.wingedsheep.sdk.dsl.toSolve
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary

val CaseOfTheLostWitness = card("Case of the Lost Witness") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Case"
    oracleText = "When this Case enters, conjure four cards named Fblthp, the Lost into your library, then shuffle. " +
        "Draw a card.\n" +
        "To solve — You control a legendary Homunculus.\n" +
        "Solved — You may look at the top card of your library any time and you may play lands and cast " +
        "spells from the top of your library."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Conjure("Fblthp, the Lost", Zone.LIBRARY, 4) then Effects.ShuffleLibrary() then Effects.DrawCards(1)
    }

    toSolve(Conditions.YouControl(GameObjectFilter.Permanent.legendary().withSubtype("Homunculus")))

    solvedStaticAbility {
        ability = LookAtTopOfLibrary()
    }

    solvedStaticAbility {
        ability = PlayLandsAndCastFilteredFromTopOfLibrary(GameObjectFilter.Any)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebf67000-a68a-4305-a6f7-9ed75bbddf9b.jpg?1783912439"
    }
}
