package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Disturbing Plot
 * {1}{B}
 * Sorcery
 *
 * Return target creature card from a graveyard to its owner's hand.
 * Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it and you may choose a new target for the copy.)
 *
 * - "a graveyard" means any player's graveyard, so the target filter has no `ownedByYou()`;
 *   [Effects.Move] to [Zone.HAND] puts the card in its owner's hand (same shape as Mine Excavation).
 * - Conspire is declared as [KeywordAbility.Conspire] only; `CardBuilder` derives `Keyword.CONSPIRE`.
 */
val DisturbingPlot = card("Disturbing Plot") {
    manaCost = "{1}{B}"
    typeLine = "Sorcery"
    oracleText = "Return target creature card from a graveyard to its owner's hand.\n" +
        "Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it and you may choose a new target for the copy.)"

    keywordAbility(KeywordAbility.Conspire)

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature, zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.HAND)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Larry MacDougall"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7796925-fe69-4019-82ab-7cb75760b045.jpg?1783942755"
    }
}
