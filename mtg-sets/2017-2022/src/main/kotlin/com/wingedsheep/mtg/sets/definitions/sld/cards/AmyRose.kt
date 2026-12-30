package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AmyRose = card("Amy Rose") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Hedgehog Warrior"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "Whenever Amy Rose attacks, attach up to one target Equipment to her. Then up to one other target attacking creature gets +X/+0 until end of turn, where X is Amy Rose's power."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val equipment = target(TargetFilter(GameObjectFilter.Artifact.withSubtype("Equipment")), optional = true)
        val attacker = target(TargetFilter.OtherCreature.attacking(), optional = true)
        effect = Effects.AttachTargetEquipmentToCreature(equipment, EffectTarget.Self) then
            Effects.ModifyStats(DynamicAmounts.nonNegative(DynamicAmounts.sourcePower()), DynamicAmounts.fixed(0), attacker)
        description = "Whenever Amy Rose attacks, attach up to one target Equipment to her. Then up to one other target attacking creature gets +X/+0 until end of turn, where X is Amy Rose's power."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2083"
        artist = "Evan Stanley"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6ac0c02f-6428-4ed0-bd1a-bf9f4af9c3c1.jpg?1783906091"
    }
}
