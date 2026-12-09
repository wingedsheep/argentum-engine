package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Plague of Vermin
 * {6}{B}
 * Sorcery
 * Starting with you, each player may pay any amount of life. Repeat this process until no one pays
 * life. Each player creates a 1/1 black Rat creature token for each 1 life they paid this way.
 *
 * One round is `forEachPlayerCollecting(EachStartingWithYou)` over a `MayPayAnyAmountOfLife` whose
 * branch records the payer once per life paid (`storePlayer(times = X)`) — a tally. The round
 * repeats while anyone paid in it, so the process only ends after a full round of declines, and a
 * player who declined may pay again next round (ruling). Every round's tally is aggregated by the
 * loop; afterwards each player creates one Rat per entry naming them (`tallyIn`).
 */
val PlagueOfVermin = card("Plague of Vermin") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Starting with you, each player may pay any amount of life. Repeat this process until no one " +
        "pays life. Each player creates a 1/1 black Rat creature token for each 1 life they paid this way."

    spell {
        effect = Effects.Pipeline {
            val (lifePaid) = repeatCollecting(
                repeatWhile = { (paidThisRound) ->
                    RepeatCondition.WhileCondition(Conditions.CollectionContainsMatch(paidThisRound))
                }
            ) {
                val (paidThisRound) = forEachPlayerCollecting(Player.EachStartingWithYou) {
                    var paid: CollectionSlot? = null
                    run(
                        Effects.MayPayAnyAmountOfLife(
                            Effects.Pipeline { paid = storePlayer(times = DynamicAmounts.xValue(), name = "lifePaid") }
                        )
                    )
                    listOf(checkNotNull(paid))
                }
                listOf(paidThisRound)
            }
            forEachPlayer(Player.EachStartingWithYou) {
                run(
                    Effects.CreateToken(
                        count = DynamicAmounts.tallyIn(lifePaid),
                        power = 1,
                        toughness = 1,
                        colors = setOf(Color.BLACK),
                        creatureTypes = setOf("Rat")
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/231613d6-d3b8-4b41-bc93-4d5da3fec5d0.jpg?1783942753"
        ruling("2008-05-01", "In a game of N players, the process ends when all N players in sequence (starting with you) choose not to pay life. It doesn't end the first time a player chooses not to pay life. If a player chooses not to pay life but the process continues, that player may pay life the next time the process gets around to them.")
        ruling("2008-05-01", "The amount of life a player may spend must be equal to or less than that player's life total; you can't spend life you haven't got.")
        ruling("2008-05-01", "If a player chooses to spend life, their life total goes down immediately. This will affect how much life that player can spend the next time the process gets around to them. If a player chooses to pay life three different times during this process, for example, that counts as three separate instances of losing life, not as one.")
        ruling("2008-05-01", "After the process stops, the total amount of life each player paid this way is calculated. That's how many tokens each player gets. All the tokens enter at the same time.")
        ruling("2008-05-01", "In a Two-Headed Giant game, each player on a team gets a chance to pay life. The team's life total is adjusted in between.")
    }
}
