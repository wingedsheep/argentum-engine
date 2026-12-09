package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Kithkin Spellduster
 * {4}{W}
 * Creature — Kithkin Wizard
 * 2/3
 * Flying
 * {1}{W}, Sacrifice this creature: Destroy target enchantment.
 * Persist
 *
 * Persist is engine-live through [Keyword.PERSIST], so a sacrificed Spellduster comes back once as a
 * 1/2 and can be sacrificed again.
 */
val KithkinSpellduster = card("Kithkin Spellduster") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Wizard"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "{1}{W}, Sacrifice this creature: Destroy target enchantment.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.FLYING, Keyword.PERSIST)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.SacrificeSelf)
        val enchantment = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(enchantment)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Trevor Hairsine"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71547cb8-b275-4ff2-a7fa-327cb493ce04.jpg"
    }
}
