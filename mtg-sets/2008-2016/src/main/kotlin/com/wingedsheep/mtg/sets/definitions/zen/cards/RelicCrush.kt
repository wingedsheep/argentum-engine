package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Relic Crush
 * {4}{G}
 * Instant
 * Destroy target artifact or enchantment and up to one other target artifact or enchantment.
 *
 * Two target slots: the required one, then an optional [TargetOther] slot so the same permanent
 * can't fill both. Each destroy reads its own slot, so an illegal or skipped second target leaves
 * the first unaffected.
 */
val RelicCrush = card("Relic Crush") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Destroy target artifact or enchantment and up to one other target artifact or enchantment."

    spell {
        val artifactOrEnchantment = TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment)
        val first = target(artifactOrEnchantment)
        val second = target(TargetOther(TargetObject(filter = artifactOrEnchantment, optional = true)))
        effect = Effects.Destroy(first) then Effects.Destroy(second)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "179"
        artist = "Steven Belledin"
        flavorText = "There are many ruins, but there used to be many more."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01c924b2-3b10-4bb0-b51d-122bfdd298aa.jpg?1783942133"
    }
}
