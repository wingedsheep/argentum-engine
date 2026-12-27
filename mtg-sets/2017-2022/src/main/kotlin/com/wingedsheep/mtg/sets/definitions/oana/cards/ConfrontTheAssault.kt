package com.wingedsheep.mtg.sets.definitions.oana.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ConfrontTheAssault = card("Confront the Assault") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only if a creature is attacking you.\n" +
        "Create three 1/1 white Spirit creature tokens with flying."

    spell {
        castOnlyIf(Conditions.AnyPlayerControls(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)))
        effect = Effects.CreateToken(
            count = 3,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.FLYING)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "J.P. Targete"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fac0659e-1473-4307-83c7-ffc2a815ce28.jpg?1783934412"
    }
}
