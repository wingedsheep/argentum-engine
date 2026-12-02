package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Furnace Scamp
 * {R}
 * Creature — Phyrexian Beast
 * 1/1
 *
 * Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, this
 * creature deals 3 damage to that player.
 */
val FurnaceScamp = card("Furnace Scamp") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Beast"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, you may sacrifice it. " +
        "If you do, this creature deals 3 damage to that player."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.SacrificeTarget(EffectTarget.Self),
                then = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.TriggeringPlayer)),
                successCriterion = SuccessCriterion.PermanentsSacrificed,
            )
        )
        description = "Whenever this creature deals combat damage to a player, you may sacrifice it. " +
            "If you do, this creature deals 3 damage to that player."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Karl Kopinski"
        flavorText = "Born of the core, and dying to stoke it."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97538294-058c-47d4-b7a8-4db3753a6628.jpg?1783941308"
    }
}
