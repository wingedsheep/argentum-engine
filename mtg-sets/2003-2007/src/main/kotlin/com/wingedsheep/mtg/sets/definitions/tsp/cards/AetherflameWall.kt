package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Aetherflame Wall — Time Spiral #142
 * {1}{R}
 * Creature — Wall
 * 0/4
 * Defender
 * This creature can block creatures with shadow as though they didn't have shadow.
 * {R}: This creature gets +1/+0 until end of turn.
 *
 * The attacker is treated as lacking shadow, so if the Wall itself gains shadow it can block
 * nothing (the card's ruling).
 */
val AetherflameWall = card("Aetherflame Wall") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 4
    oracleText = "Defender\n" +
        "This creature can block creatures with shadow as though they didn't have shadow.\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.DEFENDER)

    staticAbility {
        ability = CanBlockAsThough(
            GameObjectFilter.Creature.withKeyword(Keyword.SHADOW),
            BlockingAssumption.AttackerLacks(Keyword.SHADOW)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93b14f08-dd93-4a9f-a616-8f8d0b26b966.jpg?1783943225"
    }
}
