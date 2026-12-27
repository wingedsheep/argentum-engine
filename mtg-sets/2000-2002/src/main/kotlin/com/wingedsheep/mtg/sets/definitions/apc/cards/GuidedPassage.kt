package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val GuidedPassage = card("Guided Passage") {
    manaCost = "{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Sorcery"
    oracleText = "Reveal the cards in your library. An opponent chooses from among them a creature card, a land " +
        "card, and a noncreature, nonland card. You put the chosen cards into your hand. Then shuffle."

    spell {
        effect = Effects.Pipeline {
            val library = gather(Zone.LIBRARY)
            reveal(library)
            run(Effects.ChooseOpponent())
            val cards = chooseOnePerCategory(
                library,
                listOf(GameObjectFilter.Creature, GameObjectFilter.Land, GameObjectFilter.Nonland.notCreature()),
                distinctPicks = true,
                chooser = Player.ChosenOpponent
            )
            toHand(cards, revealed = true)
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b2e8e58-aee1-4882-943a-17a6af2f8410.jpg?1783945335"
        ruling("2004-10-04", "If you have no cards of any of the specified card types, then ignore those types and the opponent only selects cards of the types you do have.")
        ruling("2004-10-04", "Yes, your opponents get to look at all the cards in your library.")
    }
}
