package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.references.Player

val Balor = card("Balor") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever this creature attacks or dies, choose one or more. Each mode must target a different " +
        "player.\n" +
        "• Target opponent draws three cards, then discards three cards at random.\n" +
        "• Target opponent sacrifices a nontoken artifact of their choice.\n" +
        "• This creature deals damage to target opponent equal to the number of cards in their hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.dies())
        effect = ModalEffect(
            modes = listOf(
                mode("Draw and discard three cards at random") {
                    val t = target(Targets.Opponent)
                    effect = Effects.DrawCards(3, t) then Patterns.Hand.discardRandom(3, t)
                },
                mode("Sacrifice a nontoken artifact") {
                    val t = target(Targets.Opponent)
                    effect = Effects.Sacrifice(GameObjectFilter.Artifact.nontoken(), 1, t)
                },
                mode("Damage equal to hand size") {
                    val t = target(Targets.Opponent)
                    effect = Effects.DealDamage(DynamicAmounts.zone(Player.TargetOpponent, Zone.HAND).count(), t)
                }
            ), chooseCount = 3, minChooseCount = 1, eachModeTargetsDifferent = true
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "162"
        artist = "Uriah Voth"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60c1b3da-e8e6-4118-a268-1e3871e6ffee.jpg?1783922744"
    }
}
