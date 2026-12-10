package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Augury Adept
 * {1}{W/U}{W/U}
 * Creature — Kithkin Wizard
 * 2/2
 * Whenever this creature deals combat damage to a player, reveal the top card of your library and
 * put that card into your hand. You gain life equal to its mana value.
 *
 * Dark Confidant's reveal-to-hand pipeline with a life gain instead of a loss.
 */
val AuguryAdept = card("Augury Adept") {
    manaCost = "{1}{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Creature — Kithkin Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals combat damage to a player, reveal the top card of your library and put that card into your hand. You gain life equal to its mana value."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(1, Player.You))
            toHand(revealed, revealed = true)
            run(Effects.GainLife(
                DynamicAmounts.manaValueOf(revealed),
                EffectTarget.Controller
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Steve Prescott"
        flavorText = "Moonstones grant limited foresight but unlimited advantages."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4ba392e1-f310-4496-9d29-99a8783cc0f3.jpg?1783942738"
    }
}
