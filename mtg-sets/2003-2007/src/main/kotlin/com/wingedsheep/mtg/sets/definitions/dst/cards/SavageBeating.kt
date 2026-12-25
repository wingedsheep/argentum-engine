package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SavageBeating = card("Savage Beating") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat on your turn.\n" +
        "Choose one —\n" +
        "• Creatures you control gain double strike until end of turn.\n" +
        "• Untap all creatures you control. After this phase, there is an additional combat phase.\n" +
        "Entwine {1}{R} (Choose both if you pay the entwine cost.)"

    entwine("{1}{R}")

    spell {
        castOnlyDuring(Phase.COMBAT)
        castOnlyIf(Conditions.IsYourTurn)
        entwineModal {
            mode("Creatures you control gain double strike until end of turn") {
                effect = Patterns.Group.grantKeywordToAll(Keyword.DOUBLE_STRIKE, GroupFilter.AllCreaturesYouControl)
            }
            mode("Untap all creatures you control and add a combat phase") {
                effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.Untap(EffectTarget.IterationEntity)) then
                            Effects.AddCombatPhase
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Matt Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3739d37-7865-46bf-abbc-7a5678709508.jpg?1783944438"
        ruling("2004-12-01", "The additional combat phase is directly after the combat phase in which Savage Beating is cast. There isn't a main phase between the two combat phases.")
    }
}
