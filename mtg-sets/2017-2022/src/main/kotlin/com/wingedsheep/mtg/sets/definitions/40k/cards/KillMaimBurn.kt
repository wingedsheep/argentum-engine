package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KillMaimBurn = card("Kill! Maim! Burn!") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Choose one or more —\n" +
        "• Destroy target artifact.\n" +
        "• Destroy target creature.\n" +
        "• Kill! Maim! Burn! deals 3 damage to target player."

    spell {
        modal(chooseCount = 3, minChooseCount = 1) {
            mode("Destroy target artifact.") {
                val t = target(TargetFilter.Artifact)
                effect = Effects.Destroy(t)
            }
            mode("Destroy target creature.") {
                val t = target(TargetFilter.Creature)
                effect = Effects.Destroy(t)
            }
            mode("Deal 3 damage to target player.") {
                val t = target(Targets.Player)
                effect = Effects.DealDamage(3, t)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128★"
        artist = "Anthony Devine"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3aa75527-99bc-426a-bdae-ca9cd17beeec.jpg?1783920845"
    }
}
