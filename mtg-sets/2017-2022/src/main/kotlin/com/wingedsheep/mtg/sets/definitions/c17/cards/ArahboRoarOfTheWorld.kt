package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArahboRoarOfTheWorld = card("Arahbo, Roar of the World") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Cat Avatar"
    power = 5
    toughness = 5
    oracleText = "Eminence — At the beginning of combat on your turn, if Arahbo is in the command zone or on the " +
        "battlefield, another target Cat you control gets +3/+3 until end of turn.\n" +
        "Whenever another Cat you control attacks, you may pay {1}{G}{W}. If you do, it gains trample and " +
        "gets +X/+X until end of turn, where X is its power."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        triggerZones = setOf(Zone.BATTLEFIELD, Zone.COMMAND)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD, Zone.COMMAND)
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().withSubtype(Subtype.CAT)).other())
        effect = Effects.ModifyStats(3, 3, t)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Any.youControl().withSubtype(Subtype.CAT)).attacks()
        val cat = EffectTarget.TriggeringEntity
        val power = DynamicAmounts.nonNegative(DynamicAmounts.powerOf(cat))
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{G}{W}"),
            then = Effects.GrantKeyword(Keyword.TRAMPLE, cat) then Effects.ModifyStats(power, power, cat),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "35"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81dc3d00-97cd-4549-b5a4-15a1e08767f5.jpg?1783935939"
        ruling("2017-08-25", "Once either of Arahbo's triggered abilities has resolved, the affected Cat keeps its bonus even if Arahbo changes zones later in the turn.")
        ruling("2017-08-25", "This commander's eminence ability is a triggered ability. The commander must be on the battlefield or in the command zone as the trigger event occurs and also as the triggered ability resolves. If the commander is in an appropriate zone as the trigger event occurs but leaves that zone, the ability won't do anything as it resolves.")
        ruling("2017-08-25", "Notably, if your commander is on the battlefield and its eminence ability triggers, but it's put into the command zone before that ability resolves, that ability won't do anything as it resolves. This is because an object that changes zones is considered a new object.")
        ruling("2017-08-25", "If multiple Cats attack, Arahbo's last ability triggers that many times. You may pay {1}{G}{W} each time one resolves.")
        ruling("2017-08-25", "The value of X is determined only as Arahbo's last ability resolves. If the attacking Cat's power is negative at that time, X is 0.")
        ruling("2017-08-25", "While resolving Arahbo's last ability, you can't pay {1}{G}{W} multiple times to multiply the effect for one Cat.")
        ruling("2017-08-25", "If a Cat you control enters the battlefield attacking, it won't cause Arahbo's last ability to trigger.")
    }
}
