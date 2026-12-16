package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Ghitu Firebreathing
 * {1}{R}
 * Enchantment — Aura
 * Flash
 * Enchant creature
 * {R}: Enchanted creature gets +1/+0 until end of turn.
 * {R}: Return this Aura to its owner's hand.
 */
val GhituFirebreathing = card("Ghitu Firebreathing") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Enchant creature\n" +
        "{R}: Enchanted creature gets +1/+0 until end of turn.\n" +
        "{R}: Return this Aura to its owner's hand."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.EnchantedCreature)
        description = "{R}: Enchanted creature gets +1/+0 until end of turn."
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
        description = "{R}: Return this Aura to its owner's hand."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "158"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9098b989-072a-4e5b-8972-22c61645c5bb.jpg"
    }
}
