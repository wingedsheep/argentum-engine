package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WonderscapeSage = card("Wonderscape Sage") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Moonfolk Wizard"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "{T}, Return a land you control to its owner's hand: Draw a card. Then discard a card unless that " +
        "land had a nonbasic land type."

    keywords(Keyword.FLYING)

    val nonbasic = (Subtype.ALL_LAND_TYPES - Subtype.ALL_BASIC_LAND_TYPES).map { Subtype(it) }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.ReturnToHand(GameObjectFilter.Land.withAnyOfSubtypes(nonbasic)))
        effect = Effects.DrawCards(1)
        description = "Return a land with a nonbasic land type to draw a card."
    }

    activatedAbility {
        val otherLands = nonbasic.fold(GameObjectFilter.Land) { filter, type -> filter.notSubtype(type) }
        cost = Costs.Composite(Costs.Tap, Costs.ReturnToHand(otherLands))
        effect = Effects.DrawCards(1) then Effects.Discard(1)
        description = "Return a land without a nonbasic land type to draw, then discard."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Daneen Wilkerson"
        flavorText = "\"I do not need to walk the land to find my way.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c949c600-cfb5-43e1-a410-e718cf36164a.jpg?1783911424"
        ruling("2024-06-07", "Wonderscape Sage's last ability doesn't care if the returned land was nonbasic. It only cares if the land had a nonbasic land type. For example, if you control Omo, Queen of Vesuva and return a Forest with an everything counter on it to your hand to pay the cost of Wonderscape Sage's last ability, you won't discard a card.")
        ruling("2024-06-07", "Use the subtypes of the returned land as it last existed on the battlefield to determine whether or not you must discard a card. For example, if you return a Copy Land that's a copy of Urza's Cave (a land with the types Urza's and Cave) to your hand to pay the cost of Wonderscape Sage's last ability, you won't discard a card.")
    }
}
