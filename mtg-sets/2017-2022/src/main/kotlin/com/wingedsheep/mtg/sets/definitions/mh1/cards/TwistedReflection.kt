package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TwistedReflection = card("Twisted Reflection") {
    manaCost = "{1}{U}"
    colorIdentity = "BU"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Target creature gets -6/-0 until end of turn.\n" +
        "• Switch target creature's power and toughness until end of turn.\n" +
        "Entwine {B} (Choose both if you pay the entwine cost.)"

    entwine("{B}")

    spell {
        entwineModal {
            mode("Target creature gets -6/-0 until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(-6, 0, t)
            }
            mode("Switch target creature's power and toughness until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.SwitchPowerToughness(t)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1d4d408-df74-45f7-925b-3cbff9a0304c.jpg?1783933135"
        ruling("2019-06-14", "Twisted Reflection is always a blue spell. It’s not also black if you paid its entwine cost.")
        ruling("2019-06-14", "If Twisted Reflection is entwined, its two modes may each target the same creature, or they may target two different creatures.")
        ruling("2021-03-19", "Effects that switch a creature’s power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it’s a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Switching a creature’s power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
    }
}
