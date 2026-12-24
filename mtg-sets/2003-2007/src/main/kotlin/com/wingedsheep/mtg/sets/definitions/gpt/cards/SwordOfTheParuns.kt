package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SwordOfTheParuns = card("Sword of the Paruns") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "As long as equipped creature is tapped, tapped creatures you control get +2/+0.\n" +
        "As long as equipped creature is untapped, untapped creatures you control get +0/+2.\n" +
        "{3}: You may tap or untap equipped creature.\n" +
        "Equip {3}"

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter(GameObjectFilter.Creature.youControl().tapped()))
        condition = Conditions.SourceMatches(GameObjectFilter.Any.attachedTo(GameObjectFilter.Creature.tapped()))
    }

    staticAbility {
        ability = ModifyStats(0, 2, GroupFilter(GameObjectFilter.Creature.youControl().untapped()))
        condition = Conditions.SourceMatches(GameObjectFilter.Any.attachedTo(GameObjectFilter.Creature.untapped()))
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(EffectTarget.EquippedCreature), "Tap equipped creature"),
                    Mode.noTarget(Effects.Untap(EffectTarget.EquippedCreature), "Untap equipped creature")
                ),
                chooseCount = 1,
                countsAsModalSpell = false
            )
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2225d05-d85c-4304-8226-b056e7dedad7.jpg?1783943456"
        ruling("2024-01-12", "If equipped creature becomes tapped, untapped creatures you control will immediately lose the +0/+2 bonus. This may cause nonlethal damage already dealt to them that turn to become lethal. The Paruns would want you to be careful.")
    }
}
