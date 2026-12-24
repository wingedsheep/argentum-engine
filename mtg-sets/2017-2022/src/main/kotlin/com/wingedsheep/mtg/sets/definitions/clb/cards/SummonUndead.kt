package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck

val SummonUndead = card("Summon Undead") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You may mill three cards. Then return a creature card from your graveyard to the battlefield. (To " +
        "mill a card, put the top card of your library into your graveyard.)"

    spell {
        effect = Effects.May(Patterns.Library.mill(3), feasibility = FeasibilityCheck.HasCardsInZone(Zone.LIBRARY, count = 3)) then Effects.Pipeline {
            val pool = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            val picked = chooseExactly(1, pool)
            move(picked, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "151"
        artist = "Dallas Williams"
        flavorText = "The air itself shuddered at the wizard's words, and from the dark beyond, her call was answered."
        imageUri = "https://cards.scryfall.io/normal/front/2/7/278f7705-01a4-4baf-929b-b93e538a8d77.jpg?1783922751"
        ruling("2022-06-10", "If you have fewer than three cards in your library, you can't choose to mill any cards this way.")
        ruling("2022-06-10", "You can return a creature card that you milled or one that was already in your graveyard.")
        ruling("2022-06-10", "You return a creature card if there is one to return, even if you chose not to mill three cards.")
    }
}
