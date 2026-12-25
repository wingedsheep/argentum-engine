package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AncestralCommunion = card("Ancestral Communion") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "When you cast this spell while you control your commander, copy this spell. You may choose a new " +
        "target for the copy.\n" +
        "Return target permanent card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        triggerRestriction = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())
        effect = Effects.CopyTargetSpell(target = EffectTarget.TriggeringEntity, mayChooseNewTargets = true)
    }

    spell {
        val t = target(TargetFilter.PermanentInYourGraveyard)
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Nereida"
        flavorText = "\"I am always here, my son. We all are.\"\n—King T'Chaka"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad4224f8-ee83-4833-99a1-71e3ecbe9718.jpg?1783903279"
    }
}
