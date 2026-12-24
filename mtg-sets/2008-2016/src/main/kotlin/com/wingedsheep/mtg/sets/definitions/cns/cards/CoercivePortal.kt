package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CoercivePortal = card("Coercive Portal") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Will of the council — At the beginning of your upkeep, starting with you, each player votes for " +
        "carnage or homage. If carnage gets more votes, sacrifice this artifact and destroy all nonland " +
        "permanents. If homage gets more votes or the vote is tied, draw a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val (carnage, homage) = vote("carnage", "homage")
            run(Effects.If(
                Conditions.CompareAmounts(carnage.amount, ComparisonOperator.GT, homage.amount),
                Effects.SacrificeTarget(EffectTarget.Self) then Effects.DestroyAll(GameObjectFilter.NonlandPermanent),
                Effects.DrawCards(1)
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "56"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b010ece6-ccb9-4237-8682-2e147220f908.jpg?1783939369"
        ruling("2014-05-29", "You must vote for one of the available options. You can't abstain.")
        ruling("2014-05-29", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2014-05-29", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2014-05-29", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2014-05-29", "Players can't do anything after they finish voting but before the spell or ability that included the vote finishes resolving.")
    }
}
