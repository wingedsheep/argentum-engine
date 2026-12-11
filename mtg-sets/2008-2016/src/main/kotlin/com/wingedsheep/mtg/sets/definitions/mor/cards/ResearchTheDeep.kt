package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Research the Deep — Morningtide #46
 * {1}{U} · Sorcery
 *
 * Draw a card. Clash with an opponent. If you win, return Research the Deep to its owner's hand.
 *
 * Same rebuy shape as Redeem the Lost: on a win, `CardSource.Entity(EffectTarget.Self)` gathers the
 * resolving spell off the stack into its owner's hand during resolution, so the CR 608.2n graveyard
 * step finds nothing to move. Losing the clash leaves the spell to that step as normal.
 */
val ResearchTheDeep = card("Research the Deep") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw a card. Clash with an opponent. If you win, return Research the Deep to its owner's hand. " +
        "(Each clashing player reveals the top card of their library, then puts that card on their choice of " +
        "the top or bottom. A player wins if their card had a greater mana value.)"

    spell {
        effect = Effects.DrawCards(1) then
            Patterns.Mechanic.clash(
                Effects.Pipeline {
                    toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                }
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Eric Fortune"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/927bab71-a208-4ff2-b6c9-51b63468db38.jpg?1783942796"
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
