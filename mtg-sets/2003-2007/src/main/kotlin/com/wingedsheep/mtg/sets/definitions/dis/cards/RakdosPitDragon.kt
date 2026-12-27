package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RakdosPitDragon = card("Rakdos Pit Dragon") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 3
    toughness = 3
    oracleText = "{R}{R}: This creature gains flying until end of turn.\n" +
        "{R}: This creature gets +1/+0 until end of turn.\n" +
        "Hellbent — This creature has double strike as long as you have no cards in hand."

    activatedAbility {
        cost = Costs.Mana("{R}{R}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter.source()),
            condition = Conditions.EmptyHand
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e47bdc80-26e9-4119-9dda-476aac8447ba.jpg?1783943419"
        ruling(
            "2006-05-01",
            "If Rakdos Pit Dragon loses double strike after first strike combat damage has been dealt, it won't " +
                "deal damage during the normal combat damage step."
        )
    }
}
