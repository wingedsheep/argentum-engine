package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LivingLaser = card("Living Laser") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Elemental Villain"
    power = 4
    toughness = 4
    oracleText = "Haste\n" +
        "Whenever Living Laser attacks, for each card you've discarded this turn, create a token that's a " +
        "copy of Living Laser, except the token isn't legendary. The tokens enter tapped and attacking. " +
        "Exile the tokens at the beginning of the next end step."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateTokenCopyOfTarget(
            target = EffectTarget.Self, count = DynamicAmounts.cardsDiscardedThisTurn(), tapped = true, attacking = true,
            attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            removedSupertypes = setOf(Supertype.LEGENDARY), exileAtStep = Step.END
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Nathaniel Himawan"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/595ee0b4-393f-4bda-bcb4-f0fa43cf7ed2.jpg?1783903282"
    }
}
