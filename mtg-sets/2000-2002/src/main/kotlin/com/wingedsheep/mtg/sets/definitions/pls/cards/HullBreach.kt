package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HullBreach = card("Hull Breach") {
    manaCost = "{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Destroy target artifact.\n" +
        "• Destroy target enchantment.\n" +
        "• Destroy target artifact and target enchantment."

    spell {
        effect = ModalEffect.chooseOne(
            mode("Destroy target artifact") {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.Destroy(artifact)
            },
            mode("Destroy target enchantment") {
                val enchantment = target(TargetFilter.Enchantment)
                effect = Effects.Destroy(enchantment)
            },
            mode("Destroy target artifact and target enchantment") {
                target(TargetFilter.Artifact)
                target(TargetFilter.Enchantment)
                effect = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) }
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Brian Snõddy"
        flavorText = "\"Crovax knows we're coming now,\" said a grinning Sisay. \"I just sent the *Predator* crashing into his stronghold.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6907fa19-29ed-4319-8835-68f424c92831.jpg?1783945605"
    }
}
