package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Leaden Fists
 * {2}{U}
 * Enchantment — Aura
 *
 * Flash
 * Enchant creature
 * Enchanted creature gets +3/+3 and doesn't untap during its controller's untap step.
 *
 * Tiger Claws' flash-Aura shape with Dehydration's lock: [ModifyStats] for the pump and a
 * [GrantKeyword] of [AbilityFlag.DOESNT_UNTAP], both scoped to the enchanted creature.
 */
val LeadenFists = card("Leaden Fists") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Enchant creature\n" +
        "Enchanted creature gets +3/+3 and doesn't untap during its controller's untap step."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be497544-bbf0-472d-adf6-ff1fd1951370.jpg?1783943121"
    }
}
