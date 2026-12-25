package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GenestealerPatriarch = card("Genestealer Patriarch") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Tyranid"
    power = 4
    toughness = 4
    oracleText = "Genestealer's Kiss — Whenever this creature attacks, put an infection counter on target creature " +
        "defending player controls.\n" +
        "Children of the Cult — Whenever a creature with an infection counter on it dies, you create a " +
        "token that's a copy of that creature, except it's a Tyranid in addition to its other types."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.AddCounters(CounterType.INFECTION, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withCounter(CounterType.INFECTION)).dies()
        effect = Effects.CreateTokenCopyOfTarget(
            target = EffectTarget.TriggeringEntity, addedSubtypes = setOf(Subtype("Tyranid"))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0df01d1-6131-4ef7-abea-ba084f3b0954.jpg?1783920938"
        ruling("2022-10-07", "If you control more than one Genestealer Patriarch as a creature with an infection counter on it dies, each one's ability will trigger, and you will make two tokens that are copies of it.")
        ruling("2022-10-07", "If the copied creature had {X} in its mana cost, X is 0.")
        ruling("2022-10-07", "The token copies the creature as it last existed on the battlefield before it died, not as it exists in the graveyard.")
        ruling("2022-10-07", "If the copied creature was copying something else, then the token enters the battlefield as whatever that creature copied.")
        ruling("2022-10-07", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the creature will also work.")
        ruling("2022-10-07", "The token copies exactly what was printed on the original creature and nothing else (unless that creature is copying something else; see below). It doesn't copy whether that creature was tapped or untapped, whether it had any counters on it or Auras or Equipment attached to it, or any non-copy effects that had changed its power, toughness, types, color, or so on.")
    }
}
