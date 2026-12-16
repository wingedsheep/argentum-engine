package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.LifeLossFloor
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Angel's Grace — Time Spiral #3
 * {W}
 * Instant
 * Split second
 * You can't lose the game this turn and your opponents can't win the game this turn. Until end of
 * turn, damage that would reduce your life total to less than 1 reduces it to 1 instead.
 *
 * The lock is an effect of the resolved spell (CR 611.2), so the caster holds it for the turn — the
 * loss and win checks read player-held grants beside permanents and emblems. The damage floor is Ali
 * from Cairo's [LifeLossFloor] granted for the turn (Angel of Grace's shape); like the printed card
 * it leaves "lose life" effects alone.
 */
val AngelsGrace = card("Angel's Grace") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "You can't lose the game this turn and your opponents can't win the game this turn. Until end " +
        "of turn, damage that would reduce your life total to less than 1 reduces it to 1 instead."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        effect = Effects.GrantStaticAbility(GrantCantLoseGame(), EffectTarget.Controller, Duration.EndOfTurn) then
            Effects.GrantStaticAbility(GrantCantWinGame(), EffectTarget.Controller, Duration.EndOfTurn) then
            Effects.GrantReplacementEffect(
                replacement = LifeLossFloor(floor = 1, appliesTo = EventPattern.LifeLossEvent(player = Player.You)),
                target = EffectTarget.Self,
                duration = Duration.EndOfTurn,
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/580cb5be-fa59-4eb9-8808-7d2943fb6413.jpg?1783943258"
        ruling("2021-03-19", "If you have less than 1 life, damage dealt to you reduces your life total further below 0 (as normal).")
        ruling("2021-03-19", "Angel's Grace doesn't prevent damage. It only changes the result of damage dealt to you. For example, a 5/5 creature with lifelink that deals damage to you will still cause its controller to gain 5 life, even if that damage reduces your life total from 3 to 1.")
        ruling("2021-03-19", "Angel's Grace doesn't stop loss of life from effects that say that you lose life.")
        ruling("2021-03-19", "You can't pay more life than you have, even if you won't lose the game.")
    }
}
