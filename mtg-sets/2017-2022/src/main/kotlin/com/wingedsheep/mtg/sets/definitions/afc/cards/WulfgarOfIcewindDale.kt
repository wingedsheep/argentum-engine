package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalAttackTriggers
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WulfgarOfIcewindDale = card("Wulfgar of Icewind Dale") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Barbarian"
    power = 4
    toughness = 4
    oracleText = "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you " +
        "attacked this combat.)\n" +
        "If a creature you control attacking causes a triggered ability of a permanent you control to " +
        "trigger, that ability triggers an additional time."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(
            DynamicAmounts.opponentsAttackedThisCombat(), DynamicAmounts.opponentsAttackedThisCombat(), EffectTarget.Self
        )
    }

    staticAbility {
        ability = AdditionalAttackTriggers(attackerFilter = GameObjectFilter.Creature.youControl())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80665af6-fd66-4684-94ec-1f04eb898c2a.jpg?1783926236"
        ruling("2021-07-23", "Wulfgar's last ability will cause its melee ability to trigger an additional time.")
        ruling("2021-07-23", "Wulfgar of Icewind Dale's last ability affects only triggered abilities with conditions that are directly related to attacking, such as “whenever this creature attacks” or “whenever you attack with one or more creatures.” It does not affect triggered abilities with other trigger conditions, such as “whenever this creature becomes tapped.”")
    }
}
