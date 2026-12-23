package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VelaTheNightClad = card("Vela the Night-Clad") {
    manaCost = "{4}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Wizard"
    power = 4
    toughness = 4
    oracleText = "Intimidate (This creature can't be blocked except by artifact creatures and/or creatures that " +
        "share a color with it.)\n" +
        "Other creatures you control have intimidate.\n" +
        "Whenever Vela or another creature you control leaves the battlefield, each opponent loses 1 life."

    keywords(Keyword.INTIMIDATE)

    staticAbility {
        ability = GrantKeyword(Keyword.INTIMIDATE, GroupFilter.OtherCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).leaves()
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "107"
        artist = "Allen Williams"
        flavorText = "Vela snuffs out every trace of Krond's reign, leaving pure nightfall in her wake."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e23b9df-2419-4906-8b21-29af6f65a2c3.jpg?1783940593"
        ruling("2012-06-01", "If Vela leaves the battlefield at the same time as other creatures you control, its ability will trigger for each of those creatures.")
    }
}
