package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TalruumChampion = card("Talruum Champion") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur"
    power = 3
    toughness = 3
    oracleText = "First strike\n" +
        "Whenever this creature blocks or becomes blocked by a creature, that creature loses first strike " +
        "until end of turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.RemoveKeyword(Keyword.FIRST_STRIKE, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Pete Venters"
        flavorText = "In the Talruum language, there is no word for \"surprised.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33730a07-754c-4606-bfac-d73454af9567.jpg?1783946985"
    }
}
