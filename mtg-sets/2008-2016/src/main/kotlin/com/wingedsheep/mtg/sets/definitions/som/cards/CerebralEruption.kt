package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cerebral Eruption — Scars of Mirrodin #86
 * {2}{R}{R} · Sorcery
 *
 * Target opponent reveals the top card of their library. Cerebral Eruption deals damage equal to
 * the revealed card's mana value to that player and each creature that player controls. If a land
 * card is revealed this way, return Cerebral Eruption to its owner's hand.
 *
 * - The revealed card stays on top of the library; its mana value (X counts as 0, a land is 0) is
 *   read off the pipeline collection (the Parker Luck shape). An empty library reveals nothing:
 *   no damage, no return.
 * - Only the opponent is targeted, so hexproof creatures they control are still dealt damage
 *   (the Chandra, Flame's Fury −8 shape).
 * - The return happens *during* resolution: `CardSource.Entity(EffectTarget.Self)` moves the
 *   resolving spell off the stack to its owner's hand, so it never reaches the graveyard (ruling;
 *   the Psychic Miasma shape).
 */
val CerebralEruption = card("Cerebral Eruption") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals the top card of their library. Cerebral Eruption deals damage " +
        "equal to the revealed card's mana value to that player and each creature that player controls. " +
        "If a land card is revealed this way, return Cerebral Eruption to its owner's hand."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(1, opponent.asPlayer))
            reveal(revealed)
            val damage = DynamicAmounts.manaValueOf(revealed)
            run(Effects.DealDamage(damage, opponent))
            run(
                Patterns.Group.dealDamageToAll(
                    damage,
                    GroupFilter(GameObjectFilter.Creature.targetPlayerControls(opponent)),
                )
            )
            run(
                Effects.If(
                    condition = whenMatches(revealed, GameObjectFilter.Land),
                    then = Effects.Pipeline {
                        toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                    },
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77161159-ee2c-485d-8674-d8590ccc62e1.jpg?1783941726"
        ruling(
            "2011-01-01",
            "Once the card is revealed, it's too late for players to respond. The targeted opponent can't, " +
                "for example, see how much damage will be dealt, then cast a damage prevention spell or " +
                "activate a regeneration ability."
        )
        ruling("2011-01-01", "If the mana cost of the revealed card includes {X}, X is considered to be 0.")
        ruling(
            "2011-01-01",
            "If a land card is revealed this way, Cerebral Eruption is returned to its owner's hand from the " +
                "stack. It finishes resolving, but it isn't put into the graveyard."
        )
    }
}
