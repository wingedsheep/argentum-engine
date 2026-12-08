package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Covenant of Minds
 * {4}{U}
 * Sorcery
 * Reveal the top three cards of your library. Target opponent may choose to put those cards into
 * your hand. If they don't, put those cards into your graveyard and draw five cards.
 *
 * The revealed three are gathered into one collection that both branches read. The "may" belongs
 * to the targeted opponent, routed through [Effects.May]'s `decisionMaker` (as Combustible
 * Gearhulk / Palantír of Orthanc). On yes the cards are *put* into the hand (not drawn); on no
 * they go to the graveyard and the caster really draws five.
 */
val CovenantOfMinds = card("Covenant of Minds") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Reveal the top three cards of your library. Target opponent may choose to put those " +
        "cards into your hand. If they don't, put those cards into your graveyard and draw five cards."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(3, Player.You))
            reveal(revealed)
            run(
                Effects.May(
                    effect = Effects.Pipeline { toHand(revealed) },
                    descriptionOverride = "Put the three revealed cards into Covenant of Minds's " +
                        "caster's hand? If you don't, they go to the graveyard and that player draws five cards.",
                    decisionMaker = opponent,
                    otherwise = Effects.Pipeline {
                        toGraveyard(revealed)
                        run(Effects.DrawCards(5))
                    }
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Dan Seagrave"
        flavorText = "Before signing anything on Grixis, always read the fine print."
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6ef9a534-8938-4f73-aa62-dd4d81a18cc1.jpg?1783942574"
        ruling("2008-10-01", "The targeted opponent has two options: Let you have the three revealed cards or let you have five unknown cards. Note that if the opponent goes with the first option, you put cards into your hand rather than draw them (in case something like Hoofprints of the Stag cares about that), but if the opponent goes with the second option, you actually draw cards.")
    }
}
