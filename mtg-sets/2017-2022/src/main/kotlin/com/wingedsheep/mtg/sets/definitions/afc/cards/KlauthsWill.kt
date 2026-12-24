package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KlauthsWill = card("Klauth's Will") {
    manaCost = "{X}{R}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Instant"
    oracleText = "Choose one. If you control a commander as you cast this spell, you may choose both instead.\n" +
        "• Breathe Flame — Klauth's Will deals X damage to each creature without flying.\n" +
        "• Smash Relics — Destroy up to X target artifacts and/or enchantments."

    spell {
        modal(
            chooseCount = 2, minChooseCount = 1,
            dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControlACommander, 2, 1)
        ) {
            mode("Breathe Flame — Deal X damage to each creature without flying") {
                effect = Patterns.Group.dealDamageToAll(
                    DynamicAmounts.xValue(), GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING))
                )
            }
            mode("Smash Relics — Destroy up to X target artifacts and/or enchantments") {
                targets(TargetFilter.ArtifactOrEnchantment, optional = true, dynamicMaxCount = DynamicAmounts.xValue())
                effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Olivier Bernard"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/761e1f77-5231-4008-829f-99650b429fb3.jpg?1783926238"
        ruling("2021-07-23", "Once you've announced that you're casting Klauth's Will, players can't take any actions until you've finished doing so. Notably, opponents can't try to remove your commander to change how many modes you may choose.")
        ruling("2021-07-23", "The commander you control doesn't have to be your commander.")
        ruling("2021-07-23", "Whether or not you control a commander is determined only once, as you choose the modes for this spell. If you somehow lose control of that commander before you finish casting the spell (perhaps because you sacrifice it to activate a mana ability), it won't change the number of modes chosen.")
    }
}
