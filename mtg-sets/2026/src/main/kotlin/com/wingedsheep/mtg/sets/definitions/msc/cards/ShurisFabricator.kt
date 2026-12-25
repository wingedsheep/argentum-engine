package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShurisFabricator = card("Shuri's Fabricator") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, create two tapped Vibranium tokens. (They're artifacts with " +
        "indestructible and \"{T}: Add {C}. This mana can't be spent to cast a nonartifact spell.\")\n" +
        "{6}, {T}: Return target artifact card from your graveyard to the battlefield with a finality " +
        "counter on it. Activate only as a sorcery. (If a permanent with a finality counter on it would be " +
        "put into a graveyard, exile it instead.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreatePredefinedToken("Vibranium", count = 2, tapped = true)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{6}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Artifact.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller,
            fromZone = Zone.GRAVEYARD, addCounterType = CounterType.FINALITY)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "L.A. Draws"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ace834f0-7f64-4716-8599-f96f674e61a1.jpg?1783903257"
    }
}
