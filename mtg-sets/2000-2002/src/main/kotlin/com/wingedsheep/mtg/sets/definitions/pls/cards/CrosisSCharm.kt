package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Crosis's Charm
 * {U}{B}{R}
 * Instant
 *
 * Choose one —
 * • Return target permanent to its owner's hand.
 * • Destroy target nonblack creature. It can't be regenerated.
 * • Destroy target artifact.
 *
 * The no-regeneration rider covers only this destruction: a creature that survives it (indestructible)
 * can still regenerate later in the turn.
 */
val CrosisSCharm = card("Crosis's Charm") {
    manaCost = "{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Return target permanent to its owner's hand.\n" +
        "• Destroy target nonblack creature. It can't be regenerated.\n" +
        "• Destroy target artifact."

    spell {
        modal(chooseCount = 1) {
            mode("Return target permanent to its owner's hand") {
                val t = target(TargetFilter.Permanent)
                effect = Effects.ReturnToHand(t)
            }
            mode("Destroy target nonblack creature. It can't be regenerated") {
                target(TargetFilter.Creature.notColor(Color.BLACK))
                effect = Effects.Pipeline {
                    destroy(gather(CardSource.ChosenTargets), noRegenerate = true)
                }
            }
            mode("Destroy target artifact") {
                val t = target(TargetFilter.Artifact)
                effect = Effects.Destroy(t)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b59a9e75-9988-4040-a718-b1655fc20d11.jpg"
    }
}
