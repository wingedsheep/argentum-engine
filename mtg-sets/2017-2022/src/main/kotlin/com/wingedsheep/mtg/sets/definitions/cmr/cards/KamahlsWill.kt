package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val KamahlsWill = card("Kamahl's Will") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose one. If you control a commander as you cast this spell, you may choose both instead.\n" +
        "• Until end of turn, any number of target lands you control become 1/1 Elemental creatures with " +
        "vigilance, indestructible, and haste. They're still lands.\n" +
        "• Choose target creature you don't control. Each creature you control deals damage equal to its " +
        "power to that creature."

    spell {
        effect = Effects.Modal(
            modes = listOf(
                Mode.withTarget(
                    effect = Effects.ForEachTarget(
                        Effects.BecomeCreature(
                            target = EffectTarget.ContextTarget(0), power = 1, toughness = 1,
                            creatureTypes = setOf("Elemental"),
                            keywords = setOf(Keyword.VIGILANCE, Keyword.INDESTRUCTIBLE, Keyword.HASTE),
                        ),
                    ),
                    target = TargetObject(filter = TargetFilter(GameObjectFilter.Land.youControl()), unlimited = true),
                ),
                mode("Your creatures each deal damage to target creature you don't control") {
                    val chosen = target(TargetFilter(GameObjectFilter.Creature.youDontControl()))
                    effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl) {
                        Effects.DealDamage(DynamicAmounts.powerOf(it), chosen, damageSource = it)
                    }
                },
            ),
            dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControl(GameObjectFilter.Permanent.commander()), 2, 1),
            dynamicMinChooseCount = DynamicAmounts.fixed(1),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "238"
        artist = "Nicholas Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51fe007f-fddf-4b3a-b336-0a88df95cb14.jpg?1783928792"
        ruling("2020-11-10", "A land that becomes a creature because of the first mode will retain any other supertypes, card types, subtypes, and abilities it had.")
        ruling("2020-11-10", "If you choose both modes, the effects happen in the listed order. The lands will become 1/1 creatures in time to deal damage to the target of the second mode.")
        ruling("2020-11-10", "Once you've chosen both modes for the spell, it doesn't matter whether you continue to control a commander. This is true even if you somehow no longer control a commander as you finish casting the spell.")
        ruling("2020-11-10", "Even though the card is named after a specific character, controlling any commander will satisfy its condition.")
        ruling("2020-11-10", "If some but not all of the targets become illegal, Kamahl's Will will resolve but have no effect on illegal targets. If the target of the second mode becomes illegal, no damage will be dealt.")
        ruling("2020-11-10", "Once you've announced that you're casting a spell, players can't take any actions until you've finished doing so. Notably, opponents can't try to remove your commander to change how many modes you may choose.")
        ruling("2020-11-10", "The commander you control doesn't have to be your commander.")
        ruling("2020-11-10", "There's no extra bonus if you control more than one commander.")
    }
}
