package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PrismaticEnding = card("Prismatic Ending") {
    manaCost = "{X}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Converge — Exile target nonland permanent if its mana value is less than or equal to the number of colors of mana spent to cast this spell."

    spell {
        val x = target(TargetFilter(GameObjectFilter.NonlandPermanent))
        effect = Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.manaValueOf(x), ComparisonOperator.LTE, DynamicAmounts.colorsOfManaSpent()),
            Effects.Exile(x)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "John Stanko"
        flavorText = "Right before his demise, he experienced a shattering revelation."
        imageUri = "https://cards.scryfall.io/normal/front/8/2/825969b9-3c70-4fca-8cab-696e9ca7cdb2.jpg?1783926888"
        ruling("2021-06-18", "The mana value is not a targeting condition. It is checked only as the spell resolves.")
        ruling("2021-06-18", "You can choose any value for X. Choosing a higher value for X lets you pay more mana and thus spend more colors of mana to cast it. For example, if you choose 0 for the value of X and pay {W} to cast Prismatic Ending, you can exile a nonland permanent with mana value 0 or 1. If you choose 4 for the value of X and pay {W}{U}{B}{R}{G}, you can exile a nonland permanent with mana value 5 or less.")
        ruling("2021-06-18", "Unless a spell or ability allows you to, you can't choose to pay more mana for a spell with a converge ability just to spend more colors of mana. Likewise, if a spell or ability reduces the amount of mana it costs you to cast a spell with converge, you can't ignore that cost reduction in order to spend more colors of mana.")
        ruling("2021-06-18", "The maximum number of colors of mana you can spend to cast a spell is five. Colorless is not a color. Note that the cost of a spell with converge may limit how many colors of mana you can spend.")
        ruling("2021-06-18", "If there are any alternative or additional costs to cast a spell with a converge ability, the colors of mana spent to pay those costs will count.")
        ruling("2021-06-18", "If you cast a spell with converge without spending any mana to cast it (perhaps because an effect allowed you to cast it without paying its mana cost), then the number of colors spent to cast it will be zero.")
        ruling("2021-06-18", "If a spell with a converge ability is copied, no mana was spent to cast the copy, so the number of colors of mana spent to cast the spell will be zero. The number of colors spent to cast the original spell is not copied.")
    }
}
