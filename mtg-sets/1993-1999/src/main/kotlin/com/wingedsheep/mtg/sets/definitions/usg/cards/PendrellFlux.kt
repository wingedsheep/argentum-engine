package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val PendrellFlux = card("Pendrell Flux") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"At the beginning of your upkeep, sacrifice this creature unless you pay " +
        "its mana cost.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.PayOrSuffer(Costs.pay.OwnManaCost, Effects.SacrificeTarget(EffectTarget.Self))
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Andrew Robinson"
        flavorText = "Devoured by the mists, Tolaria was stuck in time, trapped between two eternal heartbeats."
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34847e03-c529-415e-9d49-fd4647ca8892.jpg?1783946358"
        ruling("2004-10-04", "You have to even match the color requirements of the mana cost.")
        ruling("2004-10-04", "You choose whether to pay or not on resolution. If not, then you sacrifice the creature. You can choose to not pay if you no longer control the creature on resolution.")
    }
}
