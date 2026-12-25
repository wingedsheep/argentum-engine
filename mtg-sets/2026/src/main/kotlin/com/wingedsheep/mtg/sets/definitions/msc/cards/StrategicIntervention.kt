package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StrategicIntervention = card("Strategic Intervention") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control attacks alone, it gets +1/+1 until end of turn. Tap up to one " +
        "target creature defending player controls."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        val t = target(TargetFilter.Creature.defendingPlayerControls(), optional = true)
        effect = Effects.ModifyStats(1, 1, EffectTarget.TriggeringEntity) then Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "609"
        artist = "Elizabeth Peiró"
        flavorText = "\"Tell Fury the intelligence checked out and we're taking out the trash now. This HYDRA cell didn't stand a chance.\"\n—Phil Coulson, Agent of S.H.I.E.L.D."
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31bee242-ce53-4c87-8410-1cdacdc56eaf.jpg?1783903078"
    }
}
