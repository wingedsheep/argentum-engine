package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DrogskolReinforcements = card("Drogskol Reinforcements") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit Soldier"
    power = 2
    toughness = 2
    oracleText = "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you " +
        "attacked this combat.)\n" +
        "Other Spirits you control have melee.\n" +
        "Prevent all noncombat damage that would be dealt to Spirits you control."

    val melee = TriggeredAbility.create(
        trigger = Triggers.self.attacks(),
        effect = Effects.ModifyStats(
            DynamicAmounts.opponentsAttackedThisCombat(), DynamicAmounts.opponentsAttackedThisCombat(), EffectTarget.Self
        ),
        descriptionOverride = "Melee"
    )

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = melee.effect
        description = "Melee"
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = melee,
            filter = GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Spirit"), excludeSelf = true)
        )
    }

    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Object(GameObjectFilter.Creature.youControl().withSubtype("Spirit")),
                damageType = DamageType.NonCombat
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c86bdb28-9b0c-426d-b603-cc10cd301cc6.jpg?1783925010"
    }
}
