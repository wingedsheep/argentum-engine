package com.wingedsheep.mtg.sets.definitions.ons.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Risky Move
 * {3}{R}{R}{R}
 * Enchantment
 *
 * At the beginning of each player's upkeep, that player gains control of Risky Move.
 * When you gain control of Risky Move from another player, choose a creature you control
 * and an opponent. Flip a coin. If you lose the flip, that opponent gains control of
 * that creature.
 */
val RiskyMove = card("Risky Move") {
    manaCost = "{3}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player gains control of Risky Move.\n" +
        "When you gain control of Risky Move from another player, choose a creature you control and an opponent. " +
        "Flip a coin. If you lose the flip, that opponent gains control of that creature."

    // Ability 1: At the beginning of each player's upkeep, that player gains control of this.
    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.GainControlByActivePlayer(EffectTarget.Self)
    }

    // Ability 2: When you gain control of this from another player, choose a creature
    // you control and an opponent. Flip a coin. If you lose, opponent gets the creature.
    triggeredAbility {
        trigger = Triggers.self.controlChanges(ControlChangeDirection.GAINED)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseOpponent() then Effects.FlipCoin(
            lostEffect = Effects.GiveControl(
                permanent = t,
                newController = EffectTarget.PlayerRef(Player.ChosenOpponent)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "223"
        artist = "Pete Venters"
        flavorText = "\"Let's raise the stakes.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b09315c-d6ff-4fdb-8774-c6402b45e959.jpg?1562897507"
    }
}
