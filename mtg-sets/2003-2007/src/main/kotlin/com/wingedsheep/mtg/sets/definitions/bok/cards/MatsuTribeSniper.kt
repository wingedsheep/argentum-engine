package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MatsuTribeSniper = card("Matsu-Tribe Sniper") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake Warrior Archer"
    power = 1
    toughness = 1
    oracleText = "{T}: This creature deals 1 damage to target creature with flying.\n" +
        "Whenever this creature deals damage to a creature, tap that creature and it doesn't untap during its controller's next untap step."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(1, t)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyCreature)
        effect = Effects.Tap(EffectTarget.TriggeringEntity) then
            Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.TriggeringEntity,
                Duration.UntilAfterAffectedControllersNextUntap(),
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/143af295-040d-400e-ae23-59abd2f88e11.jpg?1783944183"
    }
}
