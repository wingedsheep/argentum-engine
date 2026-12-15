package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Dust Corona
 * {R}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +2/+0 and can't be blocked by creatures with flying.
 *
 * The Aura twin of Skyblinder Staff: a [ModifyStats] static plus a [CantBeBlockedBy] static whose
 * blocker filter is creatures with flying, both scoped to the enchanted creature. Reach is not
 * flying, so reach creatures can still block it.
 */
val DustCorona = card("Dust Corona") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+0 and can't be blocked by creatures with flying."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 0, Filters.EnchantedCreature)
    }

    staticAbility {
        ability = CantBeBlockedBy(
            blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING),
            filter = Filters.EnchantedCreature
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Luca Zontini"
        flavorText = "\"They infiltrated deep into the enemy camp under cover of darkness . . . and dirt.\"\n" +
            "—Corus, viashino warrior"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb554768-d908-474d-832d-d4e36d293712.jpg?1783943148"
        ruling(
            "2007-05-01",
            "Creatures with the Reach ability (such as Giant Spider) can block this because they don’t actually have Flying."
        )
    }
}
