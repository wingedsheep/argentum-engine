package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CommandPerformance = card("Command Performance") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose two —\n" +
        "• Open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)\n" +
        "• Roll to visit your Attractions.\n" +
        "• You get {TK}{TK}.\n" +
        "• You may put a sticker on a nonland permanent you own."

    spell {
        modal(chooseCount = 2) {
            mode("Open an Attraction.", Effects.OpenAttraction())
            mode("Roll to visit your Attractions.", Effects.RollToVisit())
            mode("You get {TK}{TK}.", Effects.AddCounters(CounterType.TICKET, 2, EffectTarget.Controller))
            mode("You may put a sticker on a nonland permanent you own.", Effects.PutSticker())
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Kirsten Zirngibl"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/082b93fc-3490-4598-95a3-302481e8679d.jpg?1783920599"
        ruling("2022-10-07", "No matter which two modes you choose, you always follow the instructions in the order they're written. You'll open an Attraction before rolling to visit them, if applicable, and similarly you'll get tickets before you may put a sticker on a nonland permanent you own.")
    }
}
