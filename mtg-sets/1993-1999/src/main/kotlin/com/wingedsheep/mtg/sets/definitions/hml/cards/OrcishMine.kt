package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val OrcishMine = card("Orcish Mine") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "This Aura enters with three ore counters on it.\n" +
        "At the beginning of your upkeep and whenever enchanted land becomes tapped, remove an ore counter " +
        "from this Aura.\n" +
        "When the last ore counter is removed from this Aura, destroy enchanted land and this Aura deals 2 " +
        "damage to that land's controller."

    auraTarget = TargetObject(filter = TargetFilter.Land)
    replacementEffect(EntersWithCounters(counterType = CounterType.ORE, count = 3, selfOnly = true))

    for (event in listOf(Triggers.you.beginningOf(Step.UPKEEP), Triggers.attached.becomesTapped())) {
        triggeredAbility {
            trigger = event
            effect = Effects.RemoveCounters(CounterType.ORE, 1, EffectTarget.Self)
            description = "At the beginning of your upkeep and whenever enchanted land becomes tapped, " +
                "remove an ore counter from this Aura."
        }
    }

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.ORE, lastRemoved = true)
        val land = EffectTarget.EnchantedPermanent
        effect = Effects.Destroy(land) then Effects.DealDamage(
            2, EffectTarget.PlayerRef(Player.ControllerOf("enchanted land", land))
        )
        description = "When the last ore counter is removed from this Aura, destroy enchanted land " +
            "and this Aura deals 2 damage to that land's controller."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "78"
        artist = "Kaja Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a630875-b43d-4591-992c-117e1212fa34.jpg?1783947282"
    }
}
