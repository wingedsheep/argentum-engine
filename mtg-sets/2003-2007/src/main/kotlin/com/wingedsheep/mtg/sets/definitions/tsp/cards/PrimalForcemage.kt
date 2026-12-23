package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Primal Forcemage
 * {2}{G}
 * Creature — Elf Shaman
 * 2/2
 * Whenever another creature you control enters, that creature gets +3/+3 until end of turn.
 */
val PrimalForcemage = card("Primal Forcemage") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 2
    toughness = 2
    oracleText = "Whenever another creature you control enters, that creature gets +3/+3 until end of turn."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.ModifyStats(3, 3, EffectTarget.TriggeringEntity)
        description = "Whenever another creature you control enters, that creature gets +3/+3 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "212"
        artist = "Jeff Miracola"
        flavorText = "Their calls unheeded by the withered forests, nature shamans channeled the life force of " +
            "their brethren."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98fa7f5c-8a10-4037-9a94-42e0559b4b72.jpg?1783943208"
    }
}
