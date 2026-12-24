package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheFlux = card("The Flux") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after VI.)\n" +
        "I — This Saga deals 4 damage to target creature an opponent controls.\n" +
        "II, III, IV, V — Exile the top card of your library. You may play that card this turn.\n" +
        "VI — Add six {R}."

    sagaChapter(1) {
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.DealDamage(4, t)
    }

    sagaChapter(2) {
        effect = Patterns.Exile.impulse(1)
    }

    sagaChapter(3) {
        effect = Patterns.Exile.impulse(1)
    }

    sagaChapter(4) {
        effect = Patterns.Exile.impulse(1)
    }

    sagaChapter(5) {
        effect = Patterns.Exile.impulse(1)
    }

    sagaChapter(6) {
        effect = Effects.AddMana(Color.RED, 6)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/026611f8-ae07-464f-afe5-6e94bcfac05e.jpg?1783914650"
        ruling("2023-10-13", "You must pay all costs and follow all normal timing rules to play a card with The Flux's middle chapter abilities. For example, you can play a land exiled this way only during your main phase while the stack is empty.")
    }
}
