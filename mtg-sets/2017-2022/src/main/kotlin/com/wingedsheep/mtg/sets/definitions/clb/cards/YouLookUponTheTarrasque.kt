package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YouLookUponTheTarrasque = card("You Look Upon the Tarrasque") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Run and Hide — Prevent all combat damage that would be dealt to you and creatures you control " +
        "this turn.\n" +
        "• Gather Your Courage — Target creature gets +5/+5 and gains indestructible until end of turn. " +
        "All creatures your opponents control able to block that creature this turn do so."

    spell {
        modal(chooseCount = 1) {
            mode("Run and Hide") {
                effect = Effects.PreventDamage(combatOnly = true) then Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.PreventDamage(target = EffectTarget.IterationEntity, combatOnly = true))
            }
            mode("Gather Your Courage") {
                val t = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(5, 5, t) then Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, t) then Effects.GrantStaticAbility(MustBeBlocked(BlockerQuota.EVERY), t)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "262"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f00a908-1898-48e9-8b04-88c2450b2dd3.jpg?1783922699"
    }
}
