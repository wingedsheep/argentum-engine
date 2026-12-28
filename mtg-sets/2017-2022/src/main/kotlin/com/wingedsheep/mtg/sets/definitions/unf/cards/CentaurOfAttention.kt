package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats

val CentaurOfAttention = card("Centaur of Attention") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Performer"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, roll five six-sided dice and store those results on it.\n" +
        "At the beginning of combat on your turn, you may reroll any number of this creature's stored results.\n" +
        "This creature gets +X/+X, where X is the greatest number of stored results on it of the same value."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.RollDice(count = DynamicAmounts.fixed(5), storeOnSource = true)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.RerollStoredDice()
    }

    staticAbility {
        val repeated = DynamicAmounts.mostMatchingStoredDice()
        ability = GrantDynamicStats(Filters.Self, repeated, repeated)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Leonardo Santanna"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3eecbc0a-237d-433f-9edf-7420819f1301.jpg?1783920558"
        ruling("2022-10-07", "To get the largest bonus from the last ability, you want all five dice to have the same result. It doesn't matter what result that is. The value of X is the largest number of dice that match, not what number they're showing. For example, if your five results are 1, 1, 3, 3, and 4, Centaur of Attention would get +2/+2.")
        ruling("2022-10-07", "To store a result means to note the result, ya see. You can do it by keeping a die with that result on Centaur of Attention, or just by writing down the result. To reroll a noted result, roll a die with the same number of sides and replace the noted result with the new result.")
        ruling("2022-10-07", "You may reroll any results stored on Centaur of Attention, even those you chose not to reroll on previous turns.")
        ruling("2022-10-07", "If Centaur of Attention's enters-the-battlefield ability is copied or triggers multiple times somehow, it's possible to store more than five results on it. This is awesome. The last ability will consider all stored results and look for any that match each other.")
    }
}
