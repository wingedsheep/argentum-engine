package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Carrion Wurm — Torment #55
 * {3}{B}{B} · Creature — Zombie Wurm · 6/5
 *
 * Whenever this creature attacks or blocks, any player may exile three cards from their graveyard.
 * If a player does, this creature assigns no combat damage this turn.
 *
 * Each player is asked in turn order from the active player, and the rest are still asked after one
 * has exiled. A player with fewer than three cards there isn't asked (CR 608.2d). Assigning no
 * combat damage is stated of this creature, not an ability it gains (CR 113.12).
 */
private val anyPlayerMayExileToStopWurm = Effects.ForEachPlayer(
    Player.ActivePlayerFirst,
    Effects.May(
        Effects.IfYouDo(
            action = Effects.Pipeline {
                val graveyard = gather(Zone.GRAVEYARD)
                // Named: the "if a player does" check below reads it from outside the pipeline.
                val toExile = chooseExactly(3, from = graveyard, selectedLabel = "Exile", name = "toExile")
                exile(toExile)
            },
            // A sequence of one, so that with this creature already gone the step is skipped and the
            // remaining players are still asked.
            then = Effects.Pipeline {
                run(Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self))
            },
            successCriterion = SuccessCriterion.CollectionNonEmpty("toExile", min = 3)
        ),
        prompt = "Exile three cards from your graveyard? If you do, Carrion Wurm assigns no combat damage this turn."
    )
)

val CarrionWurm = card("Carrion Wurm") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Wurm"
    power = 6
    toughness = 5
    oracleText = "Whenever this creature attacks or blocks, any player may exile three cards from their graveyard. " +
        "If a player does, this creature assigns no combat damage this turn."

    // "Attacks or blocks" is two triggers sharing one effect.
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = anyPlayerMayExileToStopWurm
        description = "Whenever this creature attacks, any player may exile three cards from their graveyard. " +
            "If a player does, this creature assigns no combat damage this turn."
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = anyPlayerMayExileToStopWurm
        description = "Whenever this creature blocks, any player may exile three cards from their graveyard. " +
            "If a player does, this creature assigns no combat damage this turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37c2b228-94c0-4e84-ad6d-80b170bb6c0c.jpg?1783945158"
    }
}
