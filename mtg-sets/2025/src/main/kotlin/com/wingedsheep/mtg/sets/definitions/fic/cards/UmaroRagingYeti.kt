package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val UmaroRagingYeti = card("Umaro, Raging Yeti") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Yeti Berserker"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "At the beginning of combat on your turn, choose one at random —\n" +
        "• Other creatures you control get +3/+0 and gain trample until end of turn.\n" +
        "• Discard your hand, then draw four cards.\n" +
        "• Umaro deals 5 damage to any target."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Modal(
            chooseAtRandom = true,
            modes = listOf(
                mode("Other creatures you control get +3/+0 and gain trample") {
                    effect = Patterns.Group.pumpAndGrantToAll(3, 0, Keyword.TRAMPLE, GroupFilter.OtherCreaturesYouControl)
                },
                mode("Discard your hand and draw four cards") {
                    effect = Patterns.Hand.discardHand() then Effects.DrawCards(4)
                },
                mode("Deal 5 damage to any target") {
                    val t = target(Targets.Any)
                    effect = Effects.DealDamage(5, t)
                }
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Norikatsu Miyoshi"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31aed8e9-44be-4e7c-85ac-a084eaecaea7.jpg?1783906353"
        ruling("2025-06-06", "As you put Umaro's triggered ability on the stack, you choose a mode at random. Players can respond to the ability knowing which mode was chosen.")
        ruling("2025-06-06", "In the incredibly rare case where there is no legal target for the last mode, that mode can't be chosen. The first two modes are always eligible to be chosen.")
    }
}
