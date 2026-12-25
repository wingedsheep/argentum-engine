package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LowlandBasilisk = card("Lowland Basilisk") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Basilisk"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature deals damage to a creature, destroy that creature at end of combat."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyCreature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            watchedTarget = EffectTarget.TriggeringEntity,
            effect = Effects.Destroy(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Randy Gallegos"
        flavorText = "Unlike their cousins, Rathi basilisks turn their victims into puddles of flowstone."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/454d6938-b87a-46b1-99d8-74573544ac5b.jpg?1783946549"
        ruling("2004-10-04", "If a creature leaves the battlefield before the end of combat, then the Lowland Basilisk effect on it will end.")
        ruling("2004-10-04", "If it damages a creature outside of combat, its effect will destroy the creature at the end of the next combat.")
    }
}
