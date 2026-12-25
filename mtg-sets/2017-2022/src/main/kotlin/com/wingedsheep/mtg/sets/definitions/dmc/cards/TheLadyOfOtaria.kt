package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val TheLadyOfOtaria = card("The Lady of Otaria") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Avatar"
    power = 5
    toughness = 5
    oracleText = "You may tap three untapped Dwarves you control rather than pay this spell's mana cost.\n" +
        "At the beginning of each end step, if a land you controlled was put into a graveyard from the " +
        "battlefield this turn, reveal the top four cards of your library. You may put any number of Dwarf " +
        "cards from among them into your hand. Put the rest on the bottom of your library in a random order."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(
            Costs.additional.TapPermanents(3, GameObjectFilter.Permanent.withSubtype("Dwarf"))
        )
    )

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.PermanentPutIntoZoneFromBattlefieldThisTurn(Zone.GRAVEYARD, CardType.LAND, byController = true)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(4), revealed = true)
            val (chosen, rest) = chooseAnyNumberSplit(
                from = cards,
                filter = GameObjectFilter.Any.withSubtype("Dwarf"),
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
        collectorNumber = "35"
        artist = "Scott Murphy"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d96a5a00-22a7-4a7b-a7e2-5c055a8384ba.jpg?1783921463"
    }
}
