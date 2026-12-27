package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SokkaAndSuki = card("Sokka and Suki") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Warrior Ally"
    power = 3
    toughness = 3
    oracleText = "Whenever Sokka and Suki or another Ally you control enters, attach up to one target Equipment you " +
        "control to that creature.\n" +
        "Whenever an Equipment you control enters, create a 1/1 white Ally creature token."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact.withSubtype("Equipment").youControl()), optional = true)
        effect = Effects.AttachTargetEquipmentToCreature(t, EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.withSubtype("Equipment").youControl()).enters()
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Ally"), count = 1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Brian Yuen"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3b0800f-23c3-4aad-8b62-3ea3d4d5b591.jpg?1783904838"
    }
}
