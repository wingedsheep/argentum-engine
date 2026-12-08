package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Kresh the Bloodbraided — Shards of Alara #178
 * {2}{B}{R}{G} · Legendary Creature — Human Warrior · 3/3
 *
 * Whenever another creature dies, you may put X +1/+1 counters on Kresh, where X is that
 * creature's power.
 *
 * "That creature's power" is the dying creature's last-known power (CR 603.10): the triggering
 * entity is gone by resolution, so `propertyOf(TriggeringEntity, Power)` reads the value captured
 * on its zone-change event — pumps and counters it died with count, and a negative power adds none.
 */
val KreshTheBloodbraided = card("Kresh the Bloodbraided") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Whenever another creature dies, you may put X +1/+1 counters on Kresh, where X is " +
        "that creature's power."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.May(
            Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.propertyOf(EffectTarget.TriggeringEntity, EntityNumericProperty.Power),
                EffectTarget.Self,
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "178"
        artist = "Raymond Swanland"
        flavorText = "Each of his twenty-two braids is bound with bone and leather from a foe."
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d485fe46-ed24-4b55-8ddc-ac2fdf4eec93.jpg?1783942544"
        ruling(
            "2008-10-01",
            "X is equal to the power of the creature as it last existed on the battlefield."
        )
    }
}
