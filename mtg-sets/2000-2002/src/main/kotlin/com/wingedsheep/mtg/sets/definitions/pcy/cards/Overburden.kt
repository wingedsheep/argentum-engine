package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val Overburden = card("Overburden") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player puts a nontoken creature onto the battlefield, that player returns a land they " +
        "control to its owner's hand."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken()).enters()
        effect = Effects.Pipeline {
            val lands = gather(GameObjectFilter.Land, player = Player.TriggeringPlayer)
            val returned = chooseExactly(
                1, from = lands, chooser = Chooser.TriggeringPlayer,
                prompt = "Return a land you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned, Player.TriggeringPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "John Matson"
        flavorText = "The Kipamu League knew what Keld refused to acknowledge: the land could support no more."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e6cf6b6-b4c1-4742-9be4-b3b15fbb0202.jpg?1783945791"
    }
}
