package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KarnSilverGolem = card("Karn, Silver Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Golem"
    power = 4
    toughness = 4
    oracleText = "Whenever Karn blocks or becomes blocked, it gets -4/+4 until end of turn.\n" +
        "{1}: Target noncreature artifact becomes an artifact creature with power and toughness each equal " +
        "to its mana value until end of turn."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.blocks(), Triggers.self.becomesBlocked())
        effect = Effects.ModifyStats(-4, 4, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.BecomeCreatureWithManaValueStats(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "298"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/811a0988-2900-426c-9413-8f1778d99678.jpg?1783946305"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-10-04", "The blocking ability triggers only once no matter how many blockers are declared.")
    }
}
