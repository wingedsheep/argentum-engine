package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrisonersDilemma = card("Prisoner's Dilemma") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each opponent secretly chooses silence or snitch, then the choices are revealed. If each opponent " +
        "chose silence, Prisoner's Dilemma deals 4 damage to each of them. If each opponent chose snitch, " +
        "Prisoner's Dilemma deals 8 damage to each of them. Otherwise, Prisoner's Dilemma deals 12 damage " +
        "to each opponent who chose silence.\n" +
        "Flashback {5}{R}{R}"

    spell {
        effect = Effects.Pipeline {
            val (silent, snitches) = opponentsSecretlyChoose("Silence", "Snitch")
            val opponents = EffectTarget.PlayerRef(Player.EachOpponent)
            run(Effects.If(
                Conditions.CompareAmounts(snitches.count, ComparisonOperator.EQ, 0),
                Effects.DealDamage(4, opponents),
                Effects.If(
                    Conditions.CompareAmounts(silent.count, ComparisonOperator.EQ, 0),
                    Effects.DealDamage(8, opponents),
                    Effects.DealDamage(12, EffectTarget.PlayerRef(silent.asPlayers)),
                ),
            ))
        }
    }

    keywordAbility(KeywordAbility.flashback("{5}{R}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d678e736-7c29-433a-9a2a-b78749252377.jpg?1783913044"
        ruling("2024-02-02", "Choices are made during the resolution of Prisoner's Dilemma, so any responses to Prisoner's Dilemma must be made without knowing the outcome of those choices. Have fun iterating!")
    }
}
