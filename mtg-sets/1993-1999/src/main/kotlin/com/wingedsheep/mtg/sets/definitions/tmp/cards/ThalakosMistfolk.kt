package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThalakosMistfolk = card("Thalakos Mistfolk") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Thalakos Illusion"
    power = 2
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "{U}: Put this creature on top of its owner's library."

    keywords(Keyword.SHADOW)

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.PutOnTopOfLibrary(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Richard Kane Ferguson"
        flavorText = "\"They are 'between' in every way.\"\n—Lyna, Soltari emissary"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e7b5b00-9d14-4090-b8c3-28b70375571e.jpg?1783946650"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
    }
}
