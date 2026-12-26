package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinGame = card("Goblin Game") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player hides at least one item, then all players reveal them simultaneously. Each player " +
        "loses life equal to the number of items they revealed. The player who revealed the fewest items " +
        "then loses half their life, rounded up. If two or more players are tied for fewest, each loses " +
        "half their life, rounded up."

    spell {
        effect = Effects.SecretNumbers(
            minValue = 1,
            maxValue = DynamicAmounts.fixed(Int.MAX_VALUE),
            eachEffect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.Controller),
            lowestEffect = Effects.LoseHalfLife(roundUp = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbe6e7e5-ffea-4c6c-8a42-28e695029f24.jpg?1783945618"
        ruling("2007-02-01", "If you attempt to halve a negative life total, you halve 0. This means that the life total stays the same. A life total of -10 would remain -10.")
        ruling("2004-10-04", "When it comes to choice of items, use common sense. Items should be small enough to hide but large enough to count. Make it clear what kind of object you are hiding beforehand. For example, one player may choose coins and the other may choose dice. If you can’t find something convenient to hide, write numbers on a piece of paper and reveal the numbers. Make sure the numbers are unambiguous (for example, underline a 6 or 9 so it can’t be misread).")
    }
}
