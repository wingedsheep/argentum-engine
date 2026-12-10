package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Oracle of Nectars
 * {2}{G/W}
 * Creature — Elf Cleric
 * 2 / 2
 *
 * {X}, {T}: You gain X life.
 *
 * - The X announced for the activation is the life gained ([DynamicAmounts.xValue]), as on Panacea.
 */
val OracleOfNectars = card("Oracle of Nectars") {
    manaCost = "{2}{G/W}"
    typeLine = "Creature — Elf Cleric"
    power = 2
    toughness = 2
    oracleText = "{X}, {T}: You gain X life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        effect = Effects.GainLife(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "233"
        artist = "Brandon Kitkouski"
        flavorText = "When elves find a fount of beauty, they protect it. Where there is beauty, there is hope."
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f6bb004-b8ef-45a0-b9bf-5a3d513689b9.jpg?1783942717"
    }
}
