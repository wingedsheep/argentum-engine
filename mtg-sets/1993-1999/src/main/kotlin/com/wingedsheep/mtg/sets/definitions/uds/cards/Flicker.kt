package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Flicker = card("Flicker") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Exile target nontoken permanent, then return it to the battlefield under its owner's control."

    spell {
        target(TargetFilter(GameObjectFilter.Permanent.nontoken()))
        effect = Effects.Pipeline {
            val original = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(original, CardDestination.ToZone(Zone.EXILE))
            move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Douglas Shuler"
        flavorText = "Who is truer: you who are, or you who are to be?"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f55e7ec5-6488-483f-8020-b48e1a951f09.jpg?1783946084"
        ruling("2005-08-01", "This spell effectively \"resets\" the permanent to being just like it was freshly cast. All counters, Auras, effects, and so on are removed when it is exiled. Then it comes back onto the battlefield like new.")
        ruling("2004-10-04", "It will trigger \"enters\" abilities and \"leaves the battlefield\" abilities. Note that the card does not go to the graveyard, so it will not trigger \"goes to the graveyard\" abilities.")
        ruling("2004-10-04", "This could be used to make the target of another spell or ability illegal if this wasn't a sorcery (which makes it really hard to do that). This is because the Flickered permanent leaves the battlefield and then returns as a completely different permanent, and the targeted spell will not recognize it.")
    }
}
