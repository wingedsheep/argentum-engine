package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CabarettiConfluence = card("Cabaretti Confluence") {
    manaCost = "{3}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Sorcery"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Create a token that's a copy of target creature you control. It gains haste. Sacrifice it at " +
        "the beginning of the next end step.\n" +
        "• Exile target artifact or enchantment.\n" +
        "• Creatures target player controls get +1/+1 and gain first strike until end of turn."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Copy target creature you control with haste, then sacrifice the token at the next end step") {
                val t = target(TargetFilter.CreatureYouControl)
                effect = Effects.CreateTokenCopyOfTarget(
                    t, addedKeywords = setOf(Keyword.HASTE), sacrificeAtStep = Step.END
                )
            }
            mode("Exile target artifact or enchantment") {
                val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment))
                effect = Effects.Exile(t)
            }
            mode("Creatures target player controls get +1/+1 and gain first strike until end of turn") {
                val t = target(Targets.Player)
                effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t)), Effects.ModifyStats(1, 1, EffectTarget.IterationEntity) then Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.IterationEntity))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Jake Murray"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/374198ef-91b6-45ad-acc9-adf659b5763b.jpg?1783923351"
        ruling("2022-04-29", "If you choose the first and third mode, the creature tokens will enter the battlefield before the creatures target player controls get +1/+1 and gain first strike. If you target yourself with the third mode, the tokens will get that bonus.")
    }
}
