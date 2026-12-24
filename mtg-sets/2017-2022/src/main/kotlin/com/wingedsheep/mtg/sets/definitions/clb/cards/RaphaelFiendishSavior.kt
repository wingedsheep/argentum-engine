package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RaphaelFiendishSavior = card("Raphael, Fiendish Savior") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Devil Noble"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Other Demons, Devils, Imps, and Tieflings you control get +1/+1 and have lifelink.\n" +
        "At the beginning of each end step, if a creature card was put into your graveyard from anywhere " +
        "this turn, create a 1/1 red Devil creature token with \"When this token dies, it deals 1 damage to " +
        "any target.\""

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withAnySubtype("Demon", "Devil", "Imp", "Tiefling").youControl(), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter(GameObjectFilter.Creature.withAnySubtype("Demon", "Devil", "Imp", "Tiefling").youControl(), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CreatureCardPutIntoYourGraveyardThisTurn()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Devil"),
            colors = setOf(Color.RED),
            triggeredAbilities = listOf(TriggeredAbility.create(
                trigger = Triggers.self.dies(), targetRequirement = Targets.Any, effect = Effects.DealDamage(1, EffectTarget.ContextTarget(0))
            )),
            imageUri = "https://cards.scryfall.io/normal/front/8/9/895df6af-6799-4ec6-b8f4-912b06f30ed2.jpg?1783922320"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "292"
        artist = "Livia Prima"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc6902a4-2db0-47fe-ace8-0c890675bf19.jpg?1783922685"
    }
}
