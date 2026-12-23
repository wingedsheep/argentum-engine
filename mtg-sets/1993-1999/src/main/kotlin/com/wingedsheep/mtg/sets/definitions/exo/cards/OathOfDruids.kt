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

val OathOfDruids = card("Oath of Druids") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player chooses target player who controls more " +
        "creatures than they do and is their opponent. The first player may reveal cards from the top of " +
        "their library until they reveal a creature card. If the first player does, that player puts that " +
        "card onto the battlefield and all other cards revealed this way into their graveyard."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        target(TargetPlayer(
            chooser = TargetChooser.TriggeringPlayer,
            restriction = Conditions.All(
                Conditions.candidateIsOpponentOf(Player.ActivePlayer),
                Conditions.CompareAmounts(
                    DynamicAmounts.count(Player.Candidate, Zone.BATTLEFIELD, GameObjectFilter.Creature),
                    ComparisonOperator.GT,
                    DynamicAmounts.count(Player.ActivePlayer, Zone.BATTLEFIELD, GameObjectFilter.Creature)
                )
            )
        ))
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Effects.May(Effects.Pipeline {
            val (creature, cards) = gatherUntilMatch(GameObjectFilter.Creature)
            reveal(cards)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            toGraveyard(exclude(cards, creature))
        }))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf14de50-d123-400c-862e-2c95fd2aa23f.jpg?1783946504"
        ruling("2009-10-01", "The targeted player controlling more creatures than the current player is a part of the targeting requirement. A player can't be targeted by this ability unless it's true, and the ability doesn't resolve if it's no longer true at that time.")
        ruling("2009-10-01", "The ability can only target an opponent of the current player.")
    }
}
