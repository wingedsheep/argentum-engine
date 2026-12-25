package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JinxedRing = card("Jinxed Ring") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a nontoken permanent is put into your graveyard from the battlefield, this artifact " +
        "deals 1 damage to you.\n" +
        "Sacrifice a creature: Target opponent gains control of this artifact. (This effect lasts " +
        "indefinitely.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.nontoken().ownedByYou()).dies()
        effect = Effects.DealDamage(1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature)
        val t = target(Targets.Opponent)
        effect = Effects.GiveControl(EffectTarget.Self, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "M. W. Kaluta & DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c675814-094c-45d4-93ee-0f50b4755e79.jpg?1783946539"
    }
}
