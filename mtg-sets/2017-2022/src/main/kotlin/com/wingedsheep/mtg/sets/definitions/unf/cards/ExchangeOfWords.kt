package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ExchangeOfWords = card("Exchange of Words") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, choose two target creatures. For as long as this enchantment remains on the battlefield, exchange the text boxes of those creatures."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val (first, second) = targets(TargetFilter.Creature, count = 2)
        effect = Effects.ExchangeTextBoxes(first, second, Duration.WhileSourceOnBattlefield("this enchantment"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Zoltan Boros"
        flavorText = "Before criticizing, walk a mile *(about 1.6 kilometers)* in their head. That way, when you do, you're a mile away and you have their head."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c28cebf-f849-4353-9dd1-c62f05c15d0f.jpg?1783920598"
        ruling("2022-10-07", "Notably, ability stickers (and other granted abilities) aren’t part of the rules text that get exchanged. Any ability stickers on either of the two permanents continue to apply to the permanent they are on.")
        ruling("2022-10-07", "If Exchange of Words leaves the battlefield before its enters-the-battlefield ability resolves, the text boxes are never exchanged. Neither creature is ever affected. The same is true if either of the two creatures becomes an illegal target before the enters-the-battlefield ability resolved.")
        ruling("2022-10-07", "If Exchange of Words has lost its own abilities (or perhaps its text box), the effect will still only end once it is no longer on the battlefield.")
        ruling("2022-10-07", "Once the exchange has happened, either of the two creatures leaving the battlefield has no effect on the other creature’s text box. The exchange will only end once Exchange of Words is no longer on the battlefield. Similarly, further changes to either creature’s text box won’t change the other’s text box.")
        ruling("2022-10-07", "Exchanging two creatures’ text boxes means that each one loses its rules text and replaces it with the rules text the other one had. In Un- games, this also means the text boxes themselves are exchanged, including the flavor text and watermarks in those text boxes. In both cases, this is a text-changing effect.")
    }
}
