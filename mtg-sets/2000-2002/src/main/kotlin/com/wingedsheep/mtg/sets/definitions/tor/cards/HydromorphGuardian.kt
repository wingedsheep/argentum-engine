package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hydromorph Guardian — Torment #39
 * {2}{U} · Creature — Elemental · 2/2
 *
 * {U}, Sacrifice this creature: Counter target spell that targets a creature you control.
 *
 * One matching creature among the spell's targets is enough. The target is chosen before the
 * sacrifice is paid (CR 602.2b), so a spell aimed only at this creature can be chosen, but it is an
 * illegal target once this creature is gone and the ability doesn't resolve (CR 608.2b).
 */
val HydromorphGuardian = card("Hydromorph Guardian") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 2
    oracleText = "{U}, Sacrifice this creature: Counter target spell that targets a creature you control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.SacrificeSelf)
        target(TargetFilter.SpellOnStack.targetsMatching(GameObjectFilter.Creature.youControl()))
        effect = Effects.CounterSpell()
        description = "{U}, Sacrifice this creature: Counter target spell that targets a creature you control."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "39"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40e4ace0-421d-4e8e-ab85-8f74757e99c7.jpg?1783945162"
    }
}
