package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SloppityBilepiper = card("Sloppity Bilepiper") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 3
    toughness = 3
    oracleText = "Jolly Gutpipes — {2}, {T}, Sacrifice a creature: The next creature spell you cast this turn has " +
        "cascade. (When you next cast a creature spell, exile cards from the top of your library until you " +
        "exile a nonland card that costs less. You may cast it without paying its mana cost. Put the " +
        "exiled cards on the bottom in a random order.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.GrantNextSpellKeyword(Keyword.CASCADE, GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Ørjan Ruttenborg Svendsen"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7eadbe1b-12a2-4791-b51d-e5eebf652af6.jpg?1783920905"
        ruling("2022-10-07", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2022-10-07", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2022-10-07", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2022-10-07", "If you activate the ability of more than one Sloppity Bilepiper (or the same one more than once) in the same turn, the next creature spell you cast will have that many instances of cascade, each of which will trigger separately.")
        ruling("2022-10-07", "Two new cards in this set give the next spell you cast cascade. This means that the next spell you cast gains cascade as you begin to cast it by putting it on the stack, and the cascade ability will trigger when you finish casting that spell.")
        ruling("2022-10-07", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2022-10-07", "You exile the cards face up. All players will be able to see them.")
        ruling("2022-10-07", "As Sloppity Bilepiper's activated ability resolves, it creates a continuous effect that won't begin to apply until you start casting a creature spell this turn. It applies to that spell and the timestamp of that effect is the time that the object was put on the stack.")
        ruling("2022-10-07", "See also \"Returning Keyword Ability: Cascade\" in general notes.")
        ruling("2022-10-07", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2022-10-07", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2022-10-07", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
    }
}
