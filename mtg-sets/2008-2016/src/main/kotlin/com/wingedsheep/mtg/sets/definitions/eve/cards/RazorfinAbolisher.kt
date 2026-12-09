package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Razorfin Abolisher
 * {2}{U}
 * Creature — Merfolk Wizard
 * 2/2
 * {1}{U}, {T}: Return target creature with a counter on it to its owner's hand.
 */
val RazorfinAbolisher = card("Razorfin Abolisher") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "{1}{U}, {T}: Return target creature with a counter on it to its owner's hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.Tap)
        val creature = target(TargetFilter(GameObjectFilter.Creature.withAnyCounter()))
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "William O'Connor"
        flavorText = "Once you have been marked by the merrow, you are not long for their waters."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed978036-c473-46d8-8302-3707d222aff5.jpg?1783942689"
        ruling("2008-08-01", "Razorfin Abolisher's ability can target a creature with any kind of counter on it, not just a -1/-1 counter.")
        ruling("2008-08-01", "If the targeted creature no longer has any counters on it when the ability resolves, the ability won't resolve because its only target is illegal. The creature will stay on the battlefield.")
    }
}
