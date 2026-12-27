package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantEnterTheBattlefield
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BadWolfBay = card("Bad Wolf Bay") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "At the beginning of combat on your turn, exile up to one target creature. Return it to the battlefield under its owner's control at the beginning of the next end step.\nWhen chaos ensues, cards can't enter from exile this turn. Then planeswalk."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val creature = target(TargetFilter.Creature, optional = true)
        effect = Effects.Exile(creature) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.PutOntoBattlefield(creature, fromZone = Zone.EXILE),
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GrantStaticAbility(
            CantEnterTheBattlefield(GameObjectFilter.Any, fromZones = setOf(Zone.EXILE)),
            target = EffectTarget.Controller,
        ) then VariantEffects.planeswalk()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "569"
        artist = "Kamila Szutenberg"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a068875e-9294-403d-a6db-15092b6c42d3.jpg?1783914485"
        ruling("2023-10-13", "You planeswalk immediately as the chaos ability resolves.")
    }
}
