package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chronatog Totem
 * {3}
 * Artifact
 * {T}: Add {U}.
 * {1}{U}: This artifact becomes a 1/2 blue Atog artifact creature until end of turn.
 * {0}: This creature gets +3/+3 until end of turn. You skip your next turn. Activate only once each
 * turn and only if this permanent is a creature.
 */
val ChronatogTotem = card("Chronatog Totem") {
    manaCost = "{3}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "{T}: Add {U}.\n" +
        "{1}{U}: This artifact becomes a 1/2 blue Atog artifact creature until end of turn.\n" +
        "{0}: This creature gets +3/+3 until end of turn. You skip your next turn. Activate only once each turn and only if this permanent is a creature."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        effect = Effects.BecomeCreature(
            power = 1,
            toughness = 2,
            creatureTypes = setOf("Atog"),
            addTypes = setOf("ARTIFACT"),
            colors = setOf(Color.BLUE.name),
        )
    }

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self) then Effects.SkipNextTurn()
        restrictions = listOf(
            ActivationRestriction.OncePerTurn,
            ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Creature)),
        )
        description = "{0}: This creature gets +3/+3 until end of turn. You skip your next turn. " +
            "Activate only once each turn and only if this permanent is a creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "252"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5acd482c-9815-4ff5-99ef-fb1a014251bb.jpg?1783943199"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
