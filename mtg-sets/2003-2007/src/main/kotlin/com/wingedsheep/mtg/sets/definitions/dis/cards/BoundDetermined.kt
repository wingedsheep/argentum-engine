package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoundDetermined = card("Bound // Determined") {
    colorIdentity = "UBG"

    layout = CardLayout.SPLIT

    face("Bound") {
        manaCost = "{3}{B}{G}"
        typeLine = "Instant"
        oracleText = "Sacrifice a creature. Return up to X cards from your graveyard to your hand, " +
            "where X is the number of colors that creature was. Exile this card."

        spell {
            selfExile()
            effect = Effects.Pipeline {
                // A creature sacrificed to cast this (casualty) is recorded ahead of the one sacrificed here.
                val paid = storeNumber(DynamicAmounts.permanentsSacrificedThisWay())
                run(Effects.SacrificeOwn(GameObjectFilter.Creature))
                val colors = DynamicAmounts.conditional(
                    Conditions.CompareAmounts(paid.amount, ComparisonOperator.GTE, 1),
                    ifTrue = DynamicAmounts.colorCountOf(EffectTarget.SacrificedAsCost(1)),
                    ifFalse = DynamicAmounts.colorCountOf(EffectTarget.SacrificedAsCost(0))
                )
                val returned = chooseUpTo(
                    colors,
                    from = gather(Zone.GRAVEYARD),
                    prompt = "Choose cards to return to your hand"
                )
                toHand(returned)
            }
        }
    }

    face("Determined") {
        manaCost = "{G}{U}"
        typeLine = "Instant"
        oracleText = "Other spells you control can't be countered this turn.\nDraw a card."

        spell {
            effect = Effects.GrantSpellsCantBeCountered(spellFilter = GameObjectFilter.Any) then
                Effects.DrawCards(1)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dc20e14-e304-4c14-a87b-322a76e214d5.jpg?1783943387"
        ruling("2006-05-01", "Spells you control may be countered by spells or abilities while Determined is on the stack, waiting to resolve.")
        ruling("2006-05-01", "The cards in the graveyard that you return as part of Bound's effect aren't targeted. They're chosen when the spell resolves. The creature you sacrificed may be one of them.")
        ruling("2006-05-01", "After Determined resolves, any spells or abilities that would counter a spell you control that turn will still resolve. They just won't counter that spell.")
        ruling("2006-05-01", "The creature is sacrificed when Bound resolves. It's not an additional cost. It's not optional. If you can't sacrifice a creature or a colorless creature is sacrificed, no cards are returned.")
    }
}
