package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject


/**
 * Entangler
 * {2}{W}{W}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature can block any number of creatures.
 */
val Entangler = card("Entangler") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature can block any number of creatures."
    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility {
        ability = CanBlockAnyNumber(GroupFilter.attachedCreature())
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "D. Alexander Gregory"
        flavorText = "\"Tell me again,\" said Latulla, raising her fist, \"how just one woman held back an entire Keldon platoon.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecc20785-4512-4ef6-8f62-928482cb585f.jpg"
    }
}
