package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mortivore — Odyssey #152
 * {2}{B}{B} · Creature — Lhurgoyf · * / *
 *
 * Mortivore's power and toughness are each equal to the number of creature cards in all graveyards.
 * {B}: Regenerate this creature.
 *
 * The *-body is a characteristic-defining ability (`dynamicStats`), Lhurgoyf's shape without the
 * toughness offset: [Player.Each] makes "all graveyards" all of them.
 */
val Mortivore = card("Mortivore") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Lhurgoyf"
    dynamicStats(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Creature))
    oracleText = "Mortivore's power and toughness are each equal to the number of creature cards in all graveyards.\n" +
        "{B}: Regenerate this creature. (The next time this creature would be destroyed this turn, instead " +
        "tap it, remove it from combat, and heal all damage on it.)"

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "152"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fdc0d499-4a22-4f33-83c7-4e8cdbc3ebe6.jpg?1783945242"
    }
}
