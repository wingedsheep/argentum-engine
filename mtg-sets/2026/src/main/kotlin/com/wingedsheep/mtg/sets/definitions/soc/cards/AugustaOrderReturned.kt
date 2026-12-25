package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val AugustaOrderReturned = card("Augusta, Order Returned") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit Advisor"
    power = 1
    toughness = 3
    oracleText = "Flying, vigilance\n" +
        "Whenever Augusta attacks, each player exiles a card from their graveyard. When one or more " +
        "nonland cards are exiled this way, put that many +1/+1 counters on target attacking creature."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val exiled = collectFrom(Player.Each) {
                val card = chooseExactly(1, from = gather(Zone.GRAVEYARD))
                moveTracked(card, CardDestination.ToZone(Zone.EXILE))
            }
            val nonlands = filter(exiled, GameObjectFilter.Nonland)
            ifNotEmpty(nonlands) {
                run(Effects.ReflexiveTrigger(
                    action = Effects.StoreNumber("nonlandsExiled", nonlands.count),
                    optional = false
                ) {
                    val attacker = target(TargetFilter.AttackingCreature)
                    effect = Effects.AddDynamicCounters(
                        CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.storedNumber("nonlandsExiled"), attacker
                    )
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Bryan Sola"
        flavorText = "\"I won't leave my students without a guide.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0d1df84-0cb6-44fb-9916-d766d93f1519.jpg?1783903864"
        ruling("2026-03-20", "You don't choose a target for Augusta's last ability at the time it triggers. Instead, a second \"reflexive\" ability triggers whenever one or more nonland cards are exiled this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
        ruling("2026-03-20", "As Augusta's last ability resolves, the player whose turn it is chooses a card to exile from their graveyard, then each other player in turn order does the same, then all of the chosen cards are exiled at the same time. Each player will know the choices made by the players who chose before them.")
    }
}
