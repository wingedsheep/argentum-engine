package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CreatureStat
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheGreatAerie = card("The Great Aerie") {
    colorIdentity = ""
    typeLine = "Plane — Tarkir"
    oracleText = "When you planeswalk to The Great Aerie and at the beginning of your upkeep, bolster 3. (Choose a creature with the least toughness among creatures you control and put three +1/+1 counters on it.)\nWhenever chaos ensues, choose up to one target creature you control and up to one target creature an opponent controls. Each of those creatures deals damage equal to its toughness to the other."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Patterns.Mechanic.bolster(3)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Mechanic.bolster(3)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val yours = target(TargetFilter.CreatureYouControl, optional = true)
        val theirs = target(TargetFilter.CreatureOpponentControls, optional = true)
        effect = Effects.MutualDamage(yours, theirs, CreatureStat.TOUGHNESS)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Julian Kok Joon Wen"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4afe8c95-efeb-4f7d-834d-fa5b095c9a06.jpg?1783917281"
        ruling("2023-04-14", "If you choose two target creatures for the chaos ability and either target is an illegal target as the ability tries to resolve, the ability won’t resolve and none of its effects will happen. Neither creature will deal or be dealt damage.")
        ruling("2023-04-14", "You determine which creature to put counter(s) on as the spell or ability that instructs you to bolster resolves. That could be the creature with the bolster ability, if it’s still under your control and has the least toughness. If there’s a tie, you choose which creature gets the counter(s).")
        ruling("2023-04-14", "Bolster itself doesn’t target any creature, though some spells and abilities that bolster may have other effects that target creatures.")
    }
}
