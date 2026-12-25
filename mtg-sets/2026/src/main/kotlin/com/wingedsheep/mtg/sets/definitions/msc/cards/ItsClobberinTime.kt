package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ItsClobberinTime = card("It's Clobberin' Time!") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Target creature you control deals damage equal to its power to target creature an opponent " +
        "controls.\n" +
        "• Destroy target artifact or enchantment.\n" +
        "Rebound"

    keywords(Keyword.REBOUND)

    spell {
        modal(chooseCount = 1) {
            mode("Target creature you control deals damage equal to its power to target creature an opponent controls") {
                val source = target(TargetFilter.CreatureYouControl)
                val victim = target(TargetFilter.CreatureOpponentControls)
                effect = Effects.DealDamage(DynamicAmounts.powerOf(source), victim, damageSource = source)
            }
            mode("Destroy target artifact or enchantment") {
                val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment))
                effect = Effects.Destroy(permanent)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Thomas Chamberlain-Keen"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/7665948b-23d0-4b06-a32a-bfab8009b04f.jpg?1783903278"
    }
}
