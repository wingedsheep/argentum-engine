package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ComboAttack = card("Combo Attack") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Two target creatures your team controls each deal damage equal to their power to target creature."

    spell {
        val attackers = targets(TargetFilter(GameObjectFilter.Creature.yourTeamControls()), count = 2)
        val victim = target(TargetFilter.Creature)
        effect = Effects.ForEachTargetOf(attackers, Effects.DealDamage(
            amount = DynamicAmounts.powerOf(EffectTarget.IterationEntity),
            target = victim,
            damageSource = EffectTarget.IterationEntity
        ))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Sara Winters"
        flavorText = "Success at Valor's Reach requires not only individual skill but also the ability to merge that skill with a partner's."
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7703507-e7f1-47fd-97f3-ef6319b807a8.jpg?1783934853"
        ruling("2018-06-08", "You can’t cast Combo Attack without targeting two creatures your team controls. If one of those creatures is an illegal target as Combo Attack resolves, the other will still deal damage equal to its power.")
    }
}
