package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ArmedResponse = card("Armed Response") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Armed Response deals damage to target attacking creature equal to the number of Equipment you " +
        "control."

    spell {
        val attacker = target(TargetFilter.AttackingCreature)
        effect = Effects.DealDamage(
            DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT)),
            attacker
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Doug Chaffee"
        flavorText = "Raksha watched as the goblins continued to pour onto the Razor Fields. \"They just don't know when to stop, do they?\""
        imageUri = "https://cards.scryfall.io/normal/front/7/0/7029fac9-ef8a-499f-aa42-c145b6b528ae.jpg?1783944411"
    }
}
