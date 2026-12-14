package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Reality Acid — Planar Chaos #45
 * {2}{U} · Enchantment — Aura
 *
 * Enchant permanent
 * Vanishing 3
 * When this Aura leaves the battlefield, enchanted permanent's controller sacrifices it.
 *
 * The Aura is gone when its trigger resolves, so [EffectTarget.EnchantedPermanent] names the
 * permanent it was last attached to. If that permanent left first, nothing is sacrificed, even if
 * the card has come back since: it is a new object.
 */
val RealityAcid = card("Reality Acid") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant permanent\n" +
        "Vanishing 3 (This Aura enters with three time counters on it. At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "When this Aura leaves the battlefield, enchanted permanent's controller sacrifices it."

    auraTarget = TargetObject(filter = TargetFilter.Permanent)

    keywordAbility(KeywordAbility.vanishing(3))

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.SacrificeTarget(EffectTarget.EnchantedPermanent, sacrificedByItsController = true)
        description = "When this Aura leaves the battlefield, enchanted permanent's controller sacrifices it."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "James Wong"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c6ad9c3-b5dd-46a9-8494-8b395e21aedf.jpg?1783943161"
    }
}
