package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val BalancingAct = card("Balancing Act") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Each player chooses a number of permanents they control equal to the number of permanents " +
        "controlled by the player who controls the fewest, then sacrifices the rest. Each player discards " +
        "cards the same way."

    spell {
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(
                DynamicAmounts.fewestControlledBySinglePlayer(GameObjectFilter.Permanent), GameObjectFilter.Permanent
            )

            val toDiscard = collectFrom(Player.ActivePlayerFirst) {
                val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
                chooseExactlySplit(
                    DynamicAmounts.leastAmongPlayers(DynamicAmounts.cardsInYourHand()),
                    from = hand,
                    chooser = Chooser.Controller,
                    selectedLabel = "Keep",
                    remainderLabel = "Discard",
                    prompt = "Choose cards to keep; discard the rest."
                ).remainder
            }
            discard(toDiscard)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d6cb368-43f7-4d06-9cd5-492df5766567.jpg?1783945282"
    }
}
