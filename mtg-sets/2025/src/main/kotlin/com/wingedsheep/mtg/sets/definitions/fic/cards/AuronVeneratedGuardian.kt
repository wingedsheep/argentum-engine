package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AuronVeneratedGuardian = card("Auron, Venerated Guardian") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Spirit Samurai"
    power = 2
    toughness = 5
    oracleText = "Vigilance\n" +
        "Shooting Star — Whenever Auron attacks, put a +1/+1 counter on it. When you do, exile target " +
        "creature defending player controls with power less than Auron's power until Auron leaves the " +
        "battlefield."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ReflexiveTrigger(
            action = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            optional = false,
        ) {
            val t = target(TargetFilter(GameObjectFilter.Creature.defendingPlayerControls().powerLessThanEntity(EffectTarget.Self)))
            effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Colin Boyer"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb82d614-13d8-40ec-9213-8e6852d37c9c.jpg?1783906371"
        ruling("2025-06-06", "Auras attached to the exiled creature will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist. When the card returns to the battlefield, it will be a new object with no connection to the card that was exiled.")
        ruling("2025-06-06", "Once a creature is exiled by the reflexive triggered ability, it doesn't matter what happens to Auron's power. Reducing Auron's power below the exiled creature's power won't cause the exiled creature to return to the battlefield.")
        ruling("2025-06-06", "You don't choose a target for Auron's last ability at the time it triggers. Rather, a second \"reflexive\" ability triggers when you put a +1/+1 counter on it this way. You choose a target for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
        ruling("2025-06-06", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
    }
}
