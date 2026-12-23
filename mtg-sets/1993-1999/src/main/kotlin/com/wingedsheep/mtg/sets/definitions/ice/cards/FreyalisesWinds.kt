package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.ReplaceUntapWithCounterRemoval
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FreyalisesWinds = card("Freyalise's Winds") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a permanent becomes tapped, put a wind counter on it.\n" +
        "If a permanent with a wind counter on it would untap during its controller's untap step, remove " +
        "all wind counters from it instead."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent).becomesTapped()
        effect = Effects.AddCounters(CounterType.WIND, 1, EffectTarget.TriggeringEntity)
    }

    staticAbility {
        ability = GrantStaticAbility(
            ReplaceUntapWithCounterRemoval(CounterType.WIND),
            GroupFilter(GameObjectFilter.Permanent.withCounter(CounterType.WIND))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "241"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b11cd2e0-9419-4267-807e-5b73915c748a.jpg?1783947477"
        ruling("2009-10-01", "During your untap step, first you determine which of your permanents will untap, then you untap them. If you control a permanent that says “You may choose not to untap [this permanent] during your untap step” and you decide not to untap it, no wind counters will be removed from it because it wouldn’t untap. The same is true for a permanent you control that wouldn’t untap due to a spell or ability (such as the one from Barl’s Cage).")
    }
}
