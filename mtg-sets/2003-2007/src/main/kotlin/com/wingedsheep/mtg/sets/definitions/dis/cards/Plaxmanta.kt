package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Plaxmanta = card("Plaxmanta") {
    manaCost = "{1}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters, creatures you control gain shroud until end of turn. (They can't be " +
        "the targets of spells or abilities.)\n" +
        "When this creature enters, sacrifice it unless {G} was spent to cast it."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.GrantKeyword(Keyword.SHROUD, EffectTarget.IterationEntity))
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.Not(Conditions.ManaSpentToCastIncludes(requiredGreen = 1))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "29"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8ae3598d-4d76-45ac-ab96-00d27a8de6c8.jpg?1783943436"
        ruling("2006-05-01", "If this enters in a way other than announcing it as a spell, then the appropriate mana can't have been paid, and you'll have to sacrifice it.")
    }
}
