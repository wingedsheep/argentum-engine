package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Brilliant Ultimatum {W}{W}{U}{U}{U}{B}{B}
 * Sorcery
 *
 * Exile the top five cards of your library. An opponent separates those cards into two piles.
 * You may play lands and cast spells from one of those piles. If you cast a spell this way, you
 * cast it without paying its mana cost.
 *
 * A Fact or Fiction divvy (CR 700.3) feeding Gix's resolution-time play loop: Gather the top five
 * → exile them face up → an opponent splits them (empty piles legal) → you choose a pile → play
 * lands (only with a land play left, on your turn) and cast spells for free from that pile during
 * resolution. Everything not played stays in exile.
 */
val BrilliantUltimatum = card("Brilliant Ultimatum") {
    manaCost = "{W}{W}{U}{U}{U}{B}{B}"
    colorIdentity = "WUB"
    typeLine = "Sorcery"
    oracleText = "Exile the top five cards of your library. An opponent separates those cards into two piles. " +
        "You may play lands and cast spells from one of those piles. If you cast a spell this way, you cast it " +
        "without paying its mana cost."

    spell {
        effect = Effects.Pipeline {
            // 1. Exile the top five cards of your library (face up).
            val exiled = gather(CardSource.TopOfLibrary(5))
            exile(exiled)
            // 2. An opponent separates those cards into two piles (either may be empty).
            val (pileA, pileB) = chooseAnyNumberSplit(
                from = exiled,
                chooser = Chooser.Opponent,
                selectedLabel = "Pile 1",
                remainderLabel = "Pile 2",
                prompt = "Separate the exiled cards into two piles. The cards you select form Pile 1; the rest form Pile 2.",
                alwaysPrompt = true
            )
            // 3. You choose one of those piles.
            val (chosen, _) = choosePile(
                pileA,
                pileB,
                pileALabel = "Pile 1",
                pileBLabel = "Pile 2",
                chooser = Chooser.Controller,
                prompt = "Choose the pile you may play lands and cast spells from without paying their mana costs."
            )
            // 4. Play lands and cast spells from it during resolution; spells are free.
            run(Effects.PlayAnyNumberFromCollectionWithoutPayingCost(chosen))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "159"
        artist = "Anthony Francisco"
        flavorText = "Revealing the truth only deepened Tezzeret's curiosity for the secrets still buried."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/593409fd-26ef-463e-9101-ec5ad53dfd67.jpg?1783942547"
        ruling("2008-10-01", "One of the piles may have zero cards in it if the opponent wishes.")
        ruling("2008-10-01", "You play cards from the chosen pile as part of the resolution of Brilliant Ultimatum. You may play them in any order. Timing restrictions based on the card's type (such as creature or sorcery) are ignored. Other play restrictions are not (such as \"Cast [this card] only during combat\").")
        ruling("2008-10-01", "You can play a land card from the chosen pile only if it's your turn (which it probably is, since Brilliant Ultimatum is a sorcery) and you haven't yet played a land this turn. That means that if there are two lands in the chosen pile, you'll be able to play a maximum of one of them.")
        ruling("2008-10-01", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. You can pay additional costs, such as conspire costs and kicker costs.")
        ruling("2008-10-01", "The cards in the pile that wasn't chosen remain exiled. Likewise, any cards in the chosen pile that you can't play or you choose not to play remain exiled.")
    }
}
