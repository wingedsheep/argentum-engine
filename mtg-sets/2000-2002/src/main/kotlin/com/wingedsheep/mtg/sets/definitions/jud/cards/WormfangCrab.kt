package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WormfangCrab = card("Wormfang Crab") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Nightmare Crab"
    power = 3
    toughness = 6
    oracleText = "This creature can't be blocked.\n" +
        "When this creature enters, an opponent chooses a permanent you control other than this creature and exiles it.\n" +
        "When this creature leaves the battlefield, return the exiled card to the battlefield under its owner's control."

    flags(AbilityFlag.CANT_BE_BLOCKED)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val permanent = chooseExactly(
                1, gather(GroupFilter.AllPermanentsYouControl.other()),
                chooser = Chooser.Opponent,
                prompt = "Choose a permanent to exile with Wormfang Crab",
                selectedLabel = "Exile",
                useTargetingUI = true,
            )
            exile(permanent, linkToSource = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dcf56dcf-ec1a-4298-8644-1fe248443b7e.jpg"
    }
}
