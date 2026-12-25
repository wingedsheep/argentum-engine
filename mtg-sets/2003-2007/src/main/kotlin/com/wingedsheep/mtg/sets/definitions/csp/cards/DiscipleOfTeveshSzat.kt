package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Disciple of Tevesh Szat
 * {2}{B}{B}
 * Creature — Human Cleric
 * 3/1
 *
 * {T}: Target creature gets -1/-1 until end of turn.
 * {4}{B}{B}, {T}, Sacrifice this creature: Target creature gets -6/-6 until end of turn.
 */
val DiscipleOfTeveshSzat = card("Disciple of Tevesh Szat") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Cleric"
    oracleText = "{T}: Target creature gets -1/-1 until end of turn.\n" +
        "{4}{B}{B}, {T}, Sacrifice this creature: Target creature gets -6/-6 until end of turn."
    power = 3
    toughness = 1

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.Tap
        effect = Effects.ModifyStats(-1, -1, creature)
    }

    activatedAbility {
        val creature = target(TargetFilter.Creature)
        cost = Costs.Composite(Costs.Mana("{4}{B}{B}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.ModifyStats(-6, -6, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Pete Venters"
        flavorText = "\"You pray to Freyalise, but she cannot hear your pleas. It is Tevesh Szat who will claim your soul.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f99ec07-8af7-4e80-9f0e-fa304a94d4b4.jpg"
    }
}
