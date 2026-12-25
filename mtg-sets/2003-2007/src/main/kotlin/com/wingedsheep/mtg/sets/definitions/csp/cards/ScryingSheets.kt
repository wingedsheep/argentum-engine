package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val ScryingSheets = card("Scrying Sheets") {
    colorIdentity = ""
    typeLine = "Snow Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}{S}, {T}: Look at the top card of your library. If that card is snow, you may reveal it and put it " +
        "into your hand. ({S} can be paid with one mana from a snow source.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{S}"), Costs.Tap)
        effect = Effects.Pipeline {
            val looked = gather(CardSource.TopOfLibrary(1))
            val snow = filter(looked, GameObjectFilter.Any.snow())
            val toHand = chooseUpTo(
                1,
                from = snow,
                selectedLabel = "Reveal and put into your hand",
                remainderLabel = "Leave on top of your library"
            )
            move(toHand, CardDestination.ToZone(Zone.HAND), revealed = true, revealToSelf = false)
        }
        description = "{1}{S}, {T}: Look at the top card of your library. If that card is snow, you may reveal it " +
            "and put it into your hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19e95422-c6fe-4750-916b-43bf22ae193a.jpg?1783943315"
        ruling(
            "2006-07-15",
            "If the card isn’t snow, you can’t reveal it. If the card is snow, you don’t have to reveal it. An " +
                "unrevealed card stays on top of your library."
        )
    }
}
