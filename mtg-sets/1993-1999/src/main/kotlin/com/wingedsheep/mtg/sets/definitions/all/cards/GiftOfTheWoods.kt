package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GiftOfTheWoods = card("Gift of the Woods") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature blocks or becomes blocked, it gets +0/+3 until end of turn and you " +
        "gain 1 life."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    // Each unfiltered event captures the host, even if the Aura moves before resolution.
    // The combined combat-pair trigger would instead bind its partner.
    for (event in listOf(Triggers.attached.blocks(), Triggers.attached.becomesBlocked())) {
        triggeredAbility {
            trigger = event
            effect = Effects.ModifyStats(0, 3, EffectTarget.TriggeringEntity) then Effects.GainLife(1)
            description = "Whenever enchanted creature blocks or becomes blocked, it gets +0/+3 until " +
                "end of turn and you gain 1 life."
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92a"
        artist = "Susan Van Camp"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da48976b-667d-4a1e-92de-9c3cb25dfd21.jpg?1783947172"
    }
}
