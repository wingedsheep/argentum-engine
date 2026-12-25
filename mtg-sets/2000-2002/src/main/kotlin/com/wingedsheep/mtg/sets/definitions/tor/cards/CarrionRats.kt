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
 * Carrion Rats — Torment #54
 * {B} · Creature — Rat · 2/1
 *
 * Whenever this creature attacks or blocks, any player may exile a card from their graveyard. If a
 * player does, this creature assigns no combat damage this turn.
 *
 * Each player is asked in turn order from the active player, and the rest are still asked after one
 * has exiled. A player with an empty graveyard isn't asked (CR 608.2d). Assigning no
 * combat damage is stated of this creature, not an ability it gains (CR 113.12).
 */
private val anyPlayerMayExileToStopRats = Effects.ForEachPlayer(
    Player.ActivePlayerFirst,
    Effects.May(
        Effects.IfYouDo(
            action = Effects.Pipeline {
                val graveyard = gather(Zone.GRAVEYARD)
                // Named: the "if a player does" check below reads it from outside the pipeline.
                val toExile = chooseExactly(1, from = graveyard, selectedLabel = "Exile", name = "toExile")
                exile(toExile)
            },
            // A sequence of one, so that with this creature already gone the step is skipped and the
            // remaining players are still asked.
            then = Effects.Pipeline {
                run(Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self))
            },
            successCriterion = SuccessCriterion.CollectionNonEmpty("toExile", min = 1)
        ),
        prompt = "Exile a card from your graveyard? If you do, Carrion Rats assigns no combat damage this turn."
    )
)

val CarrionRats = card("Carrion Rats") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature attacks or blocks, any player may exile a card from their graveyard. " +
        "If a player does, this creature assigns no combat damage this turn."

    // "Attacks or blocks" is two triggers sharing one effect.
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = anyPlayerMayExileToStopRats
        description = "Whenever this creature attacks, any player may exile a card from their graveyard. " +
            "If a player does, this creature assigns no combat damage this turn."
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = anyPlayerMayExileToStopRats
        description = "Whenever this creature blocks, any player may exile a card from their graveyard. " +
            "If a player does, this creature assigns no combat damage this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2efa2579-c048-4506-babc-ec1c29bb99a8.jpg?1783945158"
    }
}
