package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val OathOfGhouls = card("Oath of Ghouls") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player chooses target player whose graveyard has " +
        "fewer creature cards in it than their graveyard does and is their opponent. The first player may " +
        "return a creature card from their graveyard to their hand."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        target(TargetPlayer(
            chooser = TargetChooser.TriggeringPlayer,
            restriction = Conditions.All(
                Conditions.candidateIsOpponentOf(Player.ActivePlayer),
                Conditions.CompareAmounts(
                    DynamicAmounts.count(Player.Candidate, Zone.GRAVEYARD, GameObjectFilter.Creature),
                    ComparisonOperator.LT,
                    DynamicAmounts.count(Player.ActivePlayer, Zone.GRAVEYARD, GameObjectFilter.Creature)
                )
            )
        ))
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Effects.May(Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature)
            val chosen = chooseExactly(1, cards)
            move(chosen, CardDestination.ToZone(Zone.HAND))
        }))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Brom"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1102f35a-ae62-479d-b61c-31a82978aedd.jpg?1783946515"
        ruling("2009-10-01", "The ability can only target an opponent of the current player.")
        ruling("2009-10-01", "The targeted player’s graveyard having fewer creature cards in it than the current player’s is a part of the targeting requirement. A player can’t be targeted by this ability unless it’s true, and the ability doesn’t resolve if it’s no longer true at that time.")
    }
}
