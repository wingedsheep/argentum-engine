package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val ThranTome = card("Thran Tome") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Book"
    oracleText = "{5}, {T}: Reveal the top three cards of your library. Target opponent chooses one of those cards. " +
        "Put that card into your graveyard, then draw two cards."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap)
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(3), revealed = true)
            val discard = chooseExactly(1, top, chooser = Chooser.TargetPlayer, prompt = "Choose a card to put into the graveyard")
            toGraveyard(discard)
            run(Effects.DrawCards(2))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "160"
        artist = "Donato Giancola"
        flavorText = "Every line holds a tale, and between lie a thousand more."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63db7360-fe6e-430f-bfee-a2f80bcb6fec.jpg?1783946710"
        ruling("2007-05-01", "After the opponent chooses which card to put into your graveyard, you draw two cards regardless of how many were actually revealed or how many you have left in your library.")
        ruling("2006-10-15", "It does not target the cards, but it targets the opponent. If you can’t target an opponent, you can’t activate this ability.")
    }
}
