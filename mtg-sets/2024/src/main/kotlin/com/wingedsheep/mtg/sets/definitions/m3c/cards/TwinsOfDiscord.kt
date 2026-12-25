package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TwinsOfDiscord = card("Twins of Discord") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 8
    toughness = 6
    oracleText = "Whenever you attack, choose odd or even. Creatures with mana value of that quality can't block " +
        "this turn. (Zero is even.)\n" +
        "Each other colorless creature you control has bloodthirst 2. (If an opponent was dealt damage " +
        "this turn, that creature enters with two additional +1/+1 counters on it.)"

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Odd", Effects.CantBlockGroup(GroupFilter(GameObjectFilter.Creature.manaValueIsOdd()))),
            EffectChoice("Even", Effects.CantBlockGroup(GroupFilter(GameObjectFilter.Creature.manaValueIsEven()))),
        ))
    }

    replacementEffect(
        EntersWithCounters(
            count = 2,
            otherOnly = true,
            condition = Conditions.OpponentWasDealtDamageThisTurn,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.youControl().exactlyColors(0),
                to = Zone.BATTLEFIELD,
            ),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Lorenzo Lanfranconi"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3c237a5-1d2a-457a-be4e-c07483b31799.jpg?1783911427"
        ruling("2024-06-07", "Multiple instances of bloodthirst are cumulative. For example, if you control Twins of Discord and a colorless creature with bloodthirst 1 enters the battlefield under your control, that creature will enter the battlefield with three +1/+1 counters on it if an opponent has been dealt damage that turn.")
        ruling("2024-06-07", "If a creature on the battlefield has {X} in its mana cost, X is 0 when determining its mana value.")
        ruling("2024-06-07", "The mana value of a token that isn't a copy of another object is 0.")
        ruling("2024-06-07", "The mana value of a face-down creature is 0.")
    }
}
