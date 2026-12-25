package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val OathOfScholars = card("Oath of Scholars") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player chooses target player who has more cards in " +
        "hand than they do and is their opponent. The first player may discard their hand and draw three " +
        "cards."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        target(TargetPlayer(
            chooser = TargetChooser.TriggeringPlayer,
            restriction = Conditions.All(
                Conditions.candidateIsOpponentOf(Player.ActivePlayer),
                Conditions.CompareAmounts(
                    DynamicAmounts.count(Player.Candidate, Zone.HAND),
                    ComparisonOperator.GT,
                    DynamicAmounts.count(Player.ActivePlayer, Zone.HAND)
                )
            )
        ))
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Effects.May(Patterns.Hand.discardHand() then Effects.DrawCards(3)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d61376ad-21c8-4d34-b37d-ed60877f5d4a.jpg?1783946523"
        ruling("2009-10-01", "The ability can only target an opponent of the current player.")
        ruling("2009-10-01", "The targeted player having more cards in their hand than the current player is a part of the targeting requirement. A player can’t be targeted by this ability unless it’s true, and the ability doesn’t resolve if it’s no longer true at that time.")
    }
}
