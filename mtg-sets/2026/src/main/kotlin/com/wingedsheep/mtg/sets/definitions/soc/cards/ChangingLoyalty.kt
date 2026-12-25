package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ChangingLoyalty = card("Changing Loyalty") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Replicate {2} (When you cast this spell, copy it for each time you paid its replicate cost. You " +
        "may choose new targets for the copies. Copies become tokens.)\n" +
        "Enchant creature\n" +
        "When enchanted creature dies, return it to the battlefield under your control."

    keywords(Keyword.FLASH)

    keywordAbility(KeywordAbility.replicate("{2}"))

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Nino Vecia"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c2e30d4-98ab-46a7-87ab-1c36c43ab34a.jpg?1783903859"
        ruling("2026-03-20", "The copies that replicate creates are created on the stack, so they're not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2026-03-20", "The replicate triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If the ability countered, no copies will be put onto the stack.")
        ruling("2026-03-20", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with replicate won't affect the copies.")
        ruling("2026-03-20", "As the replicate triggered ability resolves, you'll copy Changing Loyalty for each time you paid its replicate cost, even if the original spell is no longer on the stack at that time (perhaps because it was countered).")
    }
}
