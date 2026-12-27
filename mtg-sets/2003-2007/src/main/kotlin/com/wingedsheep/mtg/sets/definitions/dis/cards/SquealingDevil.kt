package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SquealingDevil = card("Squealing Devil") {
    manaCost = "{1}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Devil"
    power = 2
    toughness = 1
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "When this creature enters, you may pay {X}. If you do, target creature gets +X/+0 until end of turn.\n" +
        "When this creature enters, sacrifice it unless {B} was spent to cast it."

    keywords(Keyword.FEAR)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.MayPayX(
            then = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), creature)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.Not(Conditions.ManaSpentToCastIncludes(requiredBlack = 1))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b445a0e-798d-4f82-88cc-04f600d38e49.jpg?1783943418"
        ruling(
            "2006-05-01",
            "For this creature to not be sacrificed, {B} must have been spent on the {1}{R} mana cost. It doesn't " +
                "matter if {B} is spent on {X}."
        )
        ruling("2006-05-01", "You choose the value of X as Squealing Devil's ability resolves. X can be 0.")
        ruling(
            "2006-05-01",
            "If this enters in a way other than announcing it as a spell, then the appropriate mana can't have " +
                "been paid, and you'll have to sacrifice it."
        )
    }
}
