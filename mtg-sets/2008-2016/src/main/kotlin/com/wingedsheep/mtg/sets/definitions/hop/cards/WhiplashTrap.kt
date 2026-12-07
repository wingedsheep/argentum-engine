package com.wingedsheep.mtg.sets.definitions.hop.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Whiplash Trap (Planechase #16; first printed there, reprinted in Zendikar #77)
 * {3}{U}{U}
 * Instant — Trap
 *
 * If an opponent had two or more creatures enter the battlefield under their control this turn,
 * you may pay {U} rather than pay this spell's mana cost.
 * Return two target creatures to their owners' hands.
 *
 * The trap is a per-opponent test — "an opponent had two or more" — so each opponent's creature
 * entry log is read in turn ([DynamicAmounts.greatestAmongPlayers] rebinds `Player.You`) and the
 * largest compared, never summed across opponents. The spell is Undo's shape: one requirement with
 * `count = 2`, bounced once per chosen target.
 */
val WhiplashTrap = card("Whiplash Trap") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Trap"
    oracleText = "If an opponent had two or more creatures enter the battlefield under their control this turn, " +
        "you may pay {U} rather than pay this spell's mana cost.\n" +
        "Return two target creatures to their owners' hands."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{U}"),
        condition = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(
                DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Creature, Player.You),
                Player.EachOpponent
            ),
            ComparisonOperator.GTE,
            2
        )
    )

    spell {
        targets(TargetFilter.Creature, count = 2)
        effect = Effects.ForEachTarget(
            Effects.ReturnToHand(EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49ad0d5f-0245-4430-9803-281b1732cb64.jpg?1783942332"
        ruling("2009-10-01", "You may ignore a Trap's alternative cost condition and simply cast it for its normal mana cost. This is true even if its alternative cost condition has been met.")
        ruling("2009-10-01", "Casting a Trap by paying its alternative cost doesn't change its mana cost or mana value. The only difference is the cost you actually pay.")
        ruling("2009-10-01", "Effects that increase or reduce the cost to cast a Trap will apply to whichever cost you chose to pay.")
        ruling("2009-10-01", "You must target two creatures as you cast Whiplash Trap. If you can't (because just one creature is on the battlefield, perhaps), you can't cast the spell.")
        ruling("2009-10-01", "You can target any two creatures, not just ones that entered this turn.")
    }
}
