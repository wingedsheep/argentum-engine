package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val LunarHatchling = card("Lunar Hatchling") {
    manaCost = "{4}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Alien Beast"
    power = 6
    toughness = 6
    oracleText = "Flying, trample\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)\n" +
        "Escape—{4}{G}{U}, Exile a land you control, Exile five other cards from your graveyard. (You may " +
        "cast this card from your graveyard for its escape cost.)"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    keywordAbility(KeywordAbility.escape(
        "{4}{G}{U}",
        Costs.additional.Composite(listOf(
            Costs.additional.ExileCards(1, GameObjectFilter.Land, fromZone = CostZone.BATTLEFIELD),
            Costs.additional.ExileOtherCards(5)
        ))
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cd60763-8954-4502-99ef-f4f38bf7671b.jpg?1783914629"
        ruling("2023-10-13", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
        ruling("2023-10-13", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2023-10-13", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2023-10-13", "After an escaped permanent spell resolves, it enters the battlefield and will return to its owner's graveyard if it dies later.")
        ruling("2023-10-13", "Unlike the normal cycling ability, basic landcycling doesn't allow you to draw a card. Instead, it lets you search your library for a basic land card. You don't choose the type of basic land card you'll find until you're performing the search. After you choose a basic land card in your library, you reveal it, put it into your hand, then shuffle your library.")
        ruling("2023-10-13", "Basic landcycling is a form of cycling. Any ability that triggers on a card being cycled also triggers on a card being basic landcycled. Any ability that stops a cycling ability from being activated also stops a basic landcycling ability from being activated.")
        ruling("2023-10-13", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2023-10-13", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
    }
}
