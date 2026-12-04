package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ezuri's Archers — Scars of Mirrodin #120
 * {G} · Creature — Elf Archer · 1 / 2
 *
 * Reach
 * Whenever this creature blocks a creature with flying, this creature gets +3/+0 until end of turn.
 */
val EzurisArchers = card("Ezuri's Archers") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Archer"
    power = 1
    toughness = 2
    oracleText = "Reach (This creature can block creatures with flying.)\nWhenever this creature blocks a creature with flying, this creature gets +3/+0 until end of turn."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.blocks(attackerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.ModifyStats(3, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Shelly Wan"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32cc93af-d9a0-4ed8-8c22-686d005ea77e.jpg?1783941719"
    }
}
