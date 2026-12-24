package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ProtectionRacket = card("Protection Racket") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, repeat the following process for each opponent in turn order. " +
        "Reveal the top card of your library. That player may pay life equal to that card's mana value. If " +
        "they do, exile that card. Otherwise, put it into your hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            forEachPlayer(Player.EachOpponent) {
                val top = gather(CardSource.TopOfLibrary(1, Player.ControllerOfSource), revealed = true)
                ifNotEmpty(top) {
                    run(Effects.MayPay(
                        cost = Effects.PayDynamicLife(DynamicAmounts.manaValueOf(top)),
                        then = Effects.Exile(top.asTarget),
                        otherwise = Effects.ReturnToHand(top.asTarget)
                    ))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/7723cf0b-de49-44f6-a52e-6e339a080457.jpg?1783923364"
    }
}
