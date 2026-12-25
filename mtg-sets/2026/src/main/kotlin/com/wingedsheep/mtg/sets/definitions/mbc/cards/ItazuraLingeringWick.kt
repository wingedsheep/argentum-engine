package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ItazuraLingeringWick = card("Itazura, Lingering Wick") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Spirit"
    power = 1
    toughness = 5
    oracleText = "At the beginning of your upkeep, exile the top three cards of your library. Each opponent " +
        "secretly chooses a number 0 or greater. Then those numbers are revealed. Choose an opponent with " +
        "the highest number. Itazura deals that much damage to them, then they may cast a spell from among " +
        "those cards without paying its mana cost. You put a card from among them that wasn't cast this " +
        "way into your hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(3))
            exile(cards)
            val high = CollectionSlot("highestBidders")
            run(Effects.SecretNumbers(
                participants = listOf(Player.EachOpponent),
                maxValue = DynamicAmounts.fixed(Int.MAX_VALUE),
                outcomeMinValue = 0,
                storeHighestPlayers = high,
                then = Effects.Pipeline {
                    val winner = chooseExactly(1, high, prompt = "Choose a highest bidder")
                    run(Effects.DealDamage(DynamicAmounts.xValue(), winner.asTarget))
                    val available = filter(cards, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
                    forEachPlayer(winner.asPlayers) {
                        castOneForFree(available)
                    }
                    val remaining = filter(cards, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
                    toHand(chooseExactly(1, remaining))
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Room 8 Studio"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/414c5fd9-e1be-4b82-9aec-85c19ca0f480.jpg?1792741657"
    }
}
