package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MaliciousAffliction = card("Malicious Affliction") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Morbid — When you cast this spell, if a creature died this turn, you may copy Malicious " +
        "Affliction and may choose a new target for the copy.\n" +
        "Destroy target nonblack creature."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        interveningIf = Conditions.CreatureDiedThisTurn
        effect = Effects.May(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity), prompt = "Copy Malicious Affliction?")
        description = "Morbid — When you cast this spell, if a creature died this turn, you may copy " +
            "Malicious Affliction and may choose a new target for the copy."
    }

    spell {
        val creature = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Erica Yang"
        flavorText = "\"Such an affliction appears to seek out the pure.\"\n—Byro, plague doctor"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6ea704f-a06c-4d3b-80a3-d23f739c74aa.jpg?1783938869"
        ruling("2016-06-08", "The copy will have the same target as the original spell unless you choose a new one. You don’t have to change this target if you don’t want to or can’t choose a new legal target (perhaps because there are no other nonblack creatures on the battlefield).")
        ruling("2016-06-08", "The copy of Malicious Affliction is created on the stack. It’s not cast, so the copy won’t cause the morbid ability to trigger again.")
    }
}
