package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Pox = card("Pox") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player loses a third of their life, then discards a third of the cards in their hand, then " +
        "sacrifices a third of the creatures they control of their choice, then sacrifices a third of the " +
        "lands they control of their choice. Round up each time."

    spell {
        effect = Effects.Pipeline {
            run(Effects.ForEachPlayer(
                Player.ActivePlayerFirst,
                Effects.LoseLife(
                    DynamicAmounts.nonNegative(DynamicAmounts.lifeTotal(Player.You)) divRoundedUp 3,
                    EffectTarget.Controller
                )
            ))
            discardTogether(Player.Each, DynamicAmounts.cardsInYourHand() divRoundedUp 3)

            // Finish everyone's choices for each instruction before sacrificing those permanents together.
            for (kind in listOf(GameObjectFilter.Creature, GameObjectFilter.Land)) {
                val selected = collectFrom(Player.ActivePlayerFirst) {
                    val permanents = gather(CardSource.ControlledPermanents(Player.You, kind))
                    chooseExactly(
                        permanents.count divRoundedUp 3, permanents,
                        prompt = "Choose ${kind.description} permanents to sacrifice",
                        useTargetingUI = true
                    )
                }
                sacrifice(selected)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Cornelius Brudi"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a914138c-a593-414c-bbcb-83d3c1bc4f6f.jpg?1783947495"
        ruling("2007-09-16", "The losses, discards, and sacrifices are rounded up. For example, if you have 5 life, you'll lose 2 life, leaving you at 3 life. (Five divided by three is one and two-thirds. Rounding that up to the nearest whole number gives you two.)")
        ruling("2007-09-16", "Each part of Pox's effect is processed separately. For each part, first the player whose turn it is makes all necessary choices (such as which cards to discard), then each other player in turn order chooses, then the actions happen at the same time. Then Pox's effect moves to the next stage.")
        ruling("2007-09-16", "The number you need to lose, discard, or sacrifice isn't calculated until it's time to perform that part of the effect. For example, if your opponent casts Pox and you discard Dodecapod as part of Pox's discard effect, Dodecapod will be put onto the battlefield instead of into your graveyard. Then, when determining how many creatures you need to sacrifice, the Dodecapod is taken into account.")
    }
}
