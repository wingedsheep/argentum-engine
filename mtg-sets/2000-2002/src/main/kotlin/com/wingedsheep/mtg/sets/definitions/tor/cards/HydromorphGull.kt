package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hydromorph Gull — Torment #40
 * {3}{U}{U} · Creature — Elemental Bird · 3/3
 *
 * Flying
 * {U}, Sacrifice this creature: Counter target spell that targets a creature you control.
 *
 * One matching creature among the spell's targets is enough. The target is chosen before the
 * sacrifice is paid (CR 602.2b), so a spell aimed only at this creature can be chosen, but it is an
 * illegal target once this creature is gone and the ability doesn't resolve (CR 608.2b).
 */
val HydromorphGull = card("Hydromorph Gull") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental Bird"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "{U}, Sacrifice this creature: Counter target spell that targets a creature you control."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.SacrificeSelf)
        target(TargetFilter.SpellOnStack.targetsMatching(GameObjectFilter.Creature.youControl()))
        effect = Effects.CounterSpell()
        description = "{U}, Sacrifice this creature: Counter target spell that targets a creature you control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06b1c8fc-e09b-479b-ac15-f659acb2f50f.jpg?1783945162"
    }
}
