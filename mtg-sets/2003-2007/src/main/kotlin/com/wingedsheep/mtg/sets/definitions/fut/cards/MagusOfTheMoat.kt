package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Magus of the Moat
 * {2}{W}{W}
 * Creature — Human Wizard
 * 0/3
 *
 * Creatures without flying can't attack.
 *
 * The restriction covers every creature without flying, Magus of the Moat itself included.
 */
val MagusOfTheMoat = card("Magus of the Moat") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 3
    oracleText = "Creatures without flying can't attack."

    staticAbility {
        ability = CantAttack(GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "John Avon"
        flavorText = "\"The spirits of the mythic ones ever circle their beloved keep, forbidding entry to all " +
            "who come with the heavy tread of hate.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20dcdda9-66a2-401f-9e1b-5603f771f56f.jpg?1783943127"
    }
}
