package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ApexAltisaur = card("Apex Altisaur") {
    manaCost = "{7}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur"
    power = 10
    toughness = 10
    oracleText = "When this creature enters, it fights up to one target creature you don't control.\n" +
        "Enrage — Whenever this creature is dealt damage, it fights up to one target creature you don't " +
        "control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature.youDontControl(), optional = true)
        effect = Effects.Fight(EffectTarget.Self, t)
    }

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        val t = target(TargetFilter.Creature.youDontControl(), optional = true)
        effect = Effects.Fight(EffectTarget.Self, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Simon Dominic"
        flavorText = "It brings belligerence to new heights."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f8b022e-3e7a-40e6-99a0-53e5adbdafc5.jpg?1783932803"
        ruling("2019-08-23", "If Apex Altisaur fights a creature while either of its abilities is resolving, being dealt damage this way causes its second ability to trigger. It may fight several times in a row this way.")
        ruling("2019-08-23", "If the target creature is an illegal target when Apex Altisaur's last ability tries to resolve, the ability doesn't resolve. If it's a legal target but Apex Altisaur is no longer on the battlefield when the ability resolves (perhaps because it has already died from picking too many fights) the target creature won't deal or be dealt damage.")
    }
}
