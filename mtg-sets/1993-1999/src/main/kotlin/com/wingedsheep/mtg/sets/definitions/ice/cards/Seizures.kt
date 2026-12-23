package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Seizures = card("Seizures") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature becomes tapped, this Aura deals 3 damage to that creature's " +
        "controller unless that player pays {3}."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        val player = EffectTarget.ControllerOfTriggeringEntity
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{3}"),
            player = player,
            consequenceDescription = "take 3 damage",
            suffer = Effects.DealDamage(3, player)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "159"
        artist = "Julie Baroh"
        flavorText = "\"Sheathe your sword, warrior, lest ye fall on it when stricken.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da369c86-7e17-43d8-b626-b6842e3d2d50.jpg?1783947495"
    }
}
