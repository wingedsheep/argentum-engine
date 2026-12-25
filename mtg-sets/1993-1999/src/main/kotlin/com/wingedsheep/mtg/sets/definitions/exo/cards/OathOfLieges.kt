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
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val OathOfLieges = card("Oath of Lieges") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player chooses target player who controls more " +
        "lands than they do and is their opponent. The first player may search their library for a basic " +
        "land card, put that card onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        target(TargetPlayer(
            chooser = TargetChooser.TriggeringPlayer,
            restriction = Conditions.All(
                Conditions.candidateIsOpponentOf(Player.ActivePlayer),
                Conditions.CompareAmounts(
                    DynamicAmounts.count(Player.Candidate, Zone.BATTLEFIELD, GameObjectFilter.Land),
                    ComparisonOperator.GT,
                    DynamicAmounts.count(Player.ActivePlayer, Zone.BATTLEFIELD, GameObjectFilter.Land)
                )
            )
        ))
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            destination = SearchDestination.BATTLEFIELD
        )))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/470a2092-eeda-4557-8cee-ac401b61a225.jpg?1783946530"
        ruling("2009-10-01", "The ability can only target an opponent of the current player.")
        ruling("2009-10-01", "The targeted player controlling more lands than the current player is a part of the targeting requirement. A player can't be targeted by this ability unless it's true, and the ability doesn't resolve if it's no longer true at that time.")
        ruling("2008-08-01", "Shuffling the library is part of the optional effect. The player only shuffles if they chose to search.")
        ruling("2004-10-04", "The land card enters under the current player's control.")
        ruling("2004-10-04", "Because the \"search\" requires you to find a card with certain characteristics, you don't have to find the card if you don't want to.")
    }
}
