package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SweepTheSkies = card("Sweep the Skies") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Converge — Create a 1/1 colorless Thopter artifact creature token with flying for each color of mana spent to cast this spell."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.colorsOfManaSpent(),
            power = 1, toughness = 1,
            creatureTypes = setOf("Thopter"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/1/e/1e542094-8d95-463c-ae6c-8f2cd56434b2.jpg?1783926585"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Alayna Danner"
        flavorText = "A gleam of refracted light is often the only warning."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e22dcb4e-ac39-4bee-b8d0-1b6ed038834e.jpg?1783926868"
        ruling("2021-06-18", "You can choose any value for X. Choosing a higher value for X lets you pay more mana and thus spend more colors of mana to cast it. For example, if you choose 0 for the value of X and pay {U}{U} to cast Sweep the Skies, you'll create one Thopter. If you choose 4 for the value of X and pay {W}{U}{U}{B}{R}{G}, you'll create five Thopters.")
        ruling("2021-06-18", "If you cast a spell with converge without spending any mana to cast it (perhaps because an effect allowed you to cast it without paying its mana cost), then the number of colors spent to cast it will be zero.")
        ruling("2021-06-18", "If there are any alternative or additional costs to cast a spell with a converge ability, the colors of mana spent to pay those costs will count.")
        ruling("2021-06-18", "The maximum number of colors of mana you can spend to cast a spell is five. Colorless is not a color. Note that the cost of a spell with converge may limit how many colors of mana you can spend.")
        ruling("2021-06-18", "If a spell with a converge ability is copied, no mana was spent to cast the copy, so the number of colors of mana spent to cast the spell will be zero. The number of colors spent to cast the original spell is not copied.")
        ruling("2021-06-18", "Unless a spell or ability allows you to, you can't choose to pay more mana for a spell with a converge ability just to spend more colors of mana. Likewise, if a spell or ability reduces the amount of mana it costs you to cast a spell with converge, you can't ignore that cost reduction in order to spend more colors of mana.")
    }
}
