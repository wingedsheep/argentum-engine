package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Talus Paladin
 * {3}{W}
 * Creature — Human Knight Ally
 * 2/3
 * Whenever this creature or another Ally you control enters, you may have Allies you control gain
 * lifelink until end of turn, and you may put a +1/+1 counter on this creature.
 *
 * The two "you may"s are independent choices made at resolution, so each is its own
 * `Effects.May` gate, sequenced with `then`: a player can take the lifelink, the counter,
 * both, or neither.
 */
val TalusPaladin = card("Talus Paladin") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight Ally"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature or another Ally you control enters, you may have Allies you control " +
        "gain lifelink until end of turn, and you may put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        effect = Effects.May(
            Patterns.Group.grantKeywordToAll(
                Keyword.LIFELINK,
                GroupFilter(GameObjectFilter.Permanent.withSubtype("Ally").youControl())
            ),
            prompt = "Have Allies you control gain lifelink until end of turn?"
        ) then Effects.May(
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
            prompt = "Put a +1/+1 counter on Talus Paladin?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Svetlin Velinov"
        flavorText = "\"Why fill pockets with gold when you can fill hearts with conviction?\""
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f5212f4-f04c-4ca3-b254-654bb263829b.jpg?1783942064"
    }
}
