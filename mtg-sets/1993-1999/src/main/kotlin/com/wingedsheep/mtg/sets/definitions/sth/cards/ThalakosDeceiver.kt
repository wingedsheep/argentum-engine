package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThalakosDeceiver = card("Thalakos Deceiver") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Thalakos Wizard"
    power = 1
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Whenever this creature attacks and isn't blocked, you may sacrifice it. If you do, gain control " +
        "of target creature. (This effect lasts indefinitely.)"

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        val t = target(TargetFilter.Creature)
        effect = Effects.MayPay(
            cost = Effects.SacrificeTarget(EffectTarget.Self),
            then = Effects.GainControl(t)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae4cc2f5-3a50-40c8-87ea-6b92f081f55c.jpg?1783946566"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
        ruling("2013-04-15", "An ability that triggers when something \"attacks and isn't blocked\" triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
