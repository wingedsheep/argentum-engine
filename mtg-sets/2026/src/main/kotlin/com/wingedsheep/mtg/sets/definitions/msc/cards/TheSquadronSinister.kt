package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayhem
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheSquadronSinister = card("The Squadron Sinister") {
    manaCost = "{5}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Villain"
    power = 5
    toughness = 5
    oracleText = "Flying, haste\n" +
        "Other Villains you control get +2/+2 and have flying and haste.\n" +
        "Mayhem {3}{U}{R} (You may cast this card from your graveyard for {3}{U}{R} if you discarded it " +
        "this turn. Timing rules still apply.)"

    keywords(Keyword.FLYING, Keyword.HASTE)

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Villain"), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Villain"), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Villain"), excludeSelf = true))
    }

    mayhem("{3}{U}{R}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Javier Charro"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96714d95-baef-45e3-a2b0-00a8bdb3a76d.jpg?1783903271"
    }
}
