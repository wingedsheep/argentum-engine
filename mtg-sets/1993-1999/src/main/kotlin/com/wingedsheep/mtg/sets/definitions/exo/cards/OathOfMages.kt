package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val OathOfMages = card("Oath of Mages") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player chooses target player who has more life " +
        "than they do and is their opponent. The first player may have this enchantment deal 1 damage to " +
        "the second player."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        val opponent = target(TargetPlayer(
            chooser = TargetChooser.TriggeringPlayer,
            restriction = Conditions.All(
                Conditions.candidateIsOpponentOf(Player.ActivePlayer),
                Conditions.CompareAmounts(
                    DynamicAmounts.lifeTotal(Player.Candidate),
                    ComparisonOperator.GT,
                    DynamicAmounts.lifeTotal(Player.ActivePlayer)
                )
            )
        ))
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Effects.May(Effects.DealDamage(1, opponent)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Keith Parkinson"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed8708d2-2c73-4da5-b6ff-41c083b59caa.jpg?1783946510"
        ruling("2009-10-01", "The ability can only target an opponent of the current player.")
        ruling("2009-10-01", "The targeted player having more life than the current player is a part of the targeting requirement. A player can’t be targeted by this ability unless it’s true, and the ability doesn’t resolve if it’s no longer true at that time.")
    }
}
