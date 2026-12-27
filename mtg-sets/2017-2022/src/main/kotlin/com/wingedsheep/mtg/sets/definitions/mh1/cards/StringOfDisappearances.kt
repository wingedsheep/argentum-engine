package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CopyRecipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val StringOfDisappearances = card("String of Disappearances") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target creature to its owner's hand. Then that creature's controller may pay {U}{U}. If the player does, they may copy this spell and may choose a new target for that copy."

    spell {
        val creature = TargetObject(filter = TargetFilter.Creature)
        val t = target(creature)
        effect = Effects.ChainCopy(
            action = Effects.ReturnToHand(t),
            target = t,
            offerTo = CopyRecipient.TARGET_CONTROLLER,
            copyTarget = creature,
            copyCost = Costs.pay.Mana("{U}{U}")
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Seb McKinnon"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99ef4f41-211c-4302-b112-1d85ab33952f.jpg?1783933137"
        ruling("2019-06-14", "The copies String of Disappearances creates are created on the stack, so they’re not cast. Abilities that trigger when a player casts a spell won’t trigger.")
        ruling("2019-06-14", "While resolving String of Disappearances, you can’t pay {U}{U} multiple times to copy it multiple times. It’s a string, not a web.")
        ruling("2019-06-14", "The copy of String of Disappearances has the ability to copy itself. The string can go on or not, as long as players are able and willing to keep paying {U}{U}.")
        ruling("2019-06-14", "If the target creature is an illegal target by the time String of Disappearances tries to resolve, the spell doesn’t resolve. That creature’s controller can’t pay to copy String of Disappearances.")
    }
}
