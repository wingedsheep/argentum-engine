package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val KaradorGhostChieftain = card("Karador, Ghost Chieftain") {
    manaCost = "{5}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Centaur Spirit"
    power = 3
    toughness = 4
    oracleText = "This spell costs {1} less to cast for each creature card in your graveyard.\n" +
        "Once during each of your turns, you may cast a creature spell from your graveyard."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.CardsInGraveyardMatchingFilter(filter = GameObjectFilter.Creature)
            )
        )
    }
    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Creature,
            duringYourTurnOnly = true,
            oncePerTurn = true
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "207"
        artist = "Todd Lockwood"
        flavorText = "\"Death tried to uncrown me. But now I return, king of a greater realm.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7eb0144-34f8-43e1-95fe-f2ca62d88e5d.jpg?1783941175"
        ruling("2020-11-10", "You must pay the costs to cast that spell. If it has an alternative cost, you may cast it for that cost instead.")
        ruling("2020-11-10", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases (such as the commander tax), then apply any cost reductions (such as that of Karador). The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2020-11-10", "If you cast one creature spell from your graveyard and then have a new Karador come under your control in the same turn, you may cast another creature spell from your graveyard that turn.")
        ruling("2020-11-10", "You must follow the normal timing permissions and restrictions of the spell you cast from your graveyard.")
        ruling("2020-11-10", "Once you begin to cast the spell, losing control of Karador won't affect the spell. You can finish casting it as normal.")
        ruling("2020-11-10", "If a creature card is put into your graveyard during your main phase and the stack is empty, you have a chance to cast it before any player may attempt to remove that card from your graveyard.")
        ruling("2020-11-10", "If multiple effects allow you to play a card from your graveyard, you must announce which permission you're using as you begin to play the card.")
    }
}
