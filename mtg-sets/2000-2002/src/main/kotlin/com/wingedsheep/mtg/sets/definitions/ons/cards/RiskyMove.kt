package com.wingedsheep.mtg.sets.definitions.ons.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.core.Step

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
        effect = Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    // Ability 2: When you gain control of this from another player, choose a creature
    // you control and an opponent. Flip a coin. If you lose, opponent gets the creature.
    // Neither is a target: both are chosen as the ability resolves.
    triggeredAbility {
        trigger = Triggers.self.controlChanges(ControlChangeDirection.GAINED)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ControlledPermanents(filter = GameObjectFilter.Creature))
            val wagered = chooseExactly(
                1,
                from = creatures,
                prompt = "Choose a creature an opponent gains control of if you lose the flip",
                useTargetingUI = true
            )
            run(Effects.ChooseOpponent())
            run(
                Effects.FlipCoin(
                    lostEffect = Effects.GiveControl(
                        permanent = wagered.asTarget,
                        newController = EffectTarget.PlayerRef(Player.ChosenOpponent)
                    )
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "223"
        artist = "Pete Venters"
        flavorText = "\"Let's raise the stakes.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b09315c-d6ff-4fdb-8774-c6402b45e959.jpg?1562897507"
    }
}
