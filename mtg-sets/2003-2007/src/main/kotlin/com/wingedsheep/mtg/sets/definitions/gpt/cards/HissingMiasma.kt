package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HissingMiasma = card("Hissing Miasma") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature attacks you, its controller loses 1 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)).attacks()
        effect = Effects.LoseLife(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Ben Thompson"
        flavorText = "All that remains when the fog finishes are neat piles of polished bones, like acid-etched glass. Orzhov servants collect them to make altar chimes."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f394fd39-842f-4c98-b857-bdad3fd09758.jpg"
    }
}
