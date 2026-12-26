package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Arcane Teachings — Judgment #78
 * {2}{R} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +2/+2 and has "{T}: This creature deals 1 damage to any target."
 *
 * The granted ability's source is the enchanted creature, so it deals the damage and summoning
 * sickness applies to it.
 */
val ArcaneTeachings = card("Arcane Teachings") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature (Target a creature as you cast this. This card enters attached to that creature.)\n" +
        "Enchanted creature gets +2/+2 and has \"{T}: This creature deals 1 damage to any target.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val t = target(Targets.Any)
                effect = Effects.DealDamage(1, t)
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Mark Brill"
        flavorText = "Dwarves may teach at the speed of stone, but their results are solid."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02c56677-c8e2-4500-9ee0-0b102496f454.jpg?1783945120"
    }
}
