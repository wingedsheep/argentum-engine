package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phantasmagorian
 * {5}{B}{B}
 * Creature — Horror
 * 6/6
 * When you cast this spell, any player may discard three cards. If a player does, counter
 * Phantasmagorian.
 * Discard three cards: Return this card from your graveyard to your hand.
 *
 * The cast trigger is Brain Gorgers' shape: `ForEachPlayer(ActivePlayerFirst)` asks the active
 * player first, then each other player in turn order, and keeps asking after someone has paid
 * (2007-02-01 ruling) — never `AnyPlayerMayPay`, which stops at the first payer. Each iteration
 * rebinds the controller, so the discard comes from the player being asked.
 *
 * The per-player choice is a `May` over "discard three, then counter" rather than `MayPay`: the
 * `MayPay` affordability check doesn't read a discard pipeline, so it would offer the option to a
 * player with two cards. The [FeasibilityCheck.HasCardsInZone] (three cards in hand) skips the
 * prompt for such a player (2013-07-01 ruling), and with three or more cards the discard always
 * discards exactly three, so the counter only follows a full discard.
 */
val Phantasmagorian = card("Phantasmagorian") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 6
    toughness = 6
    oracleText = "When you cast this spell, any player may discard three cards. If a player does, " +
        "counter Phantasmagorian.\n" +
        "Discard three cards: Return this card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.May(
                effect = Effects.Discard(3) then Effects.CounterTriggeringSpell(),
                feasibility = FeasibilityCheck.HasCardsInZone(Zone.HAND, count = 3),
                descriptionOverride = "You may discard three cards. If you do, counter Phantasmagorian.",
            ),
        )
        description = "When you cast this spell, any player may discard three cards. " +
            "If a player does, counter Phantasmagorian."
    }

    activatedAbility {
        cost = Costs.Discard(count = 3)
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Steve Ellis"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19bcd780-70a6-4c25-8611-8b750a50aa3d.jpg?1783943153"

        ruling("2013-07-01", "A player can't choose to discard unless they actually have three cards in their hand.")
        ruling("2007-02-01", "When this spell is cast, its \"when you cast\" ability triggers and goes on the stack on top of it.")
        ruling("2007-02-01", "As the triggered ability resolves, the active player gets the option to perform the action. If that player declines, the next player in turn order gets the option. As soon as any player performs the action, the spell is countered, but the remaining players still get the option. If all players decline, the spell remains on the stack.")
    }
}
