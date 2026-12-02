package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Impaler Shrike
 * {2}{U}{U}
 * Creature — Phyrexian Bird
 * 3/1
 * Flying
 * Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, draw
 * three cards.
 *
 * "If you do" gates on the sacrifice actually happening ([SuccessCriterion.PermanentsSacrificed]):
 * if the Shrike has left the battlefield before the trigger resolves, it can't be sacrificed and
 * no cards are drawn.
 */
val ImpalerShrike = card("Impaler Shrike") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Bird"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, draw three cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.SacrificeTarget(EffectTarget.Self),
                then = Effects.DrawCards(3),
                successCriterion = SuccessCriterion.PermanentsSacrificed,
            )
        )
        description = "Whenever this creature deals combat damage to a player, you may sacrifice it. " +
            "If you do, draw three cards."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Nils Hamm"
        flavorText = "\"Interrogation is an unnecessary step for acquiring information.\"\n—Politus, Gitaxian morphologist"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91e1f8b5-4792-457d-b3de-1d4874ddf72e.jpg?1783941320"
    }
}
