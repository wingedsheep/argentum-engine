package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CosmicCrucible = card("Cosmic Crucible") {
    manaCost = "{4}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your first main phase, add four mana in any combination of colors.\n" +
        "Whenever you cast a noncreature spell, you may copy it. You may choose new targets for the copy. " +
        "Do this only once each turn. (A copy of a permanent spell becomes a token.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.AddManaInAnyCombination(4)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effectOncePerTurn = true
        effect = Effects.May(Effects.CopyTargetSpell(target = EffectTarget.TriggeringEntity, mayChooseNewTargets = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Mintautas Šukys"
        flavorText = "\"We ignored the risks and the cosmic rays tore through our ship. That's how it all began.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7436364b-5604-44c8-b539-9b7c3221ccdf.jpg?1783903272"
    }
}
