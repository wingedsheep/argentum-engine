package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val WondrousCrucible = card("Wondrous Crucible") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Permanents you control have ward {2}.\n" +
        "At the beginning of your end step, mill two cards, then exile a nonland card at random from your " +
        "graveyard. Copy it. You may cast the copy without paying its mana cost. (A copy of a permanent " +
        "spell becomes a token.)"

    staticAbility {
        ability = GrantWard(WardCost.Mana("{2}"), GroupFilter(GameObjectFilter.Permanent.youControl()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Patterns.Library.mill(2) then Effects.Pipeline {
            val graveyard = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Nonland)
            val random = chooseRandom(1, graveyard)
            val exiled = moveTracked(random, CardDestination.ToZone(Zone.EXILE))
            val copy = copyCards(exiled)
            castOneForFree(copy)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4cb4a2b-c48f-4d30-8e0d-f76579be1747.jpg?1783919716"
        ruling("2022-10-14", "If you cast a spell “without paying its mana cost,” you can’t pay any alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, you must pay those.")
        ruling("2022-10-14", "The card remains exiled no matter what happens to the copy.")
        ruling("2022-10-14", "If you don’t cast the copy (perhaps because there are no legal targets available or you don’t want to), the copy will cease to exist.")
        ruling("2022-10-14", "If the copy has {X} in its mana cost, you must choose 0 as the value of X.")
    }
}
