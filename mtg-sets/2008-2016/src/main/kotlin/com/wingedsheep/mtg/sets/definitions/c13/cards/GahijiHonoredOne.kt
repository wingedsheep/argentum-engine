package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GahijiHonoredOne = card("Gahiji, Honored One") {
    manaCost = "{2}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "Whenever a creature attacks one of your opponents or a planeswalker an opponent controls, that " +
        "creature gets +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).attacks()
        triggerRestriction = Conditions.Any(
            Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Creature.attackingAnOpponent()),
            Conditions.EntityMatches(EffectTarget.AttackedBy(), GameObjectFilter.Planeswalker.opponentControls()),
        )
        effect = Effects.ModifyStats(2, 0, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "191"
        artist = "Brynn Metheney"
        flavorText = "He can stir the gentlest spirit to wild ferocity."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/573efd66-afe0-4555-b064-1528fd84c577.jpg?1783939650"
    }
}
