package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Restore Balance — Time Spiral #38
 * Sorcery (no mana cost, white color indicator)
 * Suspend 6—{W}
 * Each player chooses a number of lands they control equal to the number of lands controlled by the
 * player who controls the fewest, then sacrifices the rest. Players sacrifice creatures and discard
 * cards the same way.
 *
 * Balance with suspend, but in a different order: lands, then creatures, then cards in hand, where
 * Balance discards before it sacrifices creatures. Each part is counted when it starts, collects
 * every player's choice in turn order, and only then moves all the unchosen objects at once.
 */
val RestoreBalance = card("Restore Balance") {
    manaCost = ""
    colorIdentity = "W"
    colorIndicator = "W"
    typeLine = "Sorcery"
    oracleText = "Suspend 6—{W}\n" +
        "Each player chooses a number of lands they control equal to the number of lands controlled by the " +
        "player who controls the fewest, then sacrifices the rest. Players sacrifice creatures and discard " +
        "cards the same way."

    spell {
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(
                DynamicAmounts.fewestControlledBySinglePlayer(GameObjectFilter.Land), GameObjectFilter.Land
            )

            // Counted after the lands are gone, so a sacrificed land creature isn't counted again.
            eachPlayerKeepsAndSacrificesRest(
                DynamicAmounts.fewestControlledBySinglePlayer(GameObjectFilter.Creature), GameObjectFilter.Creature
            )

            val cardsToDiscard = collectFrom(Player.ActivePlayerFirst) {
                val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
                chooseExactlySplit(
                    DynamicAmounts.leastAmongPlayers(DynamicAmounts.cardsInYourHand()),
                    from = hand,
                    chooser = Chooser.Controller,
                    selectedLabel = "Keep",
                    remainderLabel = "Discard",
                    prompt = "Choose cards to keep; the rest are discarded."
                ).remainder
            }
            discard(cardsToDiscard)
        }
    }

    keywordAbility(KeywordAbility.suspend("{W}", 6))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3be9788-2360-4ff0-b7f6-0bfbefa03ce0.jpg?1783943249"
        ruling(
            "2021-03-19",
            "As Restore Balance resolves, first the player whose turn it is chooses the appropriate number of " +
                "lands they control, then each other player in turn order does the same knowing the choices made " +
                "before them. Then all the lands that weren't chosen are sacrificed at the same time. Then, " +
                "starting with the player whose turn it is again, each player chooses the appropriate number of " +
                "creatures they control, then sacrifice their other creatures after all choices have been made. " +
                "Finally, players choose cards in hand without revealing them in the same order and discard the " +
                "remaining cards."
        )
        ruling(
            "2021-03-19",
            "Any abilities of the creatures sacrificed may modify or trigger on the lands being sacrificed, but " +
                "won't modify or trigger on the cards being discarded. Abilities of the sacrificed lands won't " +
                "modify or trigger on the creatures being sacrificed or the cards being discarded."
        )
    }
}
