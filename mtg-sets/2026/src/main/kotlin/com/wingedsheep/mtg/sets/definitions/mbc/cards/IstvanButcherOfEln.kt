package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IstvanButcherOfEln = card("Istvan, Butcher of Eln") {
    manaCost = "{1}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human"
    power = 1
    toughness = 3
    oracleText = "Istvan attacks each combat if able.\n" +
        "Prevent all damage that would be dealt to Istvan by creatures.\n" +
        "Whenever a creature an opponent controls dies, put two +1/+1 counters on Istvan."

    staticAbility {
        ability = MustAttack(GroupFilter.source())
    }

    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self, source = GameObjectFilter.Creature)
        )
    )

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Marius Bota"
        flavorText = "No beast in Terisiare is more frightening than the man who haunts its woods."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b30b1577-6b04-4ab5-92bc-ab54fdd5a621.jpg?1796744292"
    }
}
