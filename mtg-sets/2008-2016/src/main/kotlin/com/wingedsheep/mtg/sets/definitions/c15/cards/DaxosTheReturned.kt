package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DaxosTheReturned = card("Daxos the Returned") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Zombie Soldier"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast an enchantment spell, you get an experience counter.\n" +
        "{1}{W}{B}: Create a white and black Spirit enchantment creature token. It has \"This creature's " +
        "power and toughness are each equal to the number of experience counters you have.\""

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Enchantment)
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{W}{B}")
        val experience = DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE)
        effect = Effects.CreateToken(
            power = 0, toughness = 0,
            colors = setOf(Color.WHITE, Color.BLACK),
            creatureTypes = setOf("Spirit"),
            enchantmentToken = true,
            staticAbilities = listOf(SetBasePowerToughnessDynamicStatic(experience, experience)),
            imageUri = "https://cards.scryfall.io/normal/front/0/3/03553980-53fa-4256-b478-c7e0e73e2b5b.jpg?1783938017",
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "43"
        artist = "Adam Paquette"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4abe142e-7e87-464b-be2a-ad2fc7aebd51.jpg?1783938107"
        ruling("2015-11-04", "The ability that defines the token’s power and toughness is part of the token’s copiable values. Copies of the token will also have that ability.")
        ruling("2015-11-04", "Putting an enchantment creature token onto the battlefield won’t cause Daxos’s first ability to trigger. On the other hand, constellation abilities trigger whenever an enchantment enters the battlefield under your control, so those abilities will trigger.")
        ruling("2015-11-04", "The power and toughness of the tokens will change as the number of experience counters you have does.")
        ruling("2015-11-04", "Each game pack includes a card labeled “Experience” with the suggestion “Place your experience counters here.” This card isn’t required for play. It’s simply a convenient spot to put your experience counters, which can be represented with dice, glass beads, or other small items.")
        ruling("2015-11-04", "Experience counters are the second kind of counters a player can have, joining poison.")
        ruling("2015-11-04", "All experience counters are identical, no matter how you got them. For example, the last ability will count experience counters that you got from the first ability, from another ability, from proliferating, and so on.")
    }
}
