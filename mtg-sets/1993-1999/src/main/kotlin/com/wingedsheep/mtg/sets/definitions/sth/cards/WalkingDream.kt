package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val WalkingDream = card("Walking Dream") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 3
    toughness = 3
    oracleText = "This creature can't be blocked.\n" +
        "This creature doesn't untap during your untap step if an opponent controls two or more creatures."

    staticAbility {
        ability = CantBeBlocked()
    }

    staticAbility {
        condition = Conditions.CompareAmounts(
            // Any single opponent with two creatures, not the opponents' creatures added together.
            DynamicAmounts.greatestAmongPlayers(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
                players = Player.EachOpponent
            ),
            ComparisonOperator.GTE, 2
        )
        ability = UntapLimitPerStep(GameObjectFilter.Permanent.sourceItself(), 0)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Richard Kane Ferguson"
        flavorText = "Dreams, by definition, live shorter lives than those who dream them."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd2f906d-b127-400a-809b-449f1e7f647b.jpg?1783946565"
    }
}
