package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ColossusSteelStalwart = card("Colossus, Steel Stalwart") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 4
    toughness = 5
    oracleText = "During your turn, Colossus has indestructible. (Damage and effects that say \"destroy\" don't " +
        "destroy him.)\n" +
        "Other Mutants you control get +1/+1."

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.source())
        condition = Conditions.IsYourTurn
    }

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Mutant"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "717"
        artist = "Lars Grant-West"
        flavorText = "\"Behind me comrades! Use my armored body as a shield!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9e94fec-3e35-4fd9-9bef-462dfa35d198.jpg?1783903041"
    }
}
