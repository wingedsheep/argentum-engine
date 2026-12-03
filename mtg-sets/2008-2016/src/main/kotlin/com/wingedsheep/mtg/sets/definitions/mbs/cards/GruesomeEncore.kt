package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Gruesome Encore — Mirrodin Besieged #44 (canonical / earliest real printing, 2011)
 * {2}{B} · Sorcery
 *
 * Put target creature card from an opponent's graveyard onto the battlefield under your control.
 * It gains haste. Exile it at the beginning of the next end step. If that creature would leave the
 * battlefield, exile it instead of putting it anywhere else.
 *
 * Whip of Erebos' reanimation pipeline with Macabre Mockery's target: the opponent's creature card
 * is moved tracked onto the battlefield under your control (as Realmbreaker does with a land), then
 * gets haste, a delayed "exile it at the next end step" trigger, and the exile-on-leave replacement.
 * Both exile effects live on the game rather than on the creature, so it losing its abilities doesn't
 * stop them.
 */
val GruesomeEncore = card("Gruesome Encore") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Put target creature card from an opponent's graveyard onto the battlefield under your " +
        "control. It gains haste. Exile it at the beginning of the next end step. If that creature would " +
        "leave the battlefield, exile it instead of putting it anywhere else."

    spell {
        target(TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(returned) {
                // "It gains haste."
                run(Effects.GrantKeyword(Keyword.HASTE, returned.asTarget, Duration.Permanent))
                // "Exile it at the beginning of the next end step."
                run(Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Move(returned.asTarget, Zone.EXILE)))
                // "If that creature would leave the battlefield, exile it instead of putting it anywhere else."
                run(Effects.GrantExileOnLeave(returned.asTarget))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Adrian Smith"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f7f31fb-af96-4c8c-80fa-219ebd7c3d4d.jpg?1783941384"
    }
}
