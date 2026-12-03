package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Loxodon Partisan
 * {4}{W}
 * Creature — Elephant Soldier
 * 3/4
 *
 * Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end
 * of turn.)
 *
 * Battle cry is modeled from its reminder text, as on Hero of Bladehold.
 */
val LoxodonPartisan = card("Loxodon Partisan") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elephant Soldier"
    power = 3
    toughness = 4
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 " +
        "until end of turn.)"

    // Battle cry
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(
                baseFilter = GameObjectFilter.Creature.attacking(),
                excludeSelf = true,
            ),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity),
        )
        description = "Battle cry (Whenever this creature attacks, each other attacking creature gets " +
            "+1/+0 until end of turn.)"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12"
        artist = "Matt Stewart"
        flavorText = "\"This war is not about loxodon or leonin, Sylvok or Auriok. To defeat these rotters, we must do it together.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4a76016-96a1-40f5-9002-4b3bed65cd5c.jpg"
    }
}
