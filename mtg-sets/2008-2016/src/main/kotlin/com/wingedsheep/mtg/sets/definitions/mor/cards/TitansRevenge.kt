package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Titan's Revenge — Morningtide #110
 * {X}{R}{R} · Sorcery
 *
 * Titan's Revenge deals X damage to any target. Clash with an opponent. If you win, return
 * Titan's Revenge to its owner's hand.
 *
 * Redeem the Lost's shape: winning the clash gathers the resolving spell off the stack into its
 * owner's hand, so the CR 608.2n graveyard step finds nothing to move. Back in hand, X is gone
 * with the spell — the next cast picks a fresh X.
 */
val TitansRevenge = card("Titan's Revenge") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Titan's Revenge deals X damage to any target. Clash with an opponent. If you win, " +
        "return Titan's Revenge to its owner's hand. (Each clashing player reveals the top card of their " +
        "library, then puts that card on their choice of the top or bottom. A player wins if their card " +
        "had a greater mana value.)"

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.xValue(), t) then
            Patterns.Mechanic.clash(
                Effects.Pipeline {
                    toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                }
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1b0f9ca-b752-4dd6-982b-06bb3a27ddbc.jpg?1783942782"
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
