package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Bound in Silence
 * {2}{W}
 * Kindred Enchantment — Rebel Aura
 *
 * Enchant creature
 * Enchanted creature can't attack or block.
 */
val BoundInSilence = card("Bound in Silence") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Kindred Enchantment — Rebel Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "William Simpson"
        flavorText = "A fight put off forever is already won."
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e8a6e04-ce3b-4025-92ba-8980022b8038.jpg"
    }
}
