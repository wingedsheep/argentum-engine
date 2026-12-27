package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val ChooseYourDemise = card("Choose Your Demise") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, look at the top four cards of your library and separate them into a face-down pile and a face-up pile. An opponent chooses one of those piles. Put the cards in that pile into your hand and the rest on the bottom of your library in any order."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(4))
            val (faceUp, faceDown) = chooseAnyNumberSplit(
                cards,
                selectedLabel = "Face-up pile",
                remainderLabel = "Face-down pile",
                prompt = "Choose which cards to reveal in the face-up pile",
                alwaysPrompt = true
            )
            val shown = gather(faceUp.asSource, revealed = true)
            val (keep, rest) = choosePile(
                shown, faceDown,
                pileALabel = "Face-up pile",
                pileBLabel = "Face-down pile",
                chooser = Chooser.Opponent,
                prompt = "Choose which pile goes to your opponent's hand"
            )
            toHand(keep)
            toLibraryBottom(rest)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "331"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b905efac-6373-4dbf-8d74-0c8509e52b57.jpg?1783909562"
        ruling("2017-06-13", "You don't have to reveal the cards in the face-down pile, no matter which zone they're put into. Resist the urge to gloat at the heroes if their decision serves your master plan.")
        ruling("2017-06-13", "You choose one opponent to make the final choice of which pile is put into your hand, but all players may discuss and advise this choice.")
        ruling("2017-06-13", "The split doesn't have to be even. The piles can be split with a single card in one pile and three cards in another. A pile can even have zero cards in it—in this case, an opponent chooses whether to put all the cards into your hand or into your library.")
    }
}
