package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PortInspector = card("Port Inspector") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human"
    power = 1
    toughness = 2
    oracleText = "Whenever this creature becomes blocked, you may look at defending player's hand."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.May(Effects.LookAtHand(EffectTarget.PlayerRef(Player.DefendingPlayer)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Dan Frazier"
        flavorText = "\"There may be a few minor additional fees, levies, duties, surtaxes, tariffs, imposts, tolls . . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef25d969-68d9-4580-bb29-f72bd5646a3d.jpg?1783945964"
    }
}
