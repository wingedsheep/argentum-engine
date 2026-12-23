package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val DemonicConsultation = card("Demonic Consultation") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Choose a card name. Exile the top six cards of your library, then reveal cards from the top of " +
        "your library until you reveal a card with the chosen name. Put that card into your hand and exile " +
        "all other cards revealed this way."

    spell {
        effect = Effects.Pipeline {
            val name = chooseCardName(prompt = "Choose a card name")
            exile(gather(CardSource.TopOfLibrary(6)))
            run(Patterns.Library.revealUntilMatchToHand(
                filter = GameObjectFilter.Any.namedFromVariable(name),
                restDestination = CardDestination.ToZone(Zone.EXILE),
                restOrder = CardOrder.Preserve
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d727b9b-6114-414d-9172-16b6e1db41cc.jpg?1783947504"
        ruling("2008-10-01", "You don't name a card until Demonic Consultation resolves.")
        ruling("2008-10-01", "If you don't reveal the named card (perhaps because it was in the top six cards of your library), you'll end up exiling your entire library. You don't lose the game at that point, but will lose the next time you're instructed to draw a card.")
        ruling("2004-10-04", "There is no way to make this card affect your opponent. It affects \"you\", and \"you\" means the controller of the spell. It has no targets.")
        ruling("2004-10-04", "You must name a card that actually exists in the game of Magic.")
    }
}
