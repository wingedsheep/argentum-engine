package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ResurrectionOrb = card("Resurrection Orb") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has lifelink.\n" +
        "Whenever equipped creature dies, return that card to the battlefield under its owner's control at " +
        "the beginning of the next end step.\n" +
        "Equip {4} ({4}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.Pipeline {
            val card = storeEntity(EffectTarget.TriggeringEntity)
            run(Effects.CreateDelayedTrigger(
                step = Step.END, carry = listOf(card),
                effect = Effects.PutOntoBattlefieldFromGraveyard(card.asTarget)
            ))
        }
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "165"
        artist = "Hector Ortiz"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d6209c8-9fa1-4f0a-ab65-ac2fedfcd09b.jpg?1783920812"
        ruling("2022-10-07", "Resurrection Orb's triggered ability creates a delayed triggered ability that will trigger at the beginning of the next end step. It triggers even if Resurrection Orb is no longer on the battlefield at that time.")
    }
}
