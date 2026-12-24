package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StormQueenOfWakanda = card("Storm, Queen of Wakanda") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Mutant Noble Hero"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever Storm attacks, until end of turn, another target attacking creature gains flying and " +
        "gets +X/+0, where X is Storm's power.\n" +
        "Whenever a creature with flying attacks you, Storm deals damage equal to her power to that creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.attacking().other())
        effect = Effects.GrantKeyword(Keyword.FLYING, t) then
            Effects.ModifyStats(DynamicAmounts.powerOf(EffectTarget.Self), DynamicAmounts.fixed(0), t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withKeyword(Keyword.FLYING).attackingPlayer(EffectTarget.Controller)).attacks()
        effect = Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self), EffectTarget.TriggeringEntity, damageSource = EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Pauline Voss"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a61d843-2a7c-459c-9018-1ee4488c90a9.jpg?1783903263"
    }
}
