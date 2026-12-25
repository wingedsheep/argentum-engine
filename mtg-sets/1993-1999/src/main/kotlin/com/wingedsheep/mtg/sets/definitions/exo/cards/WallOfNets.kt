package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WallOfNets = card("Wall of Nets") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 7
    oracleText = "Defender (This creature can't attack.)\n" +
        "At end of combat, exile all creatures blocked by this creature.\n" +
        "When this creature leaves the battlefield, return all cards exiled with it to the battlefield " +
        "under their owners' control."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Creature.blockedThisCombat())
        effect = Effects.Pipeline {
            val attackers = gather(GameObjectFilter.Creature.blockedBySource())
            exile(attackers, linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1da8e79-365d-4a36-87c5-648085828f9f.jpg?1783946527"
        ruling("2004-10-04", "It only exiles creatures if this card is still on the battlefield at the end of combat.")
    }
}
