package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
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

val GrimReapersScythe = card("Grim Reaper's Scythe") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact"
    oracleText = "Whenever one or more creature cards leave your graveyard, create a 2/2 black Zombie creature token.\n" +
        "{3}{B}, {T}, Sacrifice two creatures: Return target creature card from your graveyard to the " +
        "battlefield with a finality counter on it. Activate only as a sorcery. (If a creature with a " +
        "finality counter on it would die, exile it instead.)"

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).leaveYourGraveyard()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Zombie"),
            colors = setOf(Color.BLACK),
            imageUri = "https://cards.scryfall.io/normal/front/3/d/3d13fb9e-6906-47d3-b22d-c8817b2403b3.jpg?1783925228"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{B}"), Costs.Tap, Costs.SacrificeMultiple(2, GameObjectFilter.Creature))
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Move(t, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller,
            fromZone = Zone.GRAVEYARD, addCounterType = CounterType.FINALITY)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "658"
        artist = "Jason Smith"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16e47e94-4bab-4818-8197-47435af7dab2.jpg?1783903061"
    }
}
