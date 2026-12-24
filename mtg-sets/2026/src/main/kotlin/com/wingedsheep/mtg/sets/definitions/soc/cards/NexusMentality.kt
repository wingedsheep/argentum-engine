package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NexusMentality = card("Nexus Mentality") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one. If you control a commander as you cast this spell, you may choose both instead.\n" +
        "• Move all counters from target nonland permanent you control onto another target nonland " +
        "permanent you control.\n" +
        "• Remove all counters from target nonland permanent you control. Draw a card for each counter " +
        "removed this way."

    spell {
        modal(
            chooseCount = 2,
            minChooseCount = 1,
            dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControlACommander, 2, 1)
        ) {
            mode("Move all counters from one nonland permanent you control onto another") {
                val (from, to) = targets(TargetFilter.NonlandPermanent.youControl(), count = 2)
                effect = Effects.MoveAllCounters(from, to)
            }
            mode("Remove all counters from a nonland permanent you control and draw that many cards") {
                val permanent = target(TargetFilter.NonlandPermanent.youControl())
                effect = Effects.Pipeline {
                    val number = storeNumber(DynamicAmounts.countersOn(permanent, null))
                    run(Effects.RemoveAllCounters(permanent))
                    run(Effects.DrawCards(number.amount))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9ed2ef7-9433-4f2f-957b-b58d2ec391fe.jpg?1783903861"
        ruling("2026-03-20", "There's no extra bonus if you control more than one commander.")
        ruling("2026-03-20", "Once you've announced that you're casting a spell, players can't take any actions until you've finished doing so. Notably, opponents can't try to remove your commander to change how many modes you may choose.")
        ruling("2026-03-20", "The commander you control doesn't have to be your commander.")
        ruling("2026-03-20", "To move a counter from one permanent to another, the counter is removed from the first permanent and put onto the second. Any abilities that care about a counter being removed from or placed on a permanent will apply.")
        ruling("2026-03-20", "Once you've chosen both modes for the spell, it doesn't matter whether you continue to control a commander. This is true even if you somehow no longer control a commander as you finish casting the spell.")
    }
}
