package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.effects.CardSource

val PickUpThePace = card("Pick Up the Pace") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control that entered this turn attacks, exile the top card of your library.\n" +
        "You may play cards exiled with this enchantment as long as you attacked this turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().enteredThisTurn()).attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            exile(top, linkToSource = true)
        }
    }

    staticAbility {
        ability = GrantMayCastFromLinkedExile(filter = GameObjectFilter.Any)
        condition = Conditions.YouAttackedThisTurn
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "702"
        artist = "Irvin Rodriguez"
        flavorText = "\"Care for a little race, Tommy?\"\n—Quicksilver, Pietro Maximoff"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55332b21-32ab-43dd-8046-9568e2dba6ac.jpg?1783903046"
    }
}
