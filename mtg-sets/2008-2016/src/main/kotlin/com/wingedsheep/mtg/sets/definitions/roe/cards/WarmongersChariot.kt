package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Warmonger's Chariot
 * {2}
 * Artifact — Equipment
 *
 * Equipped creature gets +2/+2.
 * As long as equipped creature has defender, it can attack as though it didn't have defender.
 * Equip {3}
 *
 * Modeling notes:
 *  - The defender clause is a battlefield-scoped `CanAttackDespiteDefender` whose filter is "the
 *    creature with defender this Equipment is attached to" — the same shape as Animate Wall. The
 *    `withKeyword(DEFENDER)` keeps "as long as equipped creature has defender" literal; it is read
 *    against the projected state at attack declaration, so a defender granted or removed by a
 *    continuous effect is honoured.
 */
val WarmongersChariot = card("Warmonger's Chariot") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2.\n" +
        "As long as equipped creature has defender, it can attack as though it didn't have defender.\n" +
        "Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = CanAttackDespiteDefender(
            filter = GroupFilter(
                GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER).attachedToBySource()
            )
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "226"
        artist = "Warren Mahy"
        flavorText = "The best defense is a good offense."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44da7915-98bd-4f4e-9bcc-801eb10c8a18.jpg?1783941954"
    }
}
