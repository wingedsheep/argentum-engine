package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TaskMageAssembly = card("Task Mage Assembly") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When there are no creatures on the battlefield, sacrifice this enchantment.\n" +
        "{2}: This enchantment deals 1 damage to target creature. Any player may activate this ability but " +
        "only as a sorcery."

    stateTriggeredAbility {
        condition = Exists(Player.Each, Zone.BATTLEFIELD, GameObjectFilter.Creature, negate = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/258a9cdd-c626-404e-b82d-01091f11f107.jpg?1783945775"
    }
}
