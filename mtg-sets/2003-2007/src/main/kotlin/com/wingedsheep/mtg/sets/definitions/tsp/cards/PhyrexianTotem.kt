package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phyrexian Totem
 * {3}
 * Artifact
 * {T}: Add {B}.
 * {2}{B}: This artifact becomes a 5/5 black Phyrexian Horror artifact creature with trample until
 * end of turn.
 * Whenever this permanent is dealt damage, if it's a creature, sacrifice that many permanents.
 *
 * The intervening "if" reads a Totem that has left as it last existed on the battlefield, so one the
 * damage killed still makes its controller sacrifice (2006-09-25 ruling).
 */
val PhyrexianTotem = card("Phyrexian Totem") {
    manaCost = "{3}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "{T}: Add {B}.\n" +
        "{2}{B}: This artifact becomes a 5/5 black Phyrexian Horror artifact creature with trample until end of turn.\n" +
        "Whenever this permanent is dealt damage, if it's a creature, sacrifice that many permanents."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{2}{B}")
        effect = Effects.BecomeCreature(
            power = 5,
            toughness = 5,
            keywords = setOf(Keyword.TRAMPLE),
            creatureTypes = setOf("Phyrexian", "Horror"),
            addTypes = setOf("ARTIFACT"),
            colors = setOf(Color.BLACK.name),
        )
    }

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Creature)
        effect = Effects.Sacrifice(
            GameObjectFilter.Permanent,
            DynamicAmounts.triggerDamageAmount(),
            EffectTarget.Controller,
        )
        description = "Whenever this permanent is dealt damage, if it's a creature, sacrifice that many permanents."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "261"
        artist = "John Zeleznik"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/368b9fee-88ce-4725-82a5-335d8645aca2.jpg?1783943197"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2006-09-25", "When damage is dealt to Phyrexian Totem, its triggered ability will trigger. A number of permanents equal to the amount of damage dealt will be sacrificed when the ability resolves. It doesn't matter if Phyrexian Totem isn't on the battlefield when the ability resolves, as long as Phyrexian Totem was a creature as it left the battlefield. If one of the permanents sacrificed is Phyrexian Totem itself, the requisite number of other permanents must still be sacrificed.")
    }
}
