package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Daybreak Coronet
 * {W}{W}
 * Enchantment — Aura
 *
 * Enchant creature with another Aura attached to it
 * Enchanted creature gets +3/+3 and has first strike, vigilance, and lifelink.
 *
 * "Another Aura" is an Aura other than this one: `hasAttached(Aura.notSourceItself())`. While the
 * Coronet is a spell it isn't attached to anything, so the clause only sees the other Auras; once
 * it's attached, the enchant state-based action re-checks the restriction with the Coronet as the
 * source, so it excludes itself — when every other Aura leaves the creature, the Coronet is put into
 * its owner's graveyard.
 */
val DaybreakCoronet = card("Daybreak Coronet") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature with another Aura attached to it\n" +
        "Enchanted creature gets +3/+3 and has first strike, vigilance, and lifelink. " +
        "(Damage dealt by the creature also causes its controller to gain that much life.)"

    auraTarget = TargetObject(
        filter = TargetFilter(
            GameObjectFilter.Creature.hasAttached(
                GameObjectFilter.Enchantment.withSubtype(Subtype.AURA).notSourceItself()
            )
        )
    )

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Scott Hampton"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f208f3d-ad21-477a-9e9b-de19afd536b0.jpg?1783943126"
        ruling(
            "2018-12-07",
            "If multiple Auras are entering the battlefield at the same time, you choose which player or " +
                "permanent each enchants before any of them enter the battlefield. This means that Daybreak " +
                "Coronet can't be put onto the battlefield enchanting a creature that's not enchanted before " +
                "the Auras all enter the battlefield."
        )
        ruling(
            "2007-05-01",
            "If all other Auras attached to the enchanted creature stop enchanting it, Daybreak Coronet " +
                "will be attached to an illegal permanent and will be put into its owner's graveyard."
        )
    }
}
