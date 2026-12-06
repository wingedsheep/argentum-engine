package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stone Idol Trap (Worldwake #93)
 * {5}{R}
 * Instant — Trap
 *
 * This spell costs {1} less to cast for each attacking creature.
 * Create a 6/12 colorless Construct artifact creature token with trample. Exile it at the
 * beginning of your next end step.
 *
 * Unlike the other Traps this is a mandatory cost reduction, not an alternative cost, and it counts
 * every attacking creature whoever controls it (`PermanentsOnBattlefieldMatching`, not the
 * "you control" Embercleave source).
 *
 * "Your next end step" is a step-based delayed trigger gated to the caster's turn
 * (`fireOnPlayer = You`) with the default current-turn-or-later timing: cast in an opponent's
 * combat, the Construct blocks, survives that turn, can attack on your turn and is exiled at that
 * turn's end step; cast in your own combat, it is exiled at this turn's end step (rulings).
 */
val StoneIdolTrap = card("Stone Idol Trap") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Trap"
    oracleText = "This spell costs {1} less to cast for each attacking creature.\n" +
        "Create a 6/12 colorless Construct artifact creature token with trample. " +
        "Exile it at the beginning of your next end step."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.PermanentsOnBattlefieldMatching(GameObjectFilter.Creature.attacking())
            )
        )
    }

    spell {
        effect = Effects.CreateToken(
            power = 6,
            toughness = 12,
            creatureTypes = setOf("Construct"),
            keywords = setOf(Keyword.TRAMPLE),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/0/4/04d6b47f-5c2a-4771-90ee-4aa8c1eda0be.jpg?1783942069"
        ) then Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Move(EffectTarget.PipelineTarget(CREATED_TOKENS, 0), Zone.EXILE),
            fireOnPlayer = EffectTarget.PlayerRef(Player.You)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Jung Park"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44dee4b3-f3c1-4ef5-8dfa-fa10c860be1e.jpg?1783942047"
        ruling("2010-03-01", "This Trap doesn't work the same way as other Traps. Rather than having an optional alternative cost, Stone Idol Trap has a mandatory cost-reduction ability.")
        ruling("2010-03-01", "An \"attacking creature\" is one that has been declared as an attacker this combat, or one that was put onto the battlefield attacking this combat. Unless that creature leaves combat, it continues to be an attacking creature through the end of combat step, even if the player it was attacking has left the game, or the planeswalker it was attacking has left combat.")
        ruling("2010-03-01", "If you cast Stone Idol Trap during your opponent's declare attackers step, the Construct token you put onto the battlefield will be able to block that turn.")
        ruling("2010-03-01", "The Construct token isn't exiled until the beginning of your end step. If you cast Stone Idol Trap during another player's turn, the token remains on the battlefield after that player's turn ends. During your next turn, it will no longer have \"summoning sickness\" and you'll be able to attack with it. Then, at the beginning of that turn's end step, it'll be exiled.")
        ruling("2010-03-01", "The cost-reduction ability doesn't care who controls the attacking creatures. If you like, you may cast Stone Idol Trap during your own combat phase, in which case it will count your attacking creatures. If you do, however, the token you put onto the battlefield will be unable to attack that combat and will be exiled later that turn.")
    }
}
