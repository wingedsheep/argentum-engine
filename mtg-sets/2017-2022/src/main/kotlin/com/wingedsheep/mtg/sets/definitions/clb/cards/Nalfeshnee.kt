package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Nalfeshnee = card("Nalfeshnee") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast Demon"
    power = 4
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever you cast a spell from exile, copy it. You may choose new targets for the copy. If it's a " +
        "permanent spell, the copy gains haste and \"At the beginning of the end step, sacrifice this " +
        "permanent.\" (A copy of a permanent spell becomes a token.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.EXILE)))
        effect = Effects.CopyTargetSpell(
            EffectTarget.TriggeringEntity, addedTokenKeywords = setOf(Keyword.HASTE),
            sacrificeTokenAtStep = Step.END
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "632"
        artist = "Sam White"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58e3b25f-beb1-4688-8b14-be597b9aee81.jpg?1783922526"
    }
}
