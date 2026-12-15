package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Roiling Horror
 * {3}{B}{B}
 * Creature — Horror
 * * / *
 * Roiling Horror's power and toughness are each equal to your life total minus the life total of
 * an opponent with the most life.
 * Suspend X—{X}{B}{B}{B}. X can't be 0.
 * Whenever a time counter is removed from this card while it's exiled, target player loses 1 life
 * and you gain 1 life.
 *
 * The P/T is a characteristic-defining ability read continuously: `LifeTotal(You) -
 * GreatestAmongPlayers(EachOpponent, LifeTotal)`, never locked to one opponent (ruling 2007-02-01).
 * `Subtract` isn't floored at zero, so the Horror can have negative power and toughness.
 */
val RoilingHorror = card("Roiling Horror") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    oracleText = "Roiling Horror's power and toughness are each equal to your life total minus the life total of an opponent with the most life.\n" +
        "Suspend X—{X}{B}{B}{B}. X can't be 0.\n" +
        "Whenever a time counter is removed from this card while it's exiled, target player loses 1 life and you gain 1 life."

    dynamicStats(
        DynamicAmounts.lifeTotal(Player.You) -
            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.lifeTotal(Player.You), Player.EachOpponent)
    )
    keywordAbility(KeywordAbility.suspendX("{X}{B}{B}{B}"))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, perCounter = true)
        triggerZone = Zone.EXILE
        val player = target(Targets.Player)
        effect = Effects.LoseLife(1, player) then Effects.GainLife(1, EffectTarget.Controller)
        description = "Whenever a time counter is removed from this card while it's exiled, target player loses 1 life and you gain 1 life."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f83006a5-c42b-4083-a246-f46b25412150.jpg?1783943153"
        ruling("2007-02-01", "You never choose an opponent, and the opponent that Roiling Horror looks at is never \"locked in.\" Roiling Horror continuously looks at the life totals of all opponents and uses whichever value is the largest.")
        ruling("2007-02-01", "If your life total is less than or equal to the life total of the opponent with the most life, Roiling Horror's toughness is 0 or less. It will be put into its owner's graveyard as a state-based action.")
        ruling("2024-02-02", "If this is suspended, then when the last time counter is removed from it, both its triggered ability and the \"you may cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
    }
}
