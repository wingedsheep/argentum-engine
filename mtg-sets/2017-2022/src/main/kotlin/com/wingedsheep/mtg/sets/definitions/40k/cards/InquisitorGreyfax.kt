package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InquisitorGreyfax = card("Inquisitor Greyfax") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Inquisitor"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "Unquestionable Wisdom — Other creatures you control get +1/+0 and have vigilance.\n" +
        "Hunt for Heresy — {1}, {T}: Tap target creature an opponent controls. Investigate. (Create a Clue " +
        "token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter.OtherCreaturesYouControl)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.OtherCreaturesYouControl)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Tap(t) then Effects.Investigate()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86a4afac-69fd-46e9-8009-58de59bf3f5c.jpg?1783920952"
    }
}
