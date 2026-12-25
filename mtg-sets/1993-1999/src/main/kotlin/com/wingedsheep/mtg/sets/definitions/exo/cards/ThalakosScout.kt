package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThalakosScout = card("Thalakos Scout") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Thalakos Soldier Scout"
    power = 2
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Discard a card: Return this creature to its owner's hand."

    keywords(Keyword.SHADOW)

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1703fe9d-ca70-4e8a-9d6a-6173a17d0f04.jpg?1783946520"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
    }
}
