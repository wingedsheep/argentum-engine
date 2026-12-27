package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TyrantsChoice = card("Tyrant's Choice") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Will of the council — Starting with you, each player votes for death or torture. If death gets more votes, each opponent sacrifices a creature of their choice. If torture gets more votes or the vote is tied, each opponent loses 4 life."

    spell {
        effect = Effects.Pipeline {
            val (death, torture) = vote("death", "torture")
            run(Effects.If(
                Conditions.CompareAmounts(death.amount, ComparisonOperator.GT, torture.amount),
                Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.EachOpponent)),
                Effects.LoseLife(4, EffectTarget.PlayerRef(Player.EachOpponent))
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/533fd990-d3f9-41c6-b979-7f1211da8004.jpg?1783939375"
        ruling("2014-05-29", "You must vote for one of the available options. You can't abstain.")
        ruling("2014-05-29", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2014-05-29", "Players can't do anything after they finish voting but before the spell or ability that included the vote finishes resolving.")
        ruling("2014-05-29", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2014-05-29", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2014-05-29", "If death gets more votes, each opponent chooses and sacrifices a creature they control. None of these creatures are targeted. An opponent could sacrifice a creature with protection from black, for example.")
    }
}
