package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Omnibian = card("Omnibian") {
    manaCost = "{1}{G}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Frog"
    power = 3
    toughness = 3
    oracleText = "{T}: Target creature becomes a Frog with base power and toughness 3/3 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.SetCreatureSubtypes(setOf("Frog"), t, Duration.EndOfTurn) then
            Effects.SetBasePowerAndToughness(3, 3, t, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Jim Nelson"
        flavorText = "\"This creature has hyperevolved chameleonic abilities. It no longer mimics its surroundings, instead forcing them to take on its form.\"\n—Simic research notes"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12a5a212-395c-427e-81b8-893745274068.jpg?1783943398"
        ruling("2006-05-01", "If the target creature has any counters on it that modify its power and toughness (such as a +1/+1 counter), those counters will continue to affect the creature after it becomes 3/3. In the example given, it will be 4/4.")
        ruling("2009-10-01", "If the target creature is affected by any effects that modify its power or toughness without setting them to specific values (such as from Giant Growth), Omnibian’s effect will be applied before those effects. In the example given, the creature will be 6/6.")
        ruling("2013-04-15", "This effect changes only the power, toughness, and creature type of the targeted creature. It does not cause that creature to lose any abilities.")
    }
}
