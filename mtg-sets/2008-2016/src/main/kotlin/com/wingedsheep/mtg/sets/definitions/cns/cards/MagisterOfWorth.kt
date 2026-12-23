package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagisterOfWorth = card("Magister of Worth") {
    manaCost = "{4}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Will of the council — When this creature enters, starting with you, each player votes for grace " +
        "or condemnation. If grace gets more votes, each player returns each creature card from their " +
        "graveyard to the battlefield. If condemnation gets more votes or the vote is tied, destroy all " +
        "creatures other than this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val (grace, condemnation) = vote("grace", "condemnation")
            run(Effects.If(
                Conditions.CompareAmounts(grace.amount, ComparisonOperator.GT, condemnation.amount),
                Effects.Pipeline {
                    val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Creature))
                    move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                },
                Effects.ForEachInGroup(GroupFilter.AllOtherCreatures, Effects.Destroy(EffectTarget.IterationEntity))
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "John Stanko"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21739c08-054a-4ede-b551-de7de3f50bfe.jpg?1783939371"
        ruling("2014-05-29", "Players can't do anything after they finish voting but before the spell or ability that included the vote finishes resolving.")
        ruling("2014-05-29", "You must vote for one of the available options. You can't abstain.")
        ruling("2014-05-29", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2014-05-29", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2014-05-29", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
    }
}
