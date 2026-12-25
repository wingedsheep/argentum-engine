package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val TemporalAperture = card("Temporal Aperture") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{5}, {T}: Shuffle your library, then reveal the top card. Until end of turn, for as long as that " +
        "card remains on top of your library, play with the top card of your library revealed and you may " +
        "play that card without paying its mana cost. (If it has X in its mana cost, X is 0.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap)
        effect = Effects.ShuffleLibrary() then Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You), revealed = true)
            run(Effects.GrantPlayWithoutPayingCost(top, fromLibraryTop = true))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "310"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b5c2555-c707-4814-933a-c275b9ebc0a3.jpg?1783946302"
        ruling("2004-10-04", "While you do not have to pay the mana cost, you do have to pay any other costs described in the text that are paid when playing the card. If the cost in the card text is optional, such as with Buyback, you can optionally pay that cost.")
        ruling("2004-10-04", "If your library is shuffled or that card otherwise leaves the top of your library, the effect ends.")
        ruling("2004-10-04", "The card is removed from the top of the library when you play it, just like a card is removed from your hand when you play it.")
    }
}
