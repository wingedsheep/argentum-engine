package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BElannaTorresScrapper = card("B'Elanna Torres, Scrapper") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Klingon Human Artificer"
    power = 2
    toughness = 2
    oracleText = "Vigilance, trample\n" +
        "{2}, {T}: Surveil 2, then you may reveal the top card of your library. If an artifact card is " +
        "revealed this way, draw a card. If you don't draw a card this way, put two +1/+1 counters on " +
        "B'Elanna Torres."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.Surveil(2) then Effects.ChooseAction(listOf(
            EffectChoice("Reveal the top card", Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1), revealed = true)
                ifNotEmpty(top, filter = GameObjectFilter.Artifact) {
                    run(Effects.DrawCards(1))
                } orElse {
                    run(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self))
                }
            }),
            EffectChoice("Do not reveal", Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self))
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Ana Teresa Rivera"
        flavorText = "\"I suppose it's always going to be like this. Me against the Galaxy.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc2287da-495a-4b48-9e4f-43792d3bccbb.jpg?1795410864"
        ruling("2026-10-07", "B'Elanna Torres has received a minor update to her wording to clarify her function if you choose not to reveal the top card of your library but you're playing with the top card of your library revealed due to an effect such as the one Benjamin Sisko, Besieged creates. The updated wording appears above.")
    }
}
