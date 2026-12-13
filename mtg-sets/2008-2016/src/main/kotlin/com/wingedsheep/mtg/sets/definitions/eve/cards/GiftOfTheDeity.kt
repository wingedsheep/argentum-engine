package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Gift of the Deity (EVE #122)
 * {4}{B/G}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is black, it gets +1/+1 and has deathtouch.
 * As long as enchanted creature is green, it gets +1/+1 and all creatures able to block it do so.
 *
 * Each colour clause is a set of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state). The green lure is Lure's [MustBeBlocked] (all creatures, attached
 * creature), gated on the same condition — the block-requirement check evaluates conditional statics.
 */
val GiftOfTheDeity = card("Gift of the Deity") {
    manaCost = "{4}{B/G}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is black, it gets +1/+1 and has deathtouch. " +
        "(Any amount of damage it deals to a creature is enough to destroy that creature.)\n" +
        "As long as enchanted creature is green, it gets +1/+1 and all creatures able to block it do so."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isBlack = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.BLACK))
    val isGreen = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.GREEN))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isBlack
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH)
        condition = isBlack
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isGreen
    }

    staticAbility {
        ability = MustBeBlocked(quota = BlockerQuota.EVERY, filter = GroupFilter.attachedCreature())
        condition = isGreen
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee2dba5c-2f00-4a44-9093-3b845a8bf552.jpg?1783942667"

        ruling("2008-08-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
