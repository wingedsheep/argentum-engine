package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlameKinWarScout = card("Flame-Kin War Scout") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Scout"
    power = 2
    toughness = 4
    oracleText = "When another creature enters, sacrifice this creature. If you do, this creature deals 4 damage " +
        "to that creature."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        effect = Effects.IfYouDo(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            then = Effects.DealDamage(4, EffectTarget.TriggeringEntity),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
        )
        description = "When another creature enters, sacrifice this creature. If you do, this creature deals 4 " +
            "damage to that creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Fred Hooper"
        flavorText = "\"The forward flame-kin are popping. We have incoming!\"\n—Svar, Boros signaler"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8092518-99ba-43b8-b5e9-8b46f1679696.jpg?1783943423"
        ruling(
            "2006-05-01",
            "If multiple creatures enter at the same time, Flame-Kin War Scout's ability will trigger multiple " +
                "times. When the first of these triggers resolves, if Flame Kin War Scout can be sacrificed by the " +
                "ability's controller, it will be sacrificed and deal 4 damage. When the other triggers resolve, it " +
                "won't be on the battlefield, so it can't be sacrificed and the other creatures won't be dealt any " +
                "damage."
        )
    }
}
