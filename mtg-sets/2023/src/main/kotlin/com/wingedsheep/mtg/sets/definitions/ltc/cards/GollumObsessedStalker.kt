package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GollumObsessedStalker = card("Gollum, Obsessed Stalker") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Halfling Horror"
    power = 1
    toughness = 1
    oracleText = "Skulk (This creature can't be blocked by creatures with greater power.)\n" +
        "At the beginning of your end step, each opponent dealt combat damage this game by a creature " +
        "named Gollum, Obsessed Stalker loses life equal to the amount of life you gained this turn."

    keywords(Keyword.SKULK)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val life = storeNumber(DynamicAmounts.lifeGainedThisTurn())
            forEachPlayer(Player.EachOpponent) {
                ifThen(Conditions.CombatDamageByCreatureNamedThisGame("Gollum, Obsessed Stalker")) {
                    run(Effects.LoseLife(life.amount, EffectTarget.Controller))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "John Di Giovanni"
        flavorText = "He hated the Ring and loved it, as he hated and loved himself."
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5a43cf0-60b3-4770-945c-41ee3ec54d5a.jpg?1783916031"
        ruling("2023-06-16", "Gollum, Obsessed Stalker's last ability counts the total amount of life you gained without taking into account any life you lost during that turn. For example, if you gained 3 life and lost 3 life earlier in the turn, each opponent dealt combat damage this game by a creature named Gollum, Obsessed Stalker loses 3 life.")
        ruling("2023-06-16", "Gollum, Obsessed Stalker's last ability counts players who were dealt combat damage by any creature named Gollum, Obsessed Stalker. It doesn't matter who controlled those creatures.")
    }
}
