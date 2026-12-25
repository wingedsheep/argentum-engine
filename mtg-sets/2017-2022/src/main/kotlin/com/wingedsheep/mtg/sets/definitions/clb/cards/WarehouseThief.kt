package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val WarehouseThief = card("Warehouse Thief") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Tiefling Rogue"
    power = 4
    toughness = 2
    oracleText = "{2}, {T}, Sacrifice an artifact or creature: Exile the top card of your library. Until the end of " +
        "your next turn, you may play that card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature or GameObjectFilter.Artifact))
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "205"
        artist = "Andrea Piparo"
        flavorText = "Wealthy patriars make up the vast majority of both his victims and his customers."
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e7a5951-4f71-47a0-ad80-f236f61d3f22.jpg?1783922726"
        ruling("2022-06-10", "You must pay all costs and follow all timing rules when playing a land or casting a spell this way. For example, you may only play a land this way during your main phase while the stack is empty, and only if you haven't previously played a land this turn.")
    }
}
