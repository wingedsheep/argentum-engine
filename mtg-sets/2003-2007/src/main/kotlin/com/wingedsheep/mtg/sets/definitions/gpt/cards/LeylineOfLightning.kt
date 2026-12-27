package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayBeginGameOnBattlefield
import com.wingedsheep.sdk.model.Rarity

val LeylineOfLightning = card("Leyline of Lightning") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "If this card is in your opening hand, you may begin the game with it on the battlefield.\n" +
        "Whenever you cast a spell, you may pay {1}. If you do, this enchantment deals 1 damage to target player or planeswalker."

    mayBeginGameOnBattlefield()

    triggeredAbility {
        trigger = Triggers.you.casts()
        val recipient = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}"),
            then = Effects.DealDamage(1, recipient)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Paolo Parente"
        flavorText = "Where storm and spellcraft converge."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23d09839-b41e-4aab-8913-40d63052dbf3.jpg"
        ruling("2006-02-01", "If you cast a creature with bloodthirst while Leyline of Lightning is on the battlefield, you may use the Leyline's ability to deal damage to an opponent. If you do, that damage is dealt before the creature spell resolves, and the creature will enter with counters from its bloodthirst ability.")
        ruling("2021-03-19", "A player's \"opening hand\" is the hand of cards the player has after all players have taken mulligans. If players have any cards in hand that allow actions to be taken with them from a player's opening hand, the starting player takes all such actions first in any order, followed by each other player in turn order. Then the first turn begins.")
        ruling("2023-09-01", "While resolving Leyline of Lightning's second ability, you can't pay {1} multiple times to deal damage multiple times.")
    }
}
