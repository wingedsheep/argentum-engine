package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.references.Player

val AlexanderShipsFool = card("Alexander, Ship's Fool") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Klingon Human"
    power = 3
    toughness = 5
    oracleText = "Vigilance, haste\n" +
        "{T}: Each player reveals the top card of their library, then draws a card. Alexander deals X " +
        "damage to a random opponent, where X is the greatest mana value among cards revealed this way."

    keywords(Keyword.VIGILANCE, Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, player = Player.Each), revealed = true)
            val greatest = filter(cards, CollectionFilter.GreatestManaValue)
            val amount = storeNumber(DynamicAmounts.manaValueOf(greatest))
            run(Effects.ForEachPlayer(Player.Each, Effects.DrawCards(1)))
            val opponents = collectFrom(Player.EachOpponent) { storePlayer() }
            val opponent = chooseRandom(1, opponents)
            run(Effects.DealDamage(amount.amount, opponent.asTarget))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Javier Charro"
        flavorText = "Eager to prove himself, slow to learn."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c7d8bbd-7ee3-4e02-9978-403a84c29fe5.jpg?1793197401"
        ruling("2026-10-07", "If a card in a library has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
        ruling("2026-10-07", "Except in some very unusual cases, the card each player reveals is the one they'll draw.")
    }
}
