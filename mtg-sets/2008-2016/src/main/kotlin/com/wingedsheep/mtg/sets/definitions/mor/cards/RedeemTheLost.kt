package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Redeem the Lost — Morningtide #21
 * {1}{W} · Instant
 *
 * Target creature you control gains protection from the color of your choice until end of turn.
 * Clash with an opponent. If you win, return Redeem the Lost to its owner's hand.
 *
 * The return happens *during* resolution, the Hanabi Blast shape: `CardSource.Entity(EffectTarget.Self)`
 * gathers the resolving spell off the stack into its **owner's** hand, so the CR 608.2n "put it into
 * its owner's graveyard" step then finds nothing to move. Losing the clash leaves the spell to that
 * step as normal; a spell that doesn't resolve (its target became illegal) never clashes at all.
 */
val RedeemTheLost = card("Redeem the Lost") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature you control gains protection from the color of your choice until end of turn. " +
        "Clash with an opponent. If you win, return Redeem the Lost to its owner's hand. (Each clashing player " +
        "reveals the top card of their library, then puts that card on their choice of the top or bottom. " +
        "A player wins if their card had a greater mana value.)"

    spell {
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(creature)) then
            Patterns.Mechanic.clash(
                Effects.Pipeline {
                    toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                }
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a0f1aa1-b5be-43f0-822d-c4fcf33270d9.jpg?1783942803"
        ruling(
            "2008-04-01",
            "If you win the clash, the spell moves from the stack to your hand as part of its resolution. " +
                "It never hits the graveyard. If you don't win the clash, the spell is put into the graveyard " +
                "from the stack as normal."
        )
        ruling(
            "2008-04-01",
            "If the spell is countered or doesn't resolve for any reason (for example, if all its targets " +
                "become illegal), none of its effects happen. There is no clash, and the spell card won't be " +
                "returned to your hand."
        )
    }
}
