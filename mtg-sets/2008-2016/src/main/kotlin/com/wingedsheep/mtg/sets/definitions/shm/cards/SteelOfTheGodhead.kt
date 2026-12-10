package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Steel of the Godhead (SHM #150)
 * {2}{W/U}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is white, it gets +1/+1 and has lifelink.
 * As long as enchanted creature is blue, it gets +1/+1 and can't be blocked.
 *
 * Each colour clause is a pair of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state), so a white-blue creature gets both bonuses.
 */
val SteelOfTheGodhead = card("Steel of the Godhead") {
    manaCost = "{2}{W/U}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is white, it gets +1/+1 and has lifelink. " +
        "(Damage dealt by the creature also causes its controller to gain that much life.)\n" +
        "As long as enchanted creature is blue, it gets +1/+1 and can't be blocked."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isWhite = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.WHITE))
    val isBlue = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.BLUE))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isWhite
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK)
        condition = isWhite
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isBlue
    }

    staticAbility {
        ability = CantBeBlocked(GroupFilter.attachedCreature())
        condition = isBlue
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4adf8181-68c7-4f5a-b999-70f985b1f2ac.jpg?1783942735"

        ruling("2008-05-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
