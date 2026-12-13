package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.NumberSlot
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Forgotten Lore — Ice Age #237 (canonical printing)
 * {G} · Sorcery
 *
 * Target opponent chooses a card in your graveyard. You may pay {G}. If you do, repeat this process
 * except that opponent can't choose a card already chosen for Forgotten Lore. Then put the last chosen
 * card into your hand.
 *
 * Each pass offers the graveyard minus `soFar`, the cards earlier passes chose. Once every card has
 * been chosen a pass chooses nothing but still offers the payment (first ruling), and the last card
 * chosen stays the last one added to the union.
 */
val ForgottenLore = card("Forgotten Lore") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target opponent chooses a card in your graveyard. You may pay {G}. If you do, " +
        "repeat this process except that opponent can't choose a card already chosen for " +
        "Forgotten Lore. Then put the last chosen card into your hand."

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline(
            descriptionOverride = "Target opponent chooses a card in your graveyard. You may pay {G}. If you do, " +
                "repeat this process with a card not chosen before. Then put the last chosen card into your hand."
        ) {
            val chosen = repeatAccumulating { soFar ->
                val pick = chooseExactly(
                    1,
                    from = exclude(gather(Zone.GRAVEYARD), soFar),
                    chooser = Chooser.TargetPlayer,
                    prompt = "Choose a card in your opponent's graveyard"
                )
                var paid: NumberSlot? = null
                run(Effects.MayPay(
                    cost = ManaCost.parse("{G}"),
                    then = Effects.Pipeline { paid = storeNumber(DynamicAmount.Fixed(1)) },
                    subject = pick.asTarget
                ))
                pick to RepeatCondition.WhileCondition(
                    Conditions.CompareAmounts(checkNotNull(paid).amount, ComparisonOperator.EQ, 1)
                )
            }
            toHand(filter(chosen, CollectionFilter.LastAdded))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "237"
        artist = "Harold McNeill"
        flavorText = "In ashes are the gems of history."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb01dd39-a957-4c1a-86cf-f31a699a154a.jpg?1783947478"
        ruling("2008-10-01", "You target an opponent when you cast Forgotten Lore. The opponent chooses a card in your graveyard as Forgotten Lore resolves. After that choice is made, you’re given the option to pay {G}. If you do, the targeted opponent must choose a different card, if there is one. (If there isn’t one, this part is skipped.) Then you’re given the option to pay {G} again. As long as you keep paying {G}, the process continues. As soon as you decline to pay {G}, the last card that was chosen by the opponent is put into your hand.")
        ruling("2008-10-01", "The spell has no knowledge of cards chosen for other spells named Forgotten Lore.")
    }
}
