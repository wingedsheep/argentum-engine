package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player

val SmeltingVat = card("Smelting Vat") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}, Sacrifice another artifact: Reveal the top eight cards of your library. Put up to two " +
        "noncreature artifact cards with total mana value less than or equal to the sacrificed artifact's " +
        "mana value from among them onto the battlefield and the rest on the bottom of your library in a " +
        "random order."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Artifact))
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(8), revealed = true)
            val (chosen, rest) = chooseUpToSplit(
                2, cards, filter = GameObjectFilter.Artifact.notCreature(),
                restrictions = listOf(SelectionRestriction.TotalManaValueAtMost(maxAmount = DynamicAmounts.sacrificedManaValue())),
                showAllCards = true,
                prompt = "Choose up to two noncreature artifacts within the sacrificed artifact's mana value",
                selectedLabel = "Put onto the battlefield", remainderLabel = "Put on the bottom"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Robin Olausson"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5b82177-3795-470a-abff-a4a936b27430.jpg?1783919717"
        ruling("2022-10-14", "If an artifact revealed this way has an {X} is its mana cost, X is 0.")
    }
}
