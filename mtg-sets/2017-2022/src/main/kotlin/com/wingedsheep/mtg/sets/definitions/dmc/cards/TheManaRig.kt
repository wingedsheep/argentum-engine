package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val TheManaRig = card("The Mana Rig") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "Whenever you cast a multicolored spell, create a tapped Powerstone token. (It's an artifact with " +
        "\"{T}: Add {C}. This mana can't be spent to cast a nonartifact spell.\")\n" +
        "{X}{X}{X}, {T}: Look at the top X cards of your library. Put up to two of them into your hand and " +
        "the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Multicolored)
        effect = Effects.CreatePowerstone(tapped = true)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{X}{X}"), Costs.Tap)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.xValue()))
            val (chosen, rest) = chooseUpToSplit(2,
                from = cards,
                filter = GameObjectFilter.Any,
                showAllCards = true,
                prompt = "Choose cards to put into your hand",
                selectedLabel = "Put into your hand",
                remainderLabel = "Put on the bottom"
            )
            toHand(chosen)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "28"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0a6edbf-eabe-44d3-b098-562f3758c005.jpg?1783921467"
        ruling("2022-09-09", "You can use the {C} added by a Powerstone token on anything that isn’t a nonartifact spell. This includes paying costs to activate abilities of both artifact and nonartifact permanents, paying ward costs, and so on.")
        ruling("2022-09-09", "Powerstone tokens are a new kind of predefined token. Each one has the artifact subtype “Powerstone” and the ability “{T}: Add {C}. This mana can’t be spent to cast a nonartifact spell.”")
        ruling("2022-09-09", "Although all the cards in the Dominaria United set that create Powerstone tokens create a tapped Powerstone token, entering the battlefield tapped isn’t part of the token’s definition. Notably, if you create a token that is a copy of a Powerstone token, the token copy won’t enter the battlefield tapped.")
    }
}
