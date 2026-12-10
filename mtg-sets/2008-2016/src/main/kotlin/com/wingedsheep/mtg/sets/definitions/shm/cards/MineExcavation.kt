package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mine Excavation
 * {1}{W}
 * Sorcery
 *
 * Return target artifact or enchantment card from a graveyard to its owner's hand.
 * Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it and you may choose a new target for the copy.)
 *
 * - "a graveyard" means any player's graveyard, so the target filter has no `ownedByYou()`;
 *   [Effects.Move] to [Zone.HAND] puts the card in its owner's hand (same shape as Pulse of Murasa).
 * - Conspire is declared as [KeywordAbility.Conspire] only; `CardBuilder` derives `Keyword.CONSPIRE`.
 */
val MineExcavation = card("Mine Excavation") {
    manaCost = "{1}{W}"
    typeLine = "Sorcery"
    oracleText = "Return target artifact or enchantment card from a graveyard to its owner's hand.\n" +
        "Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it and you may choose a new target for the copy.)"

    keywordAbility(KeywordAbility.Conspire)

    spell {
        val t = target(TargetFilter(GameObjectFilter.ArtifactOrEnchantment, zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.HAND)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eee9dce2-3d2c-4ac4-a61e-3e352b6d4557.jpg?1783942767"
    }
}
