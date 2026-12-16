package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Quiet Disrepair
 * {1}{G}
 * Enchantment — Aura
 * Enchant artifact or enchantment
 * At the beginning of your upkeep, choose one —
 * • Destroy enchanted permanent.
 * • You gain 2 life.
 *
 * Etherwrought Page's modal upkeep trigger on an Aura. "Enchanted permanent" is not a target, so
 * the destroy mode reads [EffectTarget.EnchantedPermanent] at resolution: if the Aura has moved, the
 * new host is destroyed; if the Aura has left, the host it last enchanted is (both per the rulings).
 */
val QuietDisrepair = card("Quiet Disrepair") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact or enchantment\n" +
        "At the beginning of your upkeep, choose one —\n" +
        "• Destroy enchanted permanent.\n" +
        "• You gain 2 life."
    auraTarget = TargetObject(filter = TargetFilter.ArtifactOrEnchantment)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = ModalEffect.chooseOne(
            Mode.noTarget(Effects.Destroy(EffectTarget.EnchantedPermanent), "Destroy enchanted permanent"),
            Mode.noTarget(Effects.GainLife(2), "You gain 2 life"),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "134"
        artist = "Glen Angus"
        flavorText = "\"Artifice has always stood upon nature's shoulders. Let us watch nature take a turn.\"\n—Freyalise"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/541ce95e-5102-44fb-b74d-7469331ca9cc.jpg?1783943097"
        ruling("2007-05-01", "If you choose the \"destroy\" mode and Quiet Disrepair is moved to a different permanent while the ability is on the stack, the newly enchanted permanent will be destroyed when the ability resolves.")
        ruling("2007-05-01", "If you choose the \"destroy\" mode and Quiet Disrepair leaves the battlefield while the ability is on the stack, the last permanent it enchanted will be destroyed.")
    }
}
