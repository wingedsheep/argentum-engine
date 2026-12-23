package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FreyalisesCharm = card("Freyalise's Charm") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a black spell, you may pay {G}{G}. If you do, you draw a card.\n" +
        "{G}{G}: Return this enchantment to its owner's hand."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Any.withColor(Color.BLACK))
        effect = Effects.MayPay(
            cost = ManaCost.parse("{G}{G}"),
            then = Effects.DrawCards(1)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{G}{G}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "240"
        artist = "Margaret Organ-Kean"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e147ac1-d221-49c7-966e-5e665ddeab6b.jpg?1783947478"
    }
}
