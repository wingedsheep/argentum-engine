package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LaccolithTitan = card("Laccolith Titan") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 6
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
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Tony Szczudlo"
        flavorText = "Proximity guarantees injury or death."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e36bc466-0f74-46fd-add2-c1cf3b3fe46b.jpg?1783945819"
        ruling("2004-10-04", "The ability triggers even if a spell or ability makes it blocked, instead of being blocked by a creature.")
        ruling("2004-10-04", "It can target any creature on the battlefield, not just one of the ones blocking it.")
        ruling("2004-10-04", "The ability allows you to deal damage during the declare blockers step of combat, which is well before even first strike creatures deal damage.")
        ruling("2004-10-04", "The ability is optional. You can decide to allow it to deal combat damage as normal.")
    }
}
