package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DisruptionAura = card("Disruption Aura") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact\n" +
        "Enchanted artifact has \"At the beginning of your upkeep, sacrifice this artifact unless you pay " +
        "its mana cost.\""

    auraTarget = TargetObject(filter = TargetFilter.Artifact)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.PayOrSuffer(
                    cost = Costs.pay.OwnManaCost,
                    suffer = Effects.SacrificeTarget(EffectTarget.Self)
                )
            ),
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Ron Spears"
        flavorText = "Vedalken weapons sold to outsiders are as dependable as the vedalken themselves."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/864b6f7e-4e08-465d-b9c7-d1a167850cf9.jpg?1783944405"
        ruling("2004-12-01", "Mana cost includes any requirements for colored mana, although most artifacts don’t have any color requirements.")
        ruling("2004-12-01", "If the enchanted artifact has X in its mana cost, X is 0.")
    }
}
