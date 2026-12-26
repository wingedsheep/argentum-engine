package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val InfectiousRage = card("Infectious Rage") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/-1.\n" +
        "When enchanted creature dies, choose a creature at random this Aura can enchant. Return this card to the battlefield attached to that creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, -1)
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.Pipeline {
            val aura = filter(
                gather(CardSource.Entity(EffectTarget.Self)),
                GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD),
            )
            val host = chooseRandom(1, gather(GameObjectFilter.Creature.couldHost(EffectTarget.Self)))
            move(aura, CardDestination.ToZone(Zone.BATTLEFIELD), attachTo = host.asTarget)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/8569cdf7-e0e9-4733-98b5-56fac216fad3.jpg"
        ruling("2004-10-04", "The return does not target. Shroud is fine, but a creature with protection from red is ineligible.")
    }
}
