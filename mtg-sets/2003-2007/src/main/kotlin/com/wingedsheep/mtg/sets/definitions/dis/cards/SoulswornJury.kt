package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoulswornJury = card("Soulsworn Jury") {
    manaCost = "{2}{W}"
    colorIdentity = "WU"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 4
    oracleText = "Defender (This creature can't attack.)\n" +
        "{1}{U}, Sacrifice this creature: Counter target creature spell."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.SacrificeSelf)
        target(TargetFilter.CreatureSpellOnStack)
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "In death, as in life, they protect the Grand Arbiter from exposure to contrary points of view."
        imageUri = "https://cards.scryfall.io/normal/front/6/6/668c4e40-0035-44e0-8401-dd17fa11ecd4.jpg?1783943443"
    }
}
