package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreatswordOfTyr = card("Greatsword of Tyr") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature attacks, put a +1/+1 counter on it and tap up to one target creature " +
        "defending player controls.\n" +
        "Equip {W} ({W}: Attach to target creature you control. Equip only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        val t = target(TargetFilter.Creature.defendingPlayerControls(), optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.EquippedCreature) then Effects.Tap(t)
    }

    equipAbility("{W}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Titus Lunter"
        flavorText = "In the light of its gleaming blade, the faithful shine and the wicked cower."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50088a60-642b-47ed-a289-ef0b617b688f.jpg?1783922813"
    }
}
