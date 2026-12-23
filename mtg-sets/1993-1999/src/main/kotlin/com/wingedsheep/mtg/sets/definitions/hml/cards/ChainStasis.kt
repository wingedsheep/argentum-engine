package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CopyRecipient
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ChainStasis = card("Chain Stasis") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may tap or untap target creature. Then that creature's controller may pay {2}{U}. If the " +
        "player does, they may copy this spell and may choose a new target for that copy."

    spell {
        val creature = TargetObject(filter = TargetFilter.Creature)
        val t = target(creature)
        effect = Effects.ChainCopy(
            action = Effects.May(
                Effects.Modal(
                    modes = listOf(
                        Mode.noTarget(Effects.Tap(t), "Tap that creature"),
                        Mode.noTarget(Effects.Untap(t), "Untap that creature")
                    ),
                    chooseCount = 1,
                    countsAsModalSpell = false
                )
            ),
            target = t,
            offerTo = CopyRecipient.TARGET_CONTROLLER,
            copyTarget = creature,
            copyCost = Costs.pay.Mana("{2}{U}")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Pat Lewis"
        flavorText = "\"Here we go again.\"\n—Kakra, Sea Troll"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f14f0c52-67c2-4302-82bd-fbb4e3c6d4f4.jpg?1783947298"
        ruling("2004-10-04", "The decision to tap or untap is made on resolution of the spell (and of each copy).")
        ruling("2004-10-04", "Paying to make Chain Stasis continue is done as part of the resolution of the spell.")
        ruling("2004-10-04", "The copy is a spell, so it can be targeted by other spells and abilities that target a spell.")
        ruling("2004-10-04", "The player putting the copy spell on the stack controls that spell.")
        ruling("2004-10-04", "The spell copy has all the text and can result in itself being copied.")
    }
}
