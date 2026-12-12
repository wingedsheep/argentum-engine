package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Utopia Vow — Planar Chaos #142
 * {1}{G} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature can't attack or block.
 * Enchanted creature has "{T}: Add one mana of any color."
 *
 * The mana ability belongs to the enchanted creature, so its controller is the one who can use it.
 */
val UtopiaVow = card("Utopia Vow") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block.\n" +
        "Enchanted creature has \"{T}: Add one mana of any color.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.AddAnyColorMana(1)
                manaAbility = true
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Heather Hudson"
        flavorText = "\"I'll guard this fruit and its seedling until the land is healed. My life now belongs to Dominaria.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d97f2ddb-3111-45a2-8334-a526bc885415.jpg?1783943138"
    }
}
