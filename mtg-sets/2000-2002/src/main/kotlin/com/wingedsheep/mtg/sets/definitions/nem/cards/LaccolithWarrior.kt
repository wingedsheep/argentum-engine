package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LaccolithWarrior = card("Laccolith Warrior") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast Warrior"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature becomes blocked, you may have it deal damage equal to its power to target " +
        "creature. If you do, this creature assigns no combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.DealDamage(
                DynamicAmounts.powerOf(EffectTarget.TriggeringEntity),
                t,
                damageSource = EffectTarget.TriggeringEntity
            ) then Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.TriggeringEntity),
            descriptionOverride = "have the blocked creature deal damage equal to its power to the target and assign no combat damage this turn"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Mark Zug"
        flavorText = "The screams are brief. The silence lingers."
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a13b103f-482b-47d5-84a2-3621ba23bd20.jpg?1783945819"
        ruling("2004-10-04", "The ability triggers even if a spell or ability makes it blocked, instead of being blocked by a creature.")
        ruling("2004-10-04", "It can target any creature on the battlefield, not just one of the ones blocking it.")
        ruling("2004-10-04", "The ability allows you to deal damage during the declare blockers step of combat, which is well before even first strike creatures deal damage.")
        ruling("2004-10-04", "The ability is optional. You can decide to allow it to deal combat damage as normal.")
    }
}
