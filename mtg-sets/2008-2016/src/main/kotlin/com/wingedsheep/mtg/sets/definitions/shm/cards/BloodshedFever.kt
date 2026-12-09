package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Bloodshed Fever
 * {R}
 * Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature attacks each combat if able.
 *
 * - The same attack requirement as Guise of Fire, without the stat change: a [MustAttack] static
 *   scoped to the enchanted creature. Its controller still chooses which player or planeswalker
 *   it attacks, and a tapped or summoning-sick creature simply can't.
 */
val BloodshedFever = card("Bloodshed Fever") {
    manaCost = "{R}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature attacks each combat if able."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = MustAttack(GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Dan Murayama Scott"
        flavorText = "Cinder mages enjoy seeing their victims in the throes of bloodlust—and seeing the regret that inevitably follows."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73b92320-6f83-4731-93c8-7eb9fd90ee83.jpg"
    }
}
