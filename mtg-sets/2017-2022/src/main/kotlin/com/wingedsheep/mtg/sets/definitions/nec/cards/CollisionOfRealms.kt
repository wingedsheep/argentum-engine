package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val CollisionOfRealms = card("Collision of Realms") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player shuffles all creatures they own into their library. Each player who shuffled a " +
        "nontoken creature into their library this way reveals cards from the top of their library until " +
        "they reveal a creature card, then puts that card onto the battlefield and the rest on the bottom " +
        "of their library in a random order."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = Player.Each)
            val shuffled = moveTracked(
                creatures, CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom)
            )
            // Every player shuffles, even those who returned no creature cards.
            forEachPlayer(Player.Each) { run(Effects.ShuffleLibrary()) }
            // Keep the outer move result visible to every owner. Each library contributes
            // at most one creature, and those creatures enter together after all reveals.
            val revealed = forEachPlayerAccumulating(Player.Each) {
                val eligible = filter(shuffled, GameObjectFilter.Any.ownedByYou().nontoken())
                val (_, seen) = gatherUntilMatch(
                    GameObjectFilter.Creature.nontoken(), count = DynamicAmounts.min(eligible.count, DynamicAmounts.fixed(1))
                )
                reveal(seen)
                seen
            }
            val hits = filter(revealed, GameObjectFilter.Creature.nontoken())
            val remainder = exclude(revealed, hits)
            move(hits, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
            forEachPlayer(Player.Each) {
                toLibraryBottom(filter(remainder, GameObjectFilter.Any.ownedByYou()), order = CardOrder.Random)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49618217-1bbb-498a-a6f0-f269ce7166a6.jpg?1783923992"
        ruling("2022-02-18", "Each player reveals and puts onto the battlefield one creature card or fewer. They don't reveal a card for each nontoken creature they shuffle into their library; it's just one creature card at most.")
        ruling("2022-02-18", "All creatures are shuffled into their owners' libraries at the same time. Then all players who shuffled nontoken creatures into their library this way reveal cards. Then all creature cards revealed this way enter the battlefield at the same time. Then all other cards are put on the bottom of their owners' libraries. Any abilities that triggered during this process are then put on the stack, starting by those controlled by the active player in an order of that player's choice, then continuing with each other player's abilities in turn order. The last player to put their abilities on the stack will be the first player to have their abilities resolve. A player who controls no creatures or who controls only creature tokens will still shuffle their library.")
    }
}
