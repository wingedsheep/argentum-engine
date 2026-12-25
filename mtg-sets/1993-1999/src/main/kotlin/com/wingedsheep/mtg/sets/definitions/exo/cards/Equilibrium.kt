package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Equilibrium = card("Equilibrium") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a creature spell, you may pay {1}. If you do, return target creature to its " +
        "owner's hand."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature)
        val t = target(TargetFilter.Creature)
        effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.ReturnToHand(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Jeff Miracola"
        flavorText = "In Rath, there are only so many souls to go around."
        imageUri = "https://cards.scryfall.io/normal/front/4/6/460b2ec6-0180-4214-acca-c9eed778ef50.jpg?1783946525"
        ruling("2008-08-01", "The ability is put on the stack immediately after you cast a creature spell, which means the creature that spell will become won't be a legal target.")
        ruling("2008-08-01", "The ability will still resolve even if the spell that triggered it gets countered.")
        ruling("2008-04-01", "A \"creature spell\" is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
    }
}
