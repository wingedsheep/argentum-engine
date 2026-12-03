package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Brutalizer Exarch
 * {5}{G}
 * Creature — Phyrexian Cleric
 * 3/3
 * When this creature enters, choose one —
 * • Search your library for a creature card, reveal it, then shuffle and put that card on top.
 * • Put target noncreature permanent on the bottom of its owner's library.
 *
 * A [ModalEffect.chooseOne] enters trigger like its cycle-mates Entomber and Deceiver Exarch. The
 * first mode is Worldly Tutor's search-to-top; the second is Banishing Stroke's bottom-of-library
 * move, aimed at any noncreature permanent (lands included).
 */
val BrutalizerExarch = card("Brutalizer Exarch") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Cleric"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, choose one —\n" +
        "• Search your library for a creature card, reveal it, then shuffle and put that card on top.\n" +
        "• Put target noncreature permanent on the bottom of its owner's library."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            mode("Search your library for a creature card, reveal it, then shuffle and put that card on top.") {
                effect = Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Creature,
                    destination = SearchDestination.TOP_OF_LIBRARY,
                    reveal = true
                )
            },
            mode("Put target noncreature permanent on the bottom of its owner's library.") {
                val permanent = target(TargetFilter.NoncreaturePermanent)
                effect = Effects.PutOnBottomOfLibrary(permanent)
            }
        )
        description = "When this creature enters, choose one — Search your library for a creature card, " +
            "reveal it, then shuffle and put that card on top; or put target noncreature permanent on the " +
            "bottom of its owner's library."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9ddfa4ed-70fb-4e25-875d-df0f973f7294.jpg?1783941304"
    }
}
