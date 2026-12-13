package com.wingedsheep.mtg.sets.definitions.plc.cards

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
 * Shrouded Lore — Planar Chaos #91 (canonical printing)
 * {B} · Sorcery
 *
 * Target opponent chooses a card in your graveyard. You may pay {B}. If you do, repeat this process
 * except that opponent can't choose a card already chosen for Shrouded Lore. Then put the last chosen
 * card into your hand.
 *
 * Each pass offers the graveyard minus `soFar`, the cards earlier passes chose. Once every card has
 * been chosen a pass chooses nothing but still offers the payment (first ruling), and the last card
 * chosen stays the last one added to the union.
 */
val ShroudedLore = card("Shrouded Lore") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent chooses a card in your graveyard. You may pay {B}. If you do, " +
        "repeat this process except that opponent can't choose a card already chosen for " +
        "Shrouded Lore. Then put the last chosen card into your hand."

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline(
            descriptionOverride = "Target opponent chooses a card in your graveyard. You may pay {B}. If you do, " +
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
                    cost = ManaCost.parse("{B}"),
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
        collectorNumber = "91"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a26bf956-90eb-4221-a8e0-c8414d819072.jpg?1783943150"
        ruling("2007-02-01", "You target an opponent when you cast Shrouded Lore. The opponent chooses a card in your graveyard as Shrouded Lore resolves. After that choice is made, you’re given the option to pay {B}. If you do, the targeted opponent must choose a different card, if there is one. (If there isn’t one, this part is skipped.) Then you’re given the option to pay {B} again. As long as you keep paying {B}, the process continues. As soon as you decline to pay {B}, the last card that was chosen by the opponent is put into your hand.")
        ruling("2007-02-01", "The spell has no knowledge of cards chosen for other spells named Shrouded Lore.")
    }
}
