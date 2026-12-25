package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VengefulAncestor = card("Vengeful Ancestor") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit Dragon"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature enters or attacks, goad target creature. (Until your next turn, that " +
        "creature attacks each combat if able and attacks a player other than you if able.)\n" +
        "Whenever a goaded creature attacks, it deals 1 damage to its controller."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.Creature)
        effect = Effects.Goad(t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).attacks(setOf(AttackPredicate.Goaded))
        effect = Effects.DealDamage(
            1, EffectTarget.ControllerOfTriggeringEntity, damageSource = EffectTarget.TriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/badc03ae-b04a-4612-a95f-27865d2d09df.jpg?1783926248"
    }
}
