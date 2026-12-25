package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val OlorinsSearingLight = card("Olórin's Searing Light") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Instant"
    oracleText = "Each opponent exiles a creature with the greatest power among creatures that player controls.\n" +
        "Spell mastery — If there are two or more instant and/or sorcery cards in your graveyard, Olórin's " +
        "Searing Light deals damage to each opponent equal to the power of the creature they exiled."

    spell {
        effect = Effects.Pipeline {
            val mastery = storeNumber(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.InstantOrSorcery))
            // Every opponent chooses and exiles before any damage is dealt.
            val exiled = collectFrom(Player.EachOpponent) {
                val strongest = gather(GameObjectFilter.Creature.youControl().compareNumericProperty(
                    CardNumericProperty.POWER, ComparisonOperator.EQ,
                    DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower()
                ))
                chooseExactly(1, from = strongest, prompt = "Exile a creature with the greatest power")
            }
            exile(exiled)
            ifThen(Conditions.CompareAmounts(mastery.amount, ComparisonOperator.GTE, 2)) {
                run(Effects.ForEachInCollection(exiled, Effects.DealDamage(
                    DynamicAmounts.powerOf(EffectTarget.IterationEntity), EffectTarget.PlayerRef(Player.ControllerOfIterationEntity)
                )))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "503"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7496ad0f-fc6d-4154-ac42-c2471e72ed88.jpg?1783914201"
        ruling("2023-11-03", "First, the active player (or, if it's not an opponent's turn, the next opponent in turn order) chooses which creature they'll exile, then each other opponent in turn order does the same, knowing choices made before their choice. Then all those creatures are exiled simultaneously.")
        ruling("2023-11-03", "Check to see if there are two or more instant and/or sorcery cards in your graveyard as the spell resolves to determine whether the spell mastery ability applies. The spell itself won't count because it's still on the stack as you make this check.")
        ruling("2023-11-03", "If a player controls two or more creatures tied for the greatest power among creatures they control, that player chooses one of them to exile.")
        ruling("2023-11-03", "Use the power of each exiled creature as it last existed on the battlefield to determine how much damage is dealt to each opponent.")
    }
}
