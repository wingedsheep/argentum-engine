package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Knight of Dusk
 * {1}{B}{B}
 * Creature — Human Knight
 * 2/2
 * {B}{B}: Destroy target creature blocking this creature.
 *
 * The target uses the source-relative `blockingSource()` filter (as Goblin Javelineer and Arc
 * Spitter do), so only a creature currently blocking Knight of Dusk is a legal target.
 */
val KnightOfDusk = card("Knight of Dusk") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "{B}{B}: Destroy target creature blocking this creature."

    activatedAbility {
        cost = Costs.Mana("{B}{B}")
        val blocker = target(TargetFilter(GameObjectFilter.Creature.blockingSource()))
        effect = Effects.Destroy(blocker)
        description = "{B}{B}: Destroy target creature blocking this creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Ron Spencer"
        flavorText = "Fall like night upon the foe.\n—Motto of the Knights of Dusk"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8aba09c4-9259-4743-9e4a-a63505f1efe6.jpg?1783946638"
    }
}
