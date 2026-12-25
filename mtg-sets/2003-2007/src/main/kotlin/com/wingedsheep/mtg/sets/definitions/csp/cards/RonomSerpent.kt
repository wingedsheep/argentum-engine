package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RonomSerpent = card("Ronom Serpent") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Snow Creature — Serpent"
    power = 5
    toughness = 6
    oracleText = "This creature can't attack unless defending player controls a snow land.\n" +
        "When you control no snow lands, sacrifice this creature."

    staticAbility {
        ability = CantAttackUnless(
            Exists(Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Land.snow())
        )
    }

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Land.snow(), negate = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When you control no snow lands, sacrifice this creature"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Ron Spencer"
        flavorText = "With the spread of Rimewind's sorcerous winter, snow dwellers reclaimed their places atop the food chain."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bf81a39-0a6e-4253-81eb-a24f48253343.jpg?1783943356"
    }
}
