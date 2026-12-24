package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val AncestralKnowledge = card("Ancestral Knowledge") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this enchantment enters, look at the top ten cards of your library, then exile any number of " +
        "them and put the rest back on top of your library in any order.\n" +
        "When this enchantment leaves the battlefield, shuffle your library."

    cumulativeUpkeep(ManaCost.parse("{1}"))
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(10))
            val (exiled, kept) = chooseAnyNumberSplit(
                cards, prompt = "Exile any number of these cards",
                selectedLabel = "Exile", remainderLabel = "Put back on top"
            )
            exile(exiled)
            toLibraryTop(kept)
        }
        description = "When this enchantment enters, look at the top ten cards of your library, then exile " +
            "any number of them and put the rest back on top of your library in any order."
    }
    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ShuffleLibrary()
        description = "When this enchantment leaves the battlefield, shuffle your library."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Colin MacNeil"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05b90d72-00ac-4423-8cdf-e1471c6cd0ae.jpg?1783946744"
    }
}
