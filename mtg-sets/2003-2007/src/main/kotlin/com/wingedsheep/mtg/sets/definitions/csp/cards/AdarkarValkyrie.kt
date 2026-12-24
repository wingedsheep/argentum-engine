package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AdarkarValkyrie = card("Adarkar Valkyrie") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Snow Creature — Angel"
    power = 4
    toughness = 5
    oracleText = "Flying, vigilance\n" +
        "{T}: When target creature other than this creature dies this turn, return that card to the " +
        "battlefield under your control."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.other())
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dies(),
            watchedTarget = t,
            effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Jeremy Jarvis"
        flavorText = "She doesn't escort the dead to the afterlife, but instead raises them to fight and die again."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee4336a9-c904-44a3-8cbd-a1fd5fdbcd74.jpg?1783943373"
        ruling("2006-07-15", "Adarkar Valkyrie's ability can target a token creature, but since token creatures cease to exist when they leave the battlefield, it won't be returned to the battlefield.")
    }
}
