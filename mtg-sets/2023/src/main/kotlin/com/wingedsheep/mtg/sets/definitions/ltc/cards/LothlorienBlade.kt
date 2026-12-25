package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LothlorienBlade = card("Lothlórien Blade") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature attacks, it deals damage equal to its power to target creature " +
        "defending player controls.\n" +
        "Equip Elf {2}\n" +
        "Equip {5}"

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        val t = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.TriggeringEntity), t, damageSource = EffectTarget.TriggeringEntity)
    }

    equipAbility("{2}", quality = "Elf", targetFilter = TargetFilter.CreatureYouControl.withSubtype("Elf"))

    equipAbility("{5}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Zuzanna Wużyk"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f7f1d3b-d6bb-4ddb-81d8-12f7aaaec49e.jpg?1783916012"
    }
}
