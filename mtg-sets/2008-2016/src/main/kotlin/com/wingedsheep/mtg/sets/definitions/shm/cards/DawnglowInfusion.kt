package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity

/**
 * Dawnglow Infusion
 * {X}{G/W}
 * Sorcery
 *
 * You gain X life if {G} was spent to cast this spell and X life if {W} was spent to cast this
 * spell. (Do both if {G}{W} was spent.)
 *
 * One `GainLife` whose amount sums two `ManaSpentToCastIncludes`-gated X terms, so spending both
 * colours gains X + X life as a single life-gain event (the 2008-05-01 ruling: a "whenever you gain
 * life" trigger fires just once). The conditions read the whole cost's payment on resolution.
 */
val DawnglowInfusion = card("Dawnglow Infusion") {
    manaCost = "{X}{G/W}"
    typeLine = "Sorcery"
    oracleText = "You gain X life if {G} was spent to cast this spell and X life if {W} was spent to cast this spell. " +
        "(Do both if {G}{W} was spent.)"

    spell {
        effect = Effects.GainLife(
            DynamicAmounts.conditional(
                Conditions.ManaSpentToCastIncludes(requiredGreen = 1),
                DynamicAmounts.xValue(),
                DynamicAmounts.fixed(0),
            ) + DynamicAmounts.conditional(
                Conditions.ManaSpentToCastIncludes(requiredWhite = 1),
                DynamicAmounts.xValue(),
                DynamicAmounts.fixed(0),
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "225"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/038bec82-24a0-4764-a1a0-671f597ebc35.jpg?1783942717"
        ruling("2016-06-08", "This spell cares about what mana was spent to pay its total cost, not just what mana was spent to pay the hybrid mana symbol in its cost.")
        ruling("2016-06-08", "This spell checks on resolution to see if any mana of the appropriate colors were spent to pay its cost. It doesn't matter how much mana of that color was spent; the effect isn't multiplied.")
        ruling("2016-06-08", "If this spell is copied, the copy will not have had any colors of mana paid for it, no matter what colors were spent on the original spell.")
        ruling("2008-05-01", "If you spent both {G} and {W} to cast Dawnglow Infusion, you'll gain (X + X) life. An ability that triggers whenever you gain life will trigger just once.")
        ruling("2008-05-01", "Whether you choose to spend both {G} and {W} to cast Dawnglow Infusion has no bearing on the value of X. For example, say you decide that X is 4 and you'll spend {G} on {G/W}. If you end up spending {W}{W}{R}{R}{G} to pay the cost, X is still 4 and you've spent both {G} and {W}. You'll gain a total of 8 life.")
    }
}
