package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NecronDeathmark = card("Necron Deathmark") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron"
    power = 5
    toughness = 3
    oracleText = "Flash\n" +
        "Synaptic Disintegrator — When this creature enters, destroy up to one target creature and target " +
        "player mills three cards."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature, optional = true)
        val player = target(Targets.Player)
        effect = Effects.Destroy(t) then Patterns.Library.mill(3, player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4129cb0d-eefe-4971-9db8-1196201ef353.jpg?1783920921"
    }
}
