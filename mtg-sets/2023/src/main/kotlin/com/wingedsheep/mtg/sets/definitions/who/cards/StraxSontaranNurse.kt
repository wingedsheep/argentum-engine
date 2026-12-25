package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StraxSontaranNurse = card("Strax, Sontaran Nurse") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Alien Cleric"
    power = 5
    toughness = 5
    oracleText = "Vigilance, trample\n" +
        "Grenades! — {2}, {T}, Sacrifice an artifact: Choose a player at random. When you do, Strax fights " +
        "another target creature that player controls.\n" +
        "Glory of Battle — Whenever Strax deals damage to a creature, put a +1/+1 counter on Strax."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = Effects.Pipeline {
            val player = selectTarget(Targets.Player, nonTargeting = true, atRandom = true)
            run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                val creature = target(TargetFilter(GameObjectFilter.Creature.targetPlayerControls(player.asTarget)).other())
                effect = Effects.Fight(EffectTarget.Self, creature)
            })
        }
    }

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyCreature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "160"
        artist = "John Tedrick"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4801775-70e2-4cda-959c-27f9aa623767.jpg?1783914622"
        ruling("2023-10-13", "The player is chosen at random, but Strax's controller gets to choose which of their creatures it fights.")
        ruling("2023-10-13", "If Strax is dealt damage equal to its toughness while fighting, it will die before the +1/+1 counter from its last ability can save it.")
    }
}
