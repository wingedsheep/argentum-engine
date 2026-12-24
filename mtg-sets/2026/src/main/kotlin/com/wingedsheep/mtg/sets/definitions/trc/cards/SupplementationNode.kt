package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SupplementationNode = card("Supplementation Node") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Borg"
    power = 2
    toughness = 2
    oracleText = "Artifact creatures you control have \"Whenever this creature deals combat damage to a player, put " +
        "a +1/+1 counter on it.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
            ),
            filter = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Piotr Foksowicz"
        flavorText = "The Borg ultimately seek perfection through unifying the strengths of all life-forms, whether those life-forms want perfection or not."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6bef9fb1-444a-42f4-940a-d49899c56c27.jpg?1793020896"
    }
}
