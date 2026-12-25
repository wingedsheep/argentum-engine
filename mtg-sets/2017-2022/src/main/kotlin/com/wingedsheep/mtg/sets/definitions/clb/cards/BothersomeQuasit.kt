package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BothersomeQuasit = card("Bothersome Quasit") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon"
    power = 3
    toughness = 2
    oracleText = "Menace\n" +
        "Goaded creatures your opponents control can't block.\n" +
        "Whenever you cast a noncreature spell, goad target creature an opponent controls. (Until your " +
        "next turn, that creature attacks each combat if able and attacks a player other than you if able.)"

    keywords(Keyword.MENACE)

    staticAbility {
        ability = CantBlock(GroupFilter(GameObjectFilter.Creature.opponentControls().goaded()))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "628"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37544c90-371a-42c2-910d-d0f4de5c8537.jpg?1783922532"
        ruling("2022-06-10", "Goading a creature after it has been declared as a blocker will not remove it from combat.")
    }
}
