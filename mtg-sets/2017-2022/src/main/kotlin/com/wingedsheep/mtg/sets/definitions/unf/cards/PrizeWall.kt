package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrizeWall = card("Prize Wall") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 4
    oracleText = "Defender\n" +
        "{U}, {T}: You get {TK}.\n" +
        "{4}{U}, {T}: You may put a sticker on a nonland permanent you own. Activate only as a sorcery."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}{U}"), Costs.Tap)
        effect = Effects.PutSticker()
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Andrea Radeck"
        flavorText = "\"That bear's been there since the Astrotorium opened. I've seen it move.\"\n—Ernst, deep fry cook"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bffd0fd2-2e53-41a8-8824-7ae4ba1a886f.jpg?1783920593"
    }
}
