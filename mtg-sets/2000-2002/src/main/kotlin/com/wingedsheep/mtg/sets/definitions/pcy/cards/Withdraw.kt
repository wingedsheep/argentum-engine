package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val Withdraw = card("Withdraw") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target creature to its owner's hand. Then return another target creature to its owner's " +
        "hand unless its controller pays {1}."

    spell {
        val first = target(TargetFilter.Creature)
        val second = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.ReturnToHand(first) then Effects.ForEachTargetOf(
            listOf(second),
            Effects.PayOrSuffer(
                cost = Costs.pay.Mana("{1}"),
                suffer = Effects.ReturnToHand(second),
                player = EffectTarget.PlayerRef(Player.ControllerOf("the other creature", second)),
                consequenceDescription = "return the second target to its owner's hand"
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Adam Rex"
        flavorText = "\"We outnumber them! Charge! Charge! Hey, where'd you guys go? Retreat! Retreat!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1a3a52f-0ccd-4935-b3ca-9c69cba283cc.jpg?1783945787"
        ruling("2004-10-04", "The creature’s controller gets the option to pay when the spell resolves.")
        ruling("2004-10-04", "The two creatures may have different controllers.")
        ruling("2004-10-04", "Must target two different creatures.")
        ruling("2004-10-04", "You choose on announcement which creature is the one that can be paid to prevent the effect. The payment itself is made on resolution (if at all).")
    }
}
