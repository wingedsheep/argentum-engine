package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChimericCoils = card("Chimeric Coils") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}{1}: This artifact becomes an X/X Construct artifact creature. Sacrifice it at the beginning " +
        "of the next end step."

    activatedAbility {
        cost = Costs.Mana("{X}{1}")
        effect = Effects.BecomeCreature(
            power = DynamicAmounts.xValue(), toughness = DynamicAmounts.xValue(),
            creatureTypes = setOf("Construct"), addTypes = setOf(CardType.ARTIFACT.name),
            duration = Duration.Permanent
        ) then Effects.CreateDelayedTrigger(
            step = Step.END, effect = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Michael Sutfin"
        flavorText = "The energy that infuses the rings with life also melts them away, leaving only useless puddles of slag."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cbe14e2-89f2-4458-a84f-08ed3c6ae3d7.jpg?1783944384"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2004-12-01", "If X is 0, Chimeric Coils becomes a 0/0 creature and is put into its owner's graveyard.")
    }
}
