package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Counterpoint = card("Counterpoint") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Instant"
    oracleText = "Counter target spell. You may cast a creature, instant, sorcery, or planeswalker spell from your " +
        "graveyard with mana value less than or equal to that spell's mana value without paying its mana " +
        "cost."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val limit = storeNumber(DynamicAmounts.manaValueOf(t))
            run(Effects.CounterSpell())
            val cards = gather(Zone.GRAVEYARD, filter = GameObjectFilter.CreatureOrPlaneswalker or GameObjectFilter.InstantOrSorcery)
            castOneForFree(cards, filter = GameObjectFilter.Any.manaValueAtMostDynamic(limit.amount))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Brian Valeza"
        flavorText = "\"Nice theory, but I'm going to have to poke some holes in it.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b74caf65-1e6c-444e-9121-906ba7e8ea20.jpg?1783913041"
        ruling("2024-02-02", "If the target spell is an illegal target as Counterpoint tries to resolve, it won’t resolve and none of its effects will happen.")
        ruling("2024-02-02", "Alternatively, if the target spell is still a legal target but can’t be countered, Counterpoint will still resolve and allow you to cast a spell from your graveyard with mana value less than or equal to the target spell’s mana value.")
        ruling("2024-02-02", "If you cast a spell “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2024-02-02", "You cast the card from your graveyard as Counterpoint resolves. You can’t wait to cast it later in the turn. Timing restrictions based on the card’s types are ignored.")
        ruling("2024-02-02", "If a spell you cast has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-02-02", "If the target spell has {X} in its mana cost, use the value chosen for X when determining that spell’s mana value.")
    }
}
