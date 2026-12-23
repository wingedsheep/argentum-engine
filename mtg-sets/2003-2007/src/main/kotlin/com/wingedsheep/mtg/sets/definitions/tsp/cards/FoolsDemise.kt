package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FoolsDemise = card("Fool's Demise") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, return that card to the battlefield under your control.\n" +
        "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cbc7ac4-c28e-4155-b3c8-60946653b9b4.jpg?1783943244"
        ruling(
            "2006-09-25",
            "If Fool's Demise and the enchanted creature go to the graveyard from the battlefield at the same " +
                "time, both abilities will trigger."
        )
    }
}
