package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val ElkinBottle = card("Elkin Bottle") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Exile the top card of your library. Until the beginning of your next upkeep, you may " +
        "play that card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Patterns.Exile.impulse(
            count = 1, expiry = MayPlayExpiry.UntilControllerStep(Step.UPKEEP, includeCurrentTurn = false)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "317"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49301c19-55a0-4146-9474-0b86cd320e31.jpg?1783947461"
        ruling("2008-10-01", "The exiled card is played using the normal timing rules for its card type, as well as any other applicable restrictions such as “Cast [this card] only during combat.” For example, you can’t play the card during an opponent’s turn unless it’s an instant or has flash. Similarly, if the exiled card is a land, you can’t play it if you’ve already played a land that turn. If it’s a nonland card, you’ll have to pay its mana cost. The only thing that’s different is you’re playing it from the Exile zone.")
        ruling("2008-08-01", "If you do not play the card before your next upkeep, it remains exiled; you just lose the ability to play it.")
        ruling("2004-10-04", "This is not considered to be drawing a card.")
        ruling("2004-10-04", "If the Bottle leaves the battlefield or your control, the cards remain waiting until played or until the beginning of your next upkeep. The card is in the “Exile” zone.")
        ruling("2004-10-04", "The card is not part of your hand in any way. You can’t be forced to discard it due to a discard from hand effect, and you can’t discard it to pay a cost.")
        ruling("2004-10-04", "To “play a card” is to either cast a spell or to put a land onto the battlefield using the main phase special action.")
    }
}
