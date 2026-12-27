package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Gavony = card("Gavony") {
    colorIdentity = ""
    typeLine = "Plane — Innistrad"
    oracleText = "All creatures have vigilance.\nWhenever chaos ensues, creatures you control gain indestructible until end of turn."

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.AllCreatures)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb03f60c-d317-4b4c-9747-380abf5fa7ef.jpg?1783917225"
        ruling("2013-07-01", "The chaos ability grants indestructible only to creatures that you control at the time it resovles. Creatures that you gain control of later in the turn will not have indestructible.")
        ruling("2013-07-01", "If another player gains control of one of your creatures after the chaos ability resolves, that creature will continue to have indestructible until end of turn.")
    }
}
